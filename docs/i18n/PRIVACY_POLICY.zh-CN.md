# 隐私政策 — MintLoupe

**开发者：** Northfield Software LTD (Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**生效日期：** 2026年12月27日

## 1. 离线优先架构与无强制登录
MintLoupe 的核心光学放大镜、谢尔顿 1–70 评级准则、贵金属熔值计算器和本地 Room 标本相册在您的设备上 100% 离线运行。无需注册账号，且应用不包含任何第三方广告 SDK。

## 2. 相机权限
`android.permission.CAMERA` 仅用于显示实时微距放大镜画面并在按需时捕获检查帧。除非您明确触发可选的 Pro AI 版别检查，否则绝不会上传相机帧。

## 3. 可选的 Pro 云端功能
- **Firebase AI Logic (Gemini 2.5 Flash)：** 当您明确点击*AI版别与 mint-mark 检查*时，检查帧和选定的钱币系列参数将被发送至 Gemini 2.5 Flash，以返回结构化的铸币标记与磨损点诊断。
- **可选的 Google 登录与 Cloud Firestore 同步：** 存储在受所有者范围安全规则保护的 Cloud Firestore (`mint-loupe`) 中的租户隔离账号 (`mint-loupe-vec36`) 下。
- **Google Play Billing：** 订阅和终身购买直接由 Google Play 处理。

## 4. 数据删除与联系方式
您随时可以在相册标签页中删除本地标本、在设置中登出，或通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求完全删除云端数据。
