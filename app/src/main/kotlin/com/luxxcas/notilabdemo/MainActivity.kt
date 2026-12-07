package com.luxxcas.notilabdemo

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Minimal UI: two buttons (with / without keyword) + clear. Mirrors what adb broadcast can do.
 */
class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationFactory.ensureChannel(this)
        requestNotificationPermissionIfNeeded()

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = getString(R.string.hint)
            textSize = 16f
            setPadding(0, 0, 0, padPx(12))
        })

        root.addView(Button(this).apply {
            text = "发送带关键词通知（##）"
            isAllCaps = false
            setOnClickListener { appendStatus("已发送关键词通知 · ${NotificationFactory.post(this@MainActivity, true)}") }
        })
        root.addView(Button(this).apply {
            text = "发送不带关键词通知"
            isAllCaps = false
            setOnClickListener { appendStatus("已发送普通通知 · ${NotificationFactory.post(this@MainActivity, false)}") }
        })
        root.addView(Button(this).apply {
            text = "清空全部通知"
            isAllCaps = false
            setOnClickListener { NotificationFactory.clearAll(this@MainActivity); appendStatus("已清空") }
        })
        root.addView(Button(this).apply {
            text = "打开本应用通知设置"
            isAllCaps = false
            setOnClickListener { openNotificationSettings() }
        })

        statusText = TextView(this).apply {
            text = "状态日志：\n"
            textSize = 13f
            setPadding(0, padPx(16), 0, 0)
        }
        root.addView(statusText)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun padPx(dp: Int) = (dp * resources.displayMetrics.density).toInt()

    private fun appendStatus(line: String) { statusText.append("\n• $line") }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
    }

    private fun openNotificationSettings() {
        val intent = android.content.Intent().apply {
            action = android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
            putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName)
        }
        runCatching { startActivity(intent) }
    }
}
