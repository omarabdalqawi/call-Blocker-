//package com.example.callblock
//
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import android.telecom.TelecomManager
//import android.telephony.TelephonyManager
//import android.widget.Toast
//import androidx.core.app.ActivityCompat
//import android.Manifest
//import android.content.pm.PackageManager
//import android.os.Build
//import androidx.annotation.RequiresApi
//
//class IncomingCallReceiver : BroadcastReceiver() {
//
//    @RequiresApi(Build.VERSION_CODES.P)
//    override fun onReceive(context: Context, intent: Intent) {
//        val prefs = context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)
//        val blockIncoming = prefs.getBoolean("blockIncoming", false)
//
//        if (!blockIncoming) return
//
//        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
//        if (state == TelephonyManager.EXTRA_STATE_RINGING) {
//            val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
//
//            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ANSWER_PHONE_CALLS) == PackageManager.PERMISSION_GRANTED) {
//                telecomManager.endCall() // محاولة قطع الاتصال
//                Toast.makeText(context, "تم حظر مكالمة واردة", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//}

package com.example.callblock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class IncomingCallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val prefs = context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)
        val json = prefs.getString("blocked_numbers", null) ?: return
        val type = object : TypeToken<List<BlockedNumbers>>() {}.type
        val blockedNumbers: List<BlockedNumbers> = Gson().fromJson(json, type)

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
        val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

        if (state == TelephonyManager.EXTRA_STATE_RINGING && incomingNumber != null) {
            val blocked = blockedNumbers.find { it.number == incomingNumber && it.blockIncoming }
            if (blocked != null) {
                endCall(context)
            }
        }
    }

    private fun endCall(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            try {
                telecomManager.endCall()
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }
}
