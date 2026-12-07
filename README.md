# NotiLabDemo

给 NotiLab 用的测试通知源。界面模拟微信通知，提供三个按钮：

1. **仅标题带关键词通知** — 标题含 `NotiLabTest`，正文不含
2. **仅正文带关键词通知** — 正文含 `NotiLabTest`，标题不含
3. **不带关键词的普通通知** — 标题和正文均不含关键词

每条通知都会带上序号与时间标记，便于与 NotiLab 的命中日志对照。另有“清空全部通知”按钮。

## 使用方法

1. 安装本应用并授予通知权限。
2. 在 NotiLab 中新建规则，关键词填 `NotiLabTest`，来源应用选 NotiLabDemo（或不选=全部）。
3. 依次点击三个按钮：前两个应触发规则，第三个应保持不变。
4. 可在 NotiLab「记录」页查看命中、瞬时抑制与替换结果。

## 说明

- 包名：`com.luxxcas.notilabdemo`
- 支持 Android 13–17
- 推送到 `main` 后由 GitHub Actions 构建 Debug APK
- 本项目只用于测试，不处理任何真实消息
