package com.luxxcas.notilabdemo

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Test-only broadcast receiver. Lets adb generate notifications without touching the UI, e.g.:
 *
 *   adb shell am broadcast -a com.luxxcas.notilabdemo.POST \
 *       --es type keyword --es body "hello ## world"
 *
 * Extras:
 *   type  - normal | keyword | silent | custom | ongoing  (default: normal)
 *   body  - optional custom body text
 *   count - optional number of notifications to post in a burst (default 1)
 *   gap   - optional gap in ms between burst notifications (default 0)
 *
 * Also supports setting the system clipboard, so adb can paste ASCII text (e.g. package names)
 * into other apps without relying on the device's Chinese IME:
 *   adb shell am broadcast -n com.luxxcas.notilabdemo/.TriggerReceiver \
 *       -a com.luxxcas.notilabdemo.CLIPBOARD --es text "com.example.app"
 */
class TriggerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_POST -> {
                val type = intent.getStringExtra("type") ?: "normal"
                val body = intent.getStringExtra("body")
                val count = intent.getIntExtra("count", 1).coerceIn(1, 50)
                val gap = intent.getLongExtra("gap", 0L).coerceIn(0L, 10_000L)
                if (count == 1) {
                    NotificationFactory.post(context, type, body)
                } else {
                    // Use goAsync so the receiver stays alive across a burst with gaps.
                    val pending = goAsync()
                    Thread {
                        try {
                            repeat(count) { i ->
                                val text = if (body != null) "$body [$i]" else null
                                NotificationFactory.post(context, type, text)
                                if (i < count - 1 && gap > 0) Thread.sleep(gap)
                            }
                        } finally {
                            pending.finish()
                        }
                    }.start()
                }
            }
            ACTION_CLEAR -> NotificationFactory.clearAll(context)
            ACTION_CLIPBOARD -> {
                val text = intent.getStringExtra("text") ?: ""
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("NotiLabDemo", text))
                Log.i(TAG, "CLIPBOARD set: [$text]")
            }
        }
    }

    companion object {
        const val TAG = "NotiLabDemo"
        const val ACTION_POST = "com.luxxcas.notilabdemo.POST"
        const val ACTION_CLEAR = "com.luxxcas.notilabdemo.CLEAR"
        const val ACTION_CLIPBOARD = "com.luxxcas.notilabdemo.CLIPBOARD"
    }
}
