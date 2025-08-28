package com.example.callblock

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.fonts.FontFamily
import android.net.Uri
import android.net.VpnService
import android.os.Bundle
import android.provider.ContactsContract
import android.telecom.TelecomManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import com.example.callblock.R
import com.example.callblock.ui.theme.CallBlockTheme
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

val tajawalFont = FontFamily(Font(R.font.tajawal_regular, FontWeight.Normal))

class MainActivity : ComponentActivity() {

    private val requiredPermissions = arrayOf(
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.ANSWER_PHONE_CALLS,
        Manifest.permission.CALL_PHONE,
        Manifest.permission.READ_CONTACTS
    )

    private val requestReadContactsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER)
        intent.putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
        startActivity(intent)
        val telecomManager = getSystemService(TELECOM_SERVICE) as TelecomManager
        if (packageName != telecomManager.defaultDialerPackage) {
            val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
            }
            startActivity(intent)
        }

        val tajawalFont = FontFamily(Font(R.font.tajawal_regular))

        val customTypography = Typography(
            bodyLarge = TextStyle(fontFamily = tajawalFont, fontSize = 18.sp),
            titleLarge = TextStyle(fontFamily = tajawalFont, fontSize = 22.sp)
        )

        setContent {
            CallBlockTheme {
                MaterialTheme(typography = customTypography) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        NumberBlockerScreen()
                    }
                }
            }
        }
    }




    data class BlockedNumber(
        val number: String,
        val blockIncoming: Boolean,
        val blockOutgoing: Boolean
    )
/*
//    @Composable
//    fun NumberBlockerScreen() {
//        val context = LocalContext.current
//        var numberInput by remember { mutableStateOf(TextFieldValue("")) }
//        var blockedNumbers by remember { mutableStateOf(loadBlockedNumbers(context).toMutableList()) }
//        var showContactPicker by remember { mutableStateOf(false) }
//
//        var hasReadContactsPermission by remember {
//            mutableStateOf(
//                ContextCompat.checkSelfPermission(
//                    context,
//                    Manifest.permission.READ_CONTACTS
//                ) == PackageManager.PERMISSION_GRANTED
//            )
//        }
//
//// Launcher لطلب صلاحية READ_CONTACTS
//        val permissionLauncher = rememberLauncherForActivityResult(
//            contract = ActivityResultContracts.RequestPermission()
//        ) { isGranted ->
//            hasReadContactsPermission = isGranted
//        }
//
//
//
//        if (showContactPicker) {
//            if (hasReadContactsPermission) {
//                ContactPickerScreen(onContactsSelected = { selectedNumbers ->
//                    // أضف أرقام جديدة مع تجنب التكرار
//                    blockedNumbers = blockedNumbers.toMutableList().also {
//                        selectedNumbers.forEach { number ->
//                            if (it.none { blocked -> blocked.number == number }) {
//                                it.add(BlockedNumber(number, true, true))
//                            }
//                        }
//                    }
//                    saveBlockedNumbers(context, blockedNumbers)
//                    showContactPicker = false
//                })
//            } else {
//                Column(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(16.dp),
//                    horizontalAlignment = Alignment.CenterHorizontally,
//                    verticalArrangement = Arrangement.Center
//                ) {
//                    Text("لا توجد صلاحية لقراءة جهات الاتصال. يرجى منح الصلاحية من الإعدادات.", color = MaterialTheme.colorScheme.error)
//                    Spacer(modifier = Modifier.height(16.dp))
//                    Button(onClick = { showContactPicker = false }) {
//                        Text("رجوع")
//                    }
//                }
//            }
//        } else {
//            Column(modifier = Modifier.padding(16.dp)) {
//                Text("📱 أضف رقمًا لحظره", style = MaterialTheme.typography.titleMedium)
//
//                OutlinedTextField(
//                    value = numberInput,
//                    onValueChange = { numberInput = it },
//                    label = { Text("أدخل رقم الهاتف") },
//                    modifier = Modifier.fillMaxWidth()
//                )
//
//                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
//                    Button(onClick = {
//                        if (numberInput.text.isNotBlank()) {
//                            // تجنب التكرار
//                            if (blockedNumbers.none { it.number == numberInput.text }) {
//                                blockedNumbers = blockedNumbers.toMutableList().also {
//                                    it.add(BlockedNumber(numberInput.text, true, true))
//                                }
//                                saveBlockedNumbers(context, blockedNumbers)
//                                numberInput = TextFieldValue("")
//                            } else {
//                                Toast.makeText(context, "الرقم موجود بالفعل", Toast.LENGTH_SHORT).show()
//                            }
//                        }
//                    }) {
//                        Text("➕ إضافة")
//                    }
//
//                    Button(onClick = {
//                        if (hasReadContactsPermission) {
//                            showContactPicker = true
//                        } else {
//                            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
//                        }
//                    }) {
//                        Text("👥 من جهات الاتصال")
//                    }
//
//                }
//
//                Spacer(modifier = Modifier.height(16.dp))
//
//                Text("📋 قائمة الأرقام المحظورة", style = MaterialTheme.typography.titleMedium)
//
//                LazyColumn(modifier = Modifier.fillMaxHeight()) {
//                    itemsIndexed(blockedNumbers) { index, item ->
//                        Row(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .padding(vertical = 8.dp),
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//                            Column(modifier = Modifier.weight(1f)) {
//                                Text(text = item.number)
//                                Row(verticalAlignment = Alignment.CenterVertically) {
//                                    Text("📥 وارد")
//                                    Switch(
//                                        checked = item.blockIncoming,
//                                        onCheckedChange = { value ->
//                                            blockedNumbers = blockedNumbers.toMutableList().also {
//                                                it[index] = item.copy(blockIncoming = value)
//                                            }
//                                            saveBlockedNumbers(context, blockedNumbers)
//                                        }
//                                    )
//                                    Spacer(modifier = Modifier.width(16.dp))
//                                    Text("📤 صادر")
//                                    Switch(
//                                        checked = item.blockOutgoing,
//                                        onCheckedChange = { value ->
//                                            blockedNumbers = blockedNumbers.toMutableList().also {
//                                                it[index] = item.copy(blockOutgoing = value)
//                                            }
//                                            saveBlockedNumbers(context, blockedNumbers)
//                                        }
//                                    )
//                                }
//                            }
//
//                            IconButton(onClick = {
//                                blockedNumbers = blockedNumbers.toMutableList().also {
//                                    it.removeAt(index)
//                                }
//                                saveBlockedNumbers(context, blockedNumbers)
//                            }) {
//                                Icon(Icons.Filled.Delete, contentDescription = "حذف")
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }*/
fun normalizePhoneNumber(number: String): String {
    var cleanNumber = number.replace("\\s".toRegex(), "") // حذف المسافات
    cleanNumber = cleanNumber.replace("-", "")             // حذف الشرط
    cleanNumber = cleanNumber.replace("+967", "+967")         // تحويل دولي إلى محلي
    return cleanNumber
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumberBlockerScreen() {
    val BlueMain = Color(0xFF375BD7)
    val Background = Color(0xFFF2F2F3)
    val Orange = Color(0xFFEC6D26)
    val DarkBlue = Color(0xFF1D3071)

    val context = LocalContext.current
    var numberInput by remember { mutableStateOf(TextFieldValue("")) }
    var blockedNumbers by remember { mutableStateOf(loadBlockedNumbers(context).toMutableList()) }
    var showContactPicker by remember { mutableStateOf(false) }

    var hasReadContactsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }


    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasReadContactsPermission = isGranted
    }

    if (showContactPicker) {
        if (hasReadContactsPermission) {
            ContactPickerScreen(onContactsSelected = { selectedNumbers ->
                blockedNumbers = blockedNumbers.toMutableList().also {
//                    selectedNumbers.forEach { number ->
//                        if (it.none { blocked -> blocked.number == number }) {
//                            it.add(BlockedNumber(number, true, true))
//                        }
//                    }
                    selectedNumbers.forEach { rawNumber ->
                        val number = normalizePhoneNumber(rawNumber)
                        if (it.none { blocked -> normalizePhoneNumber(blocked.number) == number }) {
                            it.add(BlockedNumber(number, true, true))
                        }
                    }

                }
                saveBlockedNumbers(context, blockedNumbers)
                showContactPicker = false
            })
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Background)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "لا توجد صلاحية لقراءة جهات الاتصال.",
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { showContactPicker = false }) {
                    Text("رجوع")
                }
            }
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    modifier = Modifier.background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(BlueMain, DarkBlue)
                        )
                    ),
                    title = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "إدارة منع المكالمات",
                                color = Color.White,
                                textAlign = TextAlign.Center,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent // حتى لا يغطي الخلفية التدرج
                    )
                )
            },
            containerColor = Background
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = numberInput,
                    onValueChange = { numberInput = it },
                    label = { Text("أدخل رقم الهاتف", color = DarkBlue, fontSize = 13.sp) },
                    shape = RoundedCornerShape(40.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            if (hasReadContactsPermission) {
                                showContactPicker = true
                            } else {
                                permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                            }
                        }) {
                            Icon(Icons.Default.Person, contentDescription = "جهات الاتصال", tint = Orange)
                        }
                    },
                    textStyle = TextStyle(
                        color = DarkBlue,
                        fontSize = 13.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BlueMain,
                        unfocusedBorderColor = BlueMain,
                        cursorColor = BlueMain
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .padding(vertical = 8.dp)
                )


                val gradientColors = listOf(Color(0xFF1D3071), Color(0xFF375BD7))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                        .padding(top = 12.dp)
                        .background(brush = Brush.horizontalGradient(gradientColors), shape = RoundedCornerShape(50.dp))
                ) {
                    Button(
                        onClick = {
                            if (numberInput.text.isNotBlank()) {
                                val normalized = normalizePhoneNumber(numberInput.text)
                                if (blockedNumbers.none { normalizePhoneNumber(it.number) == normalized }) {
                                    blockedNumbers = blockedNumbers.toMutableList().also {
                                        it.add(BlockedNumber(normalized, true, true))
                                    }
                                    saveBlockedNumbers(context, blockedNumbers)
                                    numberInput = TextFieldValue("")
                                } else {
                                    Toast.makeText(context, "الرقم موجود بالفعل", Toast.LENGTH_SHORT).show()
                                }

//                                if (blockedNumbers.none { it.number == numberInput.text }) {
//                                    blockedNumbers = blockedNumbers.toMutableList().also {
//                                        it.add(BlockedNumber(numberInput.text, true, true))
//                                    }
//                                    saveBlockedNumbers(context, blockedNumbers)
//                                    numberInput = TextFieldValue("")
//                                } else {
//                                    Toast.makeText(context, "الرقم موجود بالفعل", Toast.LENGTH_SHORT).show()
//                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("إضــــافـــة", color = Color.White, fontSize = 14.sp)
                    }
                }


                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    " قائمة الأرقام المحظورة",
                    style = MaterialTheme.typography.titleLarge,
                    color = DarkBlue,
//                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()

                )

                LazyColumn(modifier = Modifier.fillMaxHeight()) {
                    itemsIndexed(blockedNumbers) { index, item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = item.number, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("📥 وارد", fontSize = 14.sp, color = BlueMain)
                                        Switch(
                                            checked = item.blockIncoming,
                                            onCheckedChange = { value ->
                                                blockedNumbers = blockedNumbers.toMutableList().also {
                                                    it[index] = item.copy(blockIncoming = value)
                                                }
                                                saveBlockedNumbers(context, blockedNumbers)
                                            },
                                            modifier = Modifier.scale(0.6f),
                                                    colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color(0xFFEC6D26),
                                            checkedTrackColor = Color(0xFF375BD7)
                                        )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("📤 صادر", fontSize = 14.sp, color = Orange)
                                        Switch(
                                            checked = item.blockOutgoing,
                                            onCheckedChange = { value ->
                                                blockedNumbers = blockedNumbers.toMutableList().also {
                                                    it[index] = item.copy(blockOutgoing = value)
                                                }
                                                saveBlockedNumbers(context, blockedNumbers)
                                            },
                                            modifier = Modifier.scale(0.6f),
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color(0xFF1D3071),
                                                checkedTrackColor = Color(0xFF375BD7)
                                            )
                                        )
                                    }
                                }

                                IconButton(onClick = {
                                    blockedNumbers = blockedNumbers.toMutableList().also {
                                        it.removeAt(index)
                                    }
                                    saveBlockedNumbers(context, blockedNumbers)
                                }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = Orange)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


















    @Composable
    fun ContactPickerScreen(onContactsSelected: (List<String>) -> Unit) {
        val context = LocalContext.current
        var contacts by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
        var selectedContacts by remember { mutableStateOf<Set<String>>(emptySet()) }
        var searchQuery by remember { mutableStateOf("") }

        LaunchedEffect(Unit) {
            contacts = loadContacts(context)
        }

        val filteredContacts = contacts.filter {
            it.first.contains(searchQuery, ignoreCase = true) || it.second.contains(searchQuery)
        }

        Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)) {

            // 🔍 شريط البحث
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("🔍 ابحث...", fontSize = 14.sp) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 14.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = MaterialTheme.shapes.extraLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text("📒 اختر جهات الاتصال", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(filteredContacts) { (name, number) ->
                    val isSelected = selectedContacts.contains(number)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .background(if (isSelected) Color(0xFFE0F7FA) else Color.Transparent)
                            .clickable {
                                selectedContacts = if (isSelected) {
                                    selectedContacts - number
                                } else {
                                    selectedContacts + number
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = name)
                            Text(text = number, style = MaterialTheme.typography.bodySmall)
                        }
                        if (isSelected) {
                            Text("✅", modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // أزرار الأسفل
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(
                    onClick = {
                        // رجوع بدون اختيار أي جهة
                        onContactsSelected(emptyList())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                ) {
                    Text("↩️ إلغاء")
                }

                Button(
                    onClick = {
                        onContactsSelected(selectedContacts.toList())
                    }
                ) {
                    Text("✔️ إضافة المحدد")
                }
            }
        }
    }

    fun loadContacts(context: Context): List<Pair<String, String>> {
        val list = mutableListOf<Pair<String, String>>()
        val resolver = context.contentResolver
        val cursor = resolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            while (it.moveToNext()) {
                val name = it.getString(0)
                val number = it.getString(1)
                list.add(name to number)
            }
        }
        return list
    }

    fun saveBlockedNumbers(context: Context, numbers: List<BlockedNumber>) {
        val prefs = context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)
        val json = Gson().toJson(numbers)
        prefs.edit().putString("blocked_numbers", json).apply()
    }

    fun loadBlockedNumbers(context: Context): List<BlockedNumber> {
        val prefs = context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)
        val json = prefs.getString("blocked_numbers", null) ?: return emptyList()
        val type = object : TypeToken<List<BlockedNumber>>() {}.type
        return Gson().fromJson(json, type)
    }
}





    @Composable
    fun CallBlockerScreen() {

        val context = LocalContext.current
        val prefs = context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)

        var blockIncoming by remember { mutableStateOf(prefs.getBoolean("blockIncoming", false)) }
        var blockOutgoing by remember { mutableStateOf(prefs.getBoolean("blockOutgoing", false)) }

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions: Map<String, Boolean> ->
            if (permissions.any { !it.value }) {
                Toast.makeText(
                    context,
                    "يرجى منح جميع الصلاحيات حتى يعمل التطبيق بشكل صحيح",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        LaunchedEffect(Unit) {
            val missingPermissions = listOf(
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.ANSWER_PHONE_CALLS,
                Manifest.permission.CALL_PHONE
            ).filter {
                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
            }

            if (missingPermissions.isNotEmpty()) {
                permissionLauncher.launch(missingPermissions.toTypedArray())
            }
        }

        val bgColor = Color(0xFF222831)
        val cardColor = Color(0xFF393E46)
        val accentColor = Color(0xFF948979)
        val buttonBg = Color(0xFFDFD0B8)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                elevation = CardDefaults.cardElevation(12.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "إدارة منع المكالمات",
                        style = MaterialTheme.typography.headlineMedium,
                        color = accentColor,
                        fontFamily = tajawalFont,

                        )

                    Divider(thickness = 1.dp, color = accentColor)

                    // 📥 زر المكالمات الواردة
                    Button(
                        onClick = {
                            blockIncoming = !blockIncoming
                            prefs.edit().putBoolean("blockIncoming", blockIncoming).apply()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = buttonBg),
                        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 24.dp)

                    ) {
                        Text(
                            text = if (blockIncoming) "📵 إيقاف منع المكالمات الواردة" else "📥 منع المكالمات الواردة",
                            color = Color.Black,
                            fontSize = 16.sp,
                            fontFamily = tajawalFont,

                            )
                    }

                    // 📤 زر المكالمات الصادرة
                    Button(
                        onClick = {
                            blockOutgoing = !blockOutgoing
                            prefs.edit().putBoolean("blockOutgoing", blockOutgoing).apply()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = buttonBg),
                        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 24.dp)

                    ) {
                        Text(
                            text = if (blockOutgoing) "📴 إيقاف منع المكالمات الصادرة" else "📤 منع المكالمات الصادرة",
                            color = Color.Black,
                            fontSize = 16.sp,
                            fontFamily = tajawalFont,


                            )
                    }

                    // ❌ زر تعطيل الكل
                    Button(
                        onClick = {
                            blockIncoming = false
                            blockOutgoing = false
                            prefs.edit()
                                .putBoolean("blockIncoming", false)
                                .putBoolean("blockOutgoing", false)
                                .apply()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red,),
                        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 24.dp)

                    ) {
                        Text("🔕 تعطيل جميع المنع", color = Color.White,  fontSize = 16.sp,fontFamily = tajawalFont,)
                    }
                }
            }
        }
    }


//class MainActivity : ComponentActivity() {
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        val prefs = getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)
//
//        val button = Button(this).apply {
//            text = "منع المكالمات الصادرة: ${if (prefs.getBoolean("blockOutgoing", false)) "✅" else "❌"}"
//            setOnClickListener {
//                val current = prefs.getBoolean("blockOutgoing", false)
//                prefs.edit().putBoolean("blockOutgoing", !current).apply()
//                text = "منع المكالمات الصادرة: ${if (!current) "✅" else "❌"}"
//                Toast.makeText(context, "تم التغيير", Toast.LENGTH_SHORT).show()
//            }
//        }
//
//        setContentView(button)
//
//        // تعيين كتطبيق Dialer افتراضي
//        val telecomManager = getSystemService(TELECOM_SERVICE) as TelecomManager
//        if (packageName != telecomManager.defaultDialerPackage) {
//            val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER)
//            intent.putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
//            startActivity(intent)
//        }
//
//        // صلاحيات
//        val permissions = arrayOf(
//            Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.ANSWER_PHONE_CALLS,
//            Manifest.permission.CALL_PHONE
//        )
//        val missing = permissions.filter {
//            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
//        }
//        if (missing.isNotEmpty()) {
//            ActivityCompat.requestPermissions(this, missing.toTypedArray(), 123)
//        }
//    }
//}

/*
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.telecom.TelecomManager
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.callblock.ui.theme.CallBlockTheme
class MainActivity : ComponentActivity() {
    private lateinit var btnSetDefault: Button

    private val requiredPermissions = arrayOf(
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.ANSWER_PHONE_CALLS,
        Manifest.permission.CALL_PHONE
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        btnSetDefault = Button(this)
        btnSetDefault.text = "تعيين كتطبيق Dialer افتراضي"
        setContentView(btnSetDefault)

        btnSetDefault.setOnClickListener {
            val telecomManager = getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            val isDefault = packageName == telecomManager.defaultDialerPackage

            if (!isDefault) {
                val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                    putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "أنت بالفعل Dialer افتراضي", Toast.LENGTH_SHORT).show()
            }
        }

        val telecomManager = getSystemService(TELECOM_SERVICE) as TelecomManager
        if (packageName != telecomManager.defaultDialerPackage) {
            val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER)
            intent.putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
            startActivity(intent)
        }


        setContent {
            CallBlockTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CallBlockerScreen()
                }
            }
        }
    }

    @Composable
    fun CallBlockerScreen() {
        val context = LocalContext.current
        val prefs = context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)

        var blockIncoming by remember { mutableStateOf(prefs.getBoolean("blockIncoming", false)) }
        var blockOutgoing by remember { mutableStateOf(prefs.getBoolean("blockOutgoing", false)) }

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions: Map<String, Boolean> ->
            if (permissions.any { !it.value }) {
                Toast.makeText(
                    context,
                    "يرجى منح جميع الصلاحيات حتى يعمل التطبيق بشكل صحيح",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        LaunchedEffect(Unit) {
            val missingPermissions = requiredPermissions.filter {
                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
            }
            if (missingPermissions.isNotEmpty()) {
                permissionLauncher.launch(missingPermissions.toTypedArray())
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally, // لجعل العناصر في منتصف الأفقي
//            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(onClick = {
                blockIncoming = !blockIncoming
                prefs.edit().putBoolean("blockIncoming", blockIncoming).commit()
            }) {
                Text(if (blockIncoming) "إيقاف منع المكالمات الواردة" else "منع المكالمات الواردة")
            }

            Button(onClick = {
                blockOutgoing = !blockOutgoing
                prefs.edit().putBoolean("blockOutgoing", blockOutgoing).commit()
            }) {
                Text(if (blockOutgoing) "إيقاف منع المكالمات الصادرة" else "منع المكالمات الصادرة")
            }

            Button(
                onClick = {
                    blockIncoming = false
                    blockOutgoing = false
                    prefs.edit()
                        .putBoolean("blockIncoming", false)
                        .putBoolean("blockOutgoing", false)
                        .commit()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("تعطيل جميع المنع", color = MaterialTheme.colorScheme.onError)
            }
        }

    }
}
*/
/*

//class MainActivity : ComponentActivity() {
//
//    private val requiredPermissions = arrayOf(
//        Manifest.permission.READ_PHONE_STATE,
//        Manifest.permission.ANSWER_PHONE_CALLS,
//        Manifest.permission.CALL_PHONE
//    )
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        setContent {
//            CallBlockTheme {
//                Surface(modifier = Modifier.fillMaxSize()) {
//                    CallBlockerScreen()
//                }
//            }
//        }
//    }
//
//    @Composable
//    fun CallBlockerScreen() {
//        val context = LocalContext.current
//        val prefs = context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)
//
//        var blockIncoming by remember { mutableStateOf(prefs.getBoolean("blockIncoming", false)) }
//        var blockOutgoing by remember { mutableStateOf(prefs.getBoolean("blockOutgoing", false)) }
//
//        val permissionLauncher = rememberLauncherForActivityResult(
//            ActivityResultContracts.RequestMultiplePermissions()
//        ) { permissions ->
//            if (permissions.any { !it.value }) {
//                Toast.makeText(context, "يرجى منح جميع الصلاحيات", Toast.LENGTH_LONG).show()
//            }
//        }
//
//        LaunchedEffect(Unit) {
//            val missing = requiredPermissions.filter {
//                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
//            }
//            if (missing.isNotEmpty()) {
//                permissionLauncher.launch(missing.toTypedArray())
//            }
//        }
//
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(24.dp),
//            verticalArrangement = Arrangement.Center,
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            DialerStatusInfo()
//
//
//            Spacer(Modifier.height(16.dp))
//
//            Button(onClick = {
//                blockIncoming = !blockIncoming
//                prefs.edit().putBoolean("blockIncoming", blockIncoming).apply()
//            }) {
//                Text(if (blockIncoming) "إيقاف منع المكالمات الواردة" else "منع المكالمات الواردة")
//            }
//
//            Button(onClick = {
//                blockOutgoing = !blockOutgoing
//                prefs.edit().putBoolean("blockOutgoing", blockOutgoing).apply()
//            }) {
//                Text(if (blockOutgoing) "إيقاف منع المكالمات الصادرة" else "منع المكالمات الصادرة")
//            }
//
//            Button(
//                onClick = {
//                    blockIncoming = false
//                    blockOutgoing = false
//                    prefs.edit()
//                        .putBoolean("blockIncoming", false)
//                        .putBoolean("blockOutgoing", false)
//                        .apply()
//                },
//                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
//            ) {
//                Text("تعطيل جميع المنع", color = MaterialTheme.colorScheme.onError)
//            }
//        }
//    }
//
//
//}
//@Composable
//fun DialerStatusInfo() {
//    val context = LocalContext.current
//
//    val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
//    val isDefaultDialer = remember {
//        mutableStateOf(context.packageName == telecomManager.defaultDialerPackage)
//    }
//
//    Text(
//        text = if (isDefaultDialer.value) "✅ هذا التطبيق هو Dialer الافتراضي" else "⚠️ التطبيق ليس Dialer افتراضي",
//        style = MaterialTheme.typography.bodyLarge,
//        color = if (isDefaultDialer.value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
//    )
//}
* */