package com.luxxcas.notilabdemo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Test-only receiver: fire a notification from adb without touching the UI.
 *
 *   adb shell am broadcast -n com.luxxcas.notilabdemo/.TriggerReceiver \
 *       -a com.luxxcas.notilabdemo.POST --ez keyword true
 *
 * Extras: keyword (boolean, default false) -> body contains ## when true.
 */
class TriggerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_POST -> NotificationFactory.post(context, intent.getBooleanExtra("keyword", false))
            ACTION_CLEAR -> NotificationFactory.clearAll(context)
        }
    }

    companion object {
        const val TAG = "NotiLabDemo"
        const val ACTION_POST = "com.luxxcas.notilabdemo.POST"
        const val ACTION_CLEAR = "com.luxxcas.notilabdemo.CLEAR"
    }
}
