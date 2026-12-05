package com.luxxcas.notilabdemo

import android.Manifest
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Main UI for the NotiLab test signal source. Buttons mirror what adb broadcast can do,
 * so a human can drive the same tests by hand when needed.
 */
class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationFactory.ensureChannels(this)
        requestNotificationPermissionIfNeeded()

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        val title = TextView(this).apply {
            text = getString(R.string.hint)
            textSize = 16f
            setPadding(0, 0, 0, padPx(12))
        }
        root.addView(title)

        val buttons = listOf(
            "发送普通通知（有声音）" to "normal",
            "发送关键词通知（##）" to "keyword",
            "发送静音渠道通知" to "silent",
            "发送自定义声音通知" to "custom",
            "发送持续通知（ongoing）" to "ongoing",
            "连续发送 5 条（间隔 200ms）" to "burst",
        )
        buttons.forEach { (label, type) ->
            root.addView(Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener {
                    if (type == "burst") {
                        repeat(5) { NotificationFactory.post(this@MainActivity, "normal") }
                        appendStatus("已连续发送 5 条普通通知")
                    } else {
                        val tag = NotificationFactory.post(this@MainActivity, type)
                        appendStatus("已发送 $type · $tag")
                    }
                }
            })
        }

        root.addView(Button(this).apply {
            text = "清空全部通知"
            isAllCaps = false
            setOnClickListener {
                NotificationFactory.clearAll(this@MainActivity)
                appendStatus("已清空通知")
            }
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

    private fun appendStatus(line: String) {
        statusText.append("\n• $line")
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001
                )
            }
        }
    }

    private fun openNotificationSettings() {
        val intent = android.content.Intent().apply {
            action = android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
            putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName)
        }
        runCatching { startActivity(intent) }.onFailure {
            Toast.makeText(this, "无法打开通知设置", Toast.LENGTH_SHORT).show()
        }
    }
}
