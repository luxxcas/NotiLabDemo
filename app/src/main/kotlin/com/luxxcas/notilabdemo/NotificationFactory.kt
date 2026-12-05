package com.luxxcas.notilabdemo

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/**
 * Notification signal generator for NotiLab verification.
 *
 * Every notification is tagged with a globally increasing sequence number and a precise
 * timestamp, and this same tag is emitted to logcat. NotiLab's diagnostic log records full
 * notification text, so the two logs can be aligned to measure NLS callback latency and to
 * check exactly which notification was captured/replaced.
 *
 * Channels are distinct and fixed so tests can target a specific channel's sound in system
 * settings (e.g. set one channel to "None" to test the source-mute strategy).
 */
object NotificationFactory {
    private const val TAG = "NotiLabDemo"

    // Channel definitions. Kept stable across runs.
    const val CH_NORMAL = "demo_normal"        // default notification sound
    const val CH_KEYWORD = "demo_keyword"      // default sound, body contains ## keyword
    const val CH_SILENT = "demo_silent"        // no sound at channel level
    const val CH_CUSTOM = "demo_custom"        // sound from a custom file (if present)

    private val seq = AtomicInteger(0)
    private val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    /** Ensure all channels exist. Sound for each channel can be changed later in system settings. */
    fun ensureChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val defaultSound = Settings.System.DEFAULT_NOTIFICATION_URI

        val channels = listOf(
            ChannelDef(CH_NORMAL, "普通通知（有声音）", NotificationManager.IMPORTANCE_HIGH, defaultSound, audioAttrs),
            ChannelDef(CH_KEYWORD, "关键词通知（正文含 ##）", NotificationManager.IMPORTANCE_HIGH, defaultSound, audioAttrs),
            ChannelDef(CH_SILENT, "静音渠道（无声音）", NotificationManager.IMPORTANCE_HIGH, null, audioAttrs),
            ChannelDef(CH_CUSTOM, "自定义声音渠道", NotificationManager.IMPORTANCE_HIGH, defaultSound, audioAttrs),
        )
        channels.forEach { def ->
            val existing = nm.getNotificationChannel(def.id)
            if (existing == null) {
                val ch = NotificationChannel(def.id, def.label, def.importance)
                if (def.sound != null) {
                    ch.setSound(def.sound, def.audioAttrs)
                } else {
                    ch.setSound(null, null)
                }
                ch.enableVibration(true)
                nm.createNotificationChannel(ch)
                Log.i(TAG, "created channel ${def.id}")
            }
        }
    }

    private data class ChannelDef(
        val id: String,
        val label: String,
        val importance: Int,
        val sound: Uri?,
        val audioAttrs: AudioAttributes
    )

    /**
     * Post a notification.
     * @param type one of normal / keyword / silent / custom / ongoing
     * @param customBody optional custom body text; if null a default with seq+timestamp is used
     * @return the emitted tag string (seq@timestamp), or null on failure
     */
    fun post(context: Context, type: String, customBody: String? = null): String? {
        ensureChannels(context)
        val n = seq.incrementAndGet()
        val now = System.currentTimeMillis()
        val tag = "$n@${timeFmt.format(Date(now))}"

        val channel: String
        val title: String
        val body: String
        when (type) {
            "keyword" -> {
                channel = CH_KEYWORD
                title = "关键词测试"
                body = customBody ?: "## 测试消息 seq=$tag"
            }
            "silent" -> {
                channel = CH_SILENT
                title = "静音渠道测试"
                body = customBody ?: "静音渠道通知 seq=$tag"
            }
            "custom" -> {
                channel = CH_CUSTOM
                title = "自定义声音测试"
                body = customBody ?: "自定义声音通知 seq=$tag"
            }
            "ongoing" -> {
                channel = CH_NORMAL
                title = "持续通知测试"
                body = customBody ?: "持续通知 seq=$tag"
                ongoing = true
                return postOngoing(context, channel, title, body, tag, n)
            }
            else -> {
                channel = CH_NORMAL
                title = "普通测试通知"
                body = customBody ?: "普通通知 seq=$tag"
            }
        }

        val nm = context.getSystemService(NotificationManager::class.java)
        val notification = androidx.core.app.NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent(context, n))
            .build()
        nm.notify(n, notification)
        Log.i(TAG, "POST type=$type channel=$channel tag=$tag body=[$body]")
        return tag
    }

    private fun postOngoing(
        context: Context, channel: String, title: String, body: String, tag: String, id: Int
    ): String {
        val nm = context.getSystemService(NotificationManager::class.java)
        val notification = androidx.core.app.NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(body))
            .setOngoing(true)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent(context, id))
            .build()
        nm.notify(id, notification)
        Log.i(TAG, "POST type=ongoing channel=$channel tag=$tag body=[$body]")
        return tag
    }

    private fun pendingIntent(context: Context, id: Int): android.app.PendingIntent {
        val intent = android.content.Intent(context, MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP or android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("from_notification", id)
        }
        val flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) android.app.PendingIntent.FLAG_IMMUTABLE else 0
        return android.app.PendingIntent.getActivity(context, id, intent, flags)
    }

    fun clearAll(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.cancelAll()
        Log.i(TAG, "CLEAR all")
    }
}
