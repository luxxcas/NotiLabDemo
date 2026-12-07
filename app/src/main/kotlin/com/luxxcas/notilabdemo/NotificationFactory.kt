package com.luxxcas.notilabdemo

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/**
 * Minimal notification signal source for NotiLab verification.
 * Two kinds only: with keyword (##) and without. Every notification is tagged with an
 * increasing sequence + timestamp and logged, so it can be aligned with NotiLab's diag log.
 */
object NotificationFactory {
    private const val TAG = "NotiLabDemo"
    const val CHANNEL = "demo_signal"
    const val KEYWORD = "##"

    private val seq = AtomicInteger(0)
    private val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL) != null) return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "测试信号", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "NotiLab 测试通知；声音可在系统设置中修改"
                enableVibration(true)
            }
        )
        Log.i(TAG, "created channel $CHANNEL")
    }

    /** @param keyword true -> body contains ## (triggers keyword rules); false -> plain text. */
    fun post(context: Context, keyword: Boolean): String {
        ensureChannel(context)
        val n = seq.incrementAndGet()
        val tag = "$n@${timeFmt.format(Date(System.currentTimeMillis()))}"
        val body = if (keyword) "$KEYWORD 测试消息 seq=$tag" else "普通测试消息 seq=$tag"
        val title = if (keyword) "关键词测试" else "普通测试"

        val notification = androidx.core.app.NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .build()
        context.getSystemService(NotificationManager::class.java).notify(n, notification)
        Log.i(TAG, "POST keyword=$keyword tag=$tag body=[$body]")
        return tag
    }

    fun clearAll(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancelAll()
        Log.i(TAG, "CLEAR all")
    }
}
