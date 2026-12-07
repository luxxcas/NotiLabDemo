package com.luxxcas.notilabdemo

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.util.Log
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/** WeChat-like notification signal source for NotiLab rule verification. */
object NotificationFactory {
    const val KEYWORD = "NotiLabTest"
    const val CHANNEL = "wechat_like"
    private const val TAG = "NotiLabDemo"

    enum class Mode { TITLE_KEYWORD, BODY_KEYWORD, PLAIN }

    private val seq = AtomicInteger()
    private val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL) != null) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "微信（测试）", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "模拟微信通知，用于验证 NotiLab 规则"
                enableVibration(true)
            },
        )
        Log.i(TAG, "created channel $CHANNEL")
    }

    /** Posts one notification and returns a tag usable for log correlation. */
    fun post(context: Context, mode: Mode): String {
        ensureChannel(context)
        val number = seq.incrementAndGet()
        val tag = "$number@${timeFmt.format(Date(System.currentTimeMillis()))}"

        val title: String
        val body: String
        when (mode) {
            Mode.TITLE_KEYWORD -> {
                title = "微信消息 · $KEYWORD"
                body = "你有一条新消息（标题命中测试） seq=$tag"
            }
            Mode.BODY_KEYWORD -> {
                title = "微信消息"
                body = "张三：$KEYWORD，今晚一起吃饭？ seq=$tag"
            }
            Mode.PLAIN -> {
                title = "微信消息"
                body = "你有一条新消息。 seq=$tag"
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        context.getSystemService(NotificationManager::class.java).notify(number, notification)
        Log.i(TAG, "POST mode=$mode tag=$tag title=[$title] body=[$body]")
        return tag
    }

    fun clearAll(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancelAll()
        Log.i(TAG, "CLEAR all")
    }
}
