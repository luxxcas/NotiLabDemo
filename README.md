# NotiLabDemo — 通知测试信号源

> ⚠️ **这是一个测试辅助工具，不是独立产品。**
>
> 本应用**唯一用途**是配合 [NotiLab](https://github.com/luxxcas/NotiLab) 验证"通知监听 / 拦截 / 替换 / 声音抑制"效果。它自己不做任何监听，只负责**稳定地产生带标记的通知**，供 NotiLab 捕获和分析。
>
> 如果你是在找"通知管理/铃声替换"类应用，**这个仓库不是你要找的东西**——请看 [NotiLab](https://github.com/luxxcas/NotiLab)。本仓库是它的配套测试夹具（test fixture），随 NotiLab 的开发验证需求演进，不适合日常使用。

## 功能

极简，只有两类通知：

- **带关键词**（正文含 `##`）— 触发 NotiLab 的关键词规则
- **不带关键词** — 纯文本，用于对照"未命中"行为

每条通知都带全局递增序号 + 时间戳（`seq=N@HH:mm:ss.SSS`），并写入 logcat。NotiLab 的诊断日志记录完整通知正文，两边一比对即可算出捕获时序。

所有通知走同一个渠道 `demo_signal`，声音可在系统设置里修改。

## 用法

### 1. 安装与授权

1. 安装本 APK 与 [NotiLab](https://github.com/luxxcas/NotiLab)
2. 给 NotiLab 授予"通知读取权限"（NLS）
3. 在 NotiLab 的规则里，把本 App（`com.luxxcas.notilabdemo`）加入来源应用
4. 给本 Demo 授予"发布通知"权限（Android 13+ 首次打开会弹窗）

### 2. 触发通知

**界面按钮**：打开本 App，点"发送带关键词通知"或"发送不带关键词通知"。

**adb 广播（推荐，可自动化）**：

```bash
# 带关键词（触发规则）
adb shell am broadcast -n com.luxxcas.notilabdemo/.TriggerReceiver \
    -a com.luxxcas.notilabdemo.POST --ez keyword true

# 不带关键词（对照）
adb shell am broadcast -n com.luxxcas.notilabdemo/.TriggerReceiver \
    -a com.luxxcas.notilabdemo.POST --ez keyword false

# 清空
adb shell am broadcast -n com.luxxcas.notilabdemo/.TriggerReceiver \
    -a com.luxxcas.notilabdemo.CLEAR
```

> 必须用显式组件 `-n com.luxxcas.notilabdemo/.TriggerReceiver`：Android 8+ 对静态 receiver 的隐式广播不生效。

### 3. 观察

```bash
adb logcat -s NotiLabDemo:I     # 本 App：发出的通知
adb logcat -s NotiLabDiag:D     # NotiLab：捕获/替换/抑制日志
```

两边正文一致，即可对齐分析。

## 构建

交由 GitHub Actions：push main 跑 CI（`assembleDebug`），手动触发 `release.yml` 产出 `notilabdemo.apk`。debug 签名（注意：CI runner 每次生成的 debug 签名不同，升级安装需先卸载旧版）。

## 仓库关系

- **NotiLab**（主项目）：https://github.com/luxxcas/NotiLab
- **NotiLabDemo**（本仓库）：NotiLab 的测试信号源，随主项目验证需求演进
