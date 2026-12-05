# NotiLabDemo — 通知测试信号源

> ⚠️ **这是一个测试辅助工具，不是独立产品。**
>
> 本应用**唯一用途**是配合 [NotiLab](https://github.com/luxxcas/NotiLab) 验证"通知监听 / 拦截 / 替换 / 声音抑制"效果。它自己不做任何监听，只负责**稳定地产生带标记的通知**，供 NotiLab 捕获和分析。
>
> 如果你是在找"通知管理/铃声替换"类应用，**这个仓库不是你要找的东西**——请看 [NotiLab](https://github.com/luxxcas/NotiLab)。本仓库是它的配套测试夹具（test fixture），随 NotiLab 的开发验证需求演进，不适合日常使用。

## 为什么需要它

真实 App（QQ、微信）的通知时序不可控、渠道结构复杂、且每次测试都要人工发消息。NotiLabDemo 解决这些痛点：

- **可控**：一条 adb 命令就能发任意类型通知，无需人工操作
- **可对齐**：每条通知的标题/正文都带全局递增序号 `@序号@时间`，NotiLab 的诊断日志会记录完整通知正文，两边日志一比对就能精确算出 NLS 回调延迟、确认捕获了哪条
- **可隔离**：每种测试场景走独立通知渠道，可以在系统设置里单独改某个渠道的声音（例如设为"无"来测试源头静音策略）
- **可连发**：支持一次发 N 条、指定间隔，用来复现竞态/时序问题

## 功能

四种通知类型 + 持续通知，各有固定渠道：

| 类型 | 渠道 ID | 说明 |
|---|---|---|
| 普通 | `demo_normal` | 系统默认通知音 |
| 关键词 | `demo_keyword` | 正文含 `##`，触发 NotiLab 的 M0 关键词规则 |
| 静音 | `demo_silent` | 渠道级无声音 |
| 自定义声音 | `demo_custom` | 可在系统设置里指定声音，测试渠道换声 |
| 持续 | 走 `demo_normal` | `ongoing=true`，测 NotiLab 是否正确跳过 |

## 用法

### 1. 安装与授权

1. 安装本 APK 与 [NotiLab](https://github.com/luxxcas/NotiLab)
2. 给 NotiLab 授予"通知读取权限"（NLS）
3. 在 NotiLab 的"应用"页勾选 `NotiLab 测试信号源`（或开启"监听全部"）
4. 给本 Demo 授予"发布通知"权限（Android 13+ 首次打开会弹窗）

### 2. 触发通知

**方式 A：界面按钮** — 打开本 App，点对应按钮。

**方式 B：adb 广播（推荐，可自动化）**

```bash
# 普通通知
adb shell am broadcast -a com.luxxcas.notilabdemo.POST --es type normal

# 关键词通知（触发 NotiLab 规则）
adb shell am broadcast -a com.luxxcas.notilabdemo.POST --es type keyword --es body "hello ## world"

# 静音渠道通知
adb shell am broadcast -a com.luxxcas.notilabdemo.POST --es type silent

# 连续发 5 条，间隔 200ms（测时序/竞态）
adb shell am broadcast -a com.luxxcas.notilabdemo.POST --es type normal --ei count 5 --el gap 200

# 清空全部通知
adb shell am broadcast -a com.luxxcas.notilabdemo.CLEAR

# 把一段 ASCII 文本写入系统剪贴板（再长按输入框粘贴，绕过中文输入法误转换）
adb shell am broadcast -n com.luxxcas.notilabdemo/.TriggerReceiver \
    -a com.luxxcas.notilabdemo.CLIPBOARD --es text "com.luxxcas.notilabdemo"
```

参数：
- `type`: `normal` / `keyword` / `silent` / `custom` / `ongoing`（默认 `normal`）
- `body`: 自定义正文（默认自动生成带序号的正文）
- `count`: 连发条数，1–50（默认 1）
- `gap`: 连发间隔毫秒，0–10000（默认 0）

### 3. 观察结果

本 App 每条通知都会打 logcat：

```bash
adb logcat -s NotiLabDemo:I
# I/NotiLabDemo: POST type=keyword channel=demo_keyword tag=12@14:35:22.431 body=[## 测试消息 seq=12@14:35:22.431]
```

NotiLab 侧：

```bash
adb logcat -s NotiLabDiag:D
```

两边的 `tag` / 正文一致，即可对齐分析。

## 构建

交由 GitHub Actions 构建（本地无需 Android SDK）：

- **CI**：push main / PR 时自动 `assembleDebug`
- **Release**：手动触发 `release.yml`，产出 `notilabdemo.apk`

APK 使用 debug 签名（固定、可覆盖安装）。

## 仓库关系

- **NotiLab**（主项目）：https://github.com/luxxcas/NotiLab
- **NotiLabDemo**（本仓库）：NotiLab 的测试信号源，随主项目验证需求演进
