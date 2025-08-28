package com.example.callblock

import android.telecom.Call
import android.telecom.CallScreeningService
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MyCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val incomingNumber = callDetails.handle.schemeSpecificPart // الحصول على رقم المتصل

        val prefs = applicationContext.getSharedPreferences("call_blocker_prefs", MODE_PRIVATE)
        val json = prefs.getString("blocked_numbers", null)

        // إذا لم تكن هناك أرقام محظورة، تابع المكالمة بشكل طبيعي
        if (json.isNullOrEmpty()) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        // تحميل قائمة الأرقام المحظورة
        val type = object : TypeToken<List<BlockedNumbers>>() {}.type
        val blockedNumbers: List<BlockedNumbers> = Gson().fromJson(json, type)

        // البحث عن الرقم الوارد في قائمة الأرقام المحظورة
        val blocked = blockedNumbers.find { it.number == incomingNumber && it.blockIncoming }

        if (blocked != null) {
            // إذا كان الرقم محظوراً، قم برفض المكالمة وتخطيها من السجل والإشعارات
            val response = CallResponse.Builder()
                .setRejectCall(true)           // ارفض المكالمة
                .setSkipCallLog(true)          // لا تظهر في سجل المكالمات
                .setSkipNotification(true)     // لا تظهر إشعار الرنين
                .build()
            respondToCall(callDetails, response)
        } else {
            // إذا لم يكن الرقم محظوراً، اسمح للمكالمة بالاستمرار بشكل طبيعي
            respondToCall(callDetails, CallResponse.Builder().build())
        }
    }
}