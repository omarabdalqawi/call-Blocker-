//package com.example.callblock
//
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import android.widget.Toast
//
//
//class OutgoingCallReceiver : BroadcastReceiver() {
//    override fun onReceive(context: Context, intent: Intent) {
//        val prefs = context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)
//        val blockOutgoing = prefs.getBoolean("blockOutgoing", false)
//        if (blockOutgoing && intent.action == Intent.ACTION_NEW_OUTGOING_CALL) {
//            resultData = null // إلغاء المكالمة
//            Toast.makeText(context, "تم حظر المكالمة الصادرة", Toast.LENGTH_SHORT).show()
//        }
//    }
//}

package com.example.callblock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.gson.Gson

class OutgoingCallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val outgoingNumber = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER)
        val prefs = context.getSharedPreferences("call_blocker_prefs", Context.MODE_PRIVATE)
        val json = prefs.getString("blocked_numbers", "[]")
        val list = Gson().fromJson(json, Array<BlockedNumbers>::class.java).toList()

        if (outgoingNumber != null) {
            list.find { it.number == outgoingNumber && it.blockOutgoing }?.let {
                // منع المكالمة الصادرة (يتطلب أن يكون Dialer افتراضي)
                resultData = null // يمنع الرقم من الاتصال
            }
        }
    }
}

