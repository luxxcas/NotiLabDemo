package com.luxxcas.notilabdemo

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationFactory.ensureChannel(this)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
        setContent {
            val controller = remember { ThemeController(ColorSchemeMode.MonetSystem) }
            MiuixTheme(controller = controller) {
                Scaffold(topBar = { SmallTopAppBar(title = "NotiLab 测试通知") }) { padding ->
                    DemoScreen(padding)
                }
            }
        }
    }
}

@Composable
private fun DemoScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val status = remember { mutableStateOf("点击按钮发送测试通知，观察 NotiLab 的命中记录。") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "关键词：${NotificationFactory.KEYWORD}",
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )

        Button(
            onClick = {
                val tag = NotificationFactory.post(context, NotificationFactory.Mode.TITLE_KEYWORD)
                status.value = "已发送：仅标题带关键词 · $tag"
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(text = "仅标题带关键词通知") }

        Button(
            onClick = {
                val tag = NotificationFactory.post(context, NotificationFactory.Mode.BODY_KEYWORD)
                status.value = "已发送：仅正文带关键词 · $tag"
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(text = "仅正文带关键词通知") }

        Button(
            onClick = {
                val tag = NotificationFactory.post(context, NotificationFactory.Mode.PLAIN)
                status.value = "已发送：普通通知 · $tag"
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(text = "不带关键词的普通通知") }

        TextButton(
            text = "清空全部通知",
            onClick = { NotificationFactory.clearAll(context); status.value = "已清空全部通知" },
            modifier = Modifier.fillMaxWidth(),
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Text(text = status.value, style = MiuixTheme.textStyles.body2)
        }
    }
}
