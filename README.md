<div align="center">

<img src="docs/logo.svg" width="92" height="92" alt="RingSMS Logo" />

# 短信强提醒 · RingSMS

**让关键短信再也漏不掉的现代 Android 智能提醒工具**

[![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)

[核心特性](#-核心特性) · [工作流程](#-工作流程) · [快速开始](#-快速开始) · [设计理念](#-设计理念) · [隐私声明](#-隐私与安全声明)

</div>

---

还在为漏看关键短信拍大腿？**短信强提醒 (RingSMS)** 帮你把重要短信变成“叫得醒你”的强提醒：

* 🚗 **交警违停劝离** —— 解决一觉醒来发现 15 分钟挪车时间没了、喜提贴单的痛；
* 🔥 **服务器半夜告警** —— 别等业务挂了才看到，CPU 飙红直接走闹钟通道把你摇醒；
* 💸 **银行大额动账** —— 每一笔真金白银的变动第一时间响铃 + 推送，心里更有底；
* 📢 **响铃 + 多渠道同步轰炸** —— 命中规则后自动提取关键信息，突破静音播放本地音乐，并同步推送至钉钉、微信或自定义 Webhook。

---

## 📸 界面预览

[![薄荷奶油主题界面示意：从首页守护、违停短信识别到全屏响铃提醒](docs/screenshots/mint-preview.png)](docs/screenshots/mint-preview.png)

首页基于实拍调整为「薄荷奶油」配色。识别结果与全屏提醒按界面源码绘制，使用内置违停示例。[查看首页实拍](docs/screenshots/home.png)

## ✨ 核心特性

| 模块 | 能力亮点 |
| :--- | :--- |
| 🤖 **AI 提示词助手** | 新建规则默认 **1 → 2 → 3 分步引导**，自动生成含正反向正则的提示词，一键拉起 **豆包 / 元宝 / DeepSeek / ChatGPT / Gemini**，回来后智能提取并自动填表 |
| 🧠 **去黑话中文变量** | 告别 `{{group1}}` 等程序术语，直接点击 **`{{车牌号}}`**、**`{{违停地点}}`** 等中文变量拼装提醒文案；内置「违停贴单警告」开箱即用 |
| 🎵 **闹钟级本地响铃** | 基于 `ForegroundService` + `Media3 (ExoPlayer)`，支持 **闹钟通道（`USAGE_ALARM`）突破静音**、本地音频挑选、通知栏一键停止与锁屏全屏接管页 |
| 🌐 **多渠道远程推送** | 原生支持 **钉钉群机器人（含 `HmacSHA256` 加签）**、**企业微信机器人**、**WxPusher 个人微信** 与 **自定义 Webhook（JSON 模板 + Bearer 鉴权）** |
| 🎨 **34 款精选主题** | 「主题工坊」内置 34 款高对比撞色与自然渐变主题，自动计算梯度亮度反色，浅色/深色模式无缝切换 |
| 🛡️ **脱敏诊断日志** | 滚动记录最多 300 条 / 128 KB，自动打码手机号、验证码、车牌与 Webhook 密钥，支持一键复制排障 |

---

## 🔄 工作流程

```mermaid
flowchart LR
    A["📩 收到短信<br/>SMS_RECEIVED"] --> B["🧹 5秒防重 & 冷却检查"]
    B --> C["🔍 正则规则匹配<br/>提取中文变量"]
    C -->|命中| D{"⚡ 多渠道并发分发"}
    D --> E["🎵 本地响铃<br/>闹钟通道 + 锁屏页"]
    D --> F["💬 钉钉 / 企业微信<br/>WxPusher / Webhook"]
    D --> G["📝 触发账单 &<br/>脱敏诊断日志"]
```

---

## 🚀 快速开始

### 环境要求
* **JDK**：17+（推荐 17 / 21）
* **Android SDK**：`compileSdk = 35`、`minSdk = 26`（Android 8.0+）

### 编译与安装

在项目根目录 `local.properties` 中配置你的 `sdk.dir` 后：

#### 1. 调试版（Debug）
```powershell
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

#### 2. 正式版（Release，约 2.2 MB，已开启 R8 混淆与资源裁剪）
如需构建可直接安装的签名正式版，先在项目根目录生成本地签名证书并创建 `keystore.properties`（均已加入 `.gitignore`，不会提交到 Git）：

```properties
storeFile=../ringsms-release.jks
storePassword=你的密码
keyAlias=ringsms
keyPassword=你的密码
```

然后执行编译与安装：

```powershell
.\gradlew.bat assembleRelease
adb install -r app\build\outputs\apk\release\app-release.apk
```

> [!NOTE]
> 若手机上此前安装过 Debug 版，切换安装 Release 版前需先卸载旧版（`adb uninstall com.one066.smsnotify`），避免签名不一致导致覆盖安装失败。

> [!TIP]
> 在首页点开 **「违停贴单警告」**，展开 **「识别测试（不响铃）」**，点击 **「填入违停示例」** 即可查看匹配结果和提取内容。要试听铃声或验证所选远程渠道，请使用同页的 **「试响铃并发送测试提醒」**。

---

## 🎯 设计理念

1. **立体感与呼吸感（3D Glass & Breathing Motion）**
   * 自研 `GlassDepthCard` 悬浮卡片体系：用彩色环境投影与渐变高光描边替代生硬分割线。
   * 首页守护大卡片左侧配备 **径向渐变透明光晕 + 翠绿呼吸声波灯**（`BreathingSonarOrb`），在保持“绿灯代表守护中”通用直觉的同时，能在 34 款彩色主题上自然融合；删除操作采用克制的语义珊瑚红。
   * 底部悬浮胶囊导航栏（`FloatingNavDock`）搭配充裕留白，呈现轻盈通透的现代软件质感。
2. **亮度自适应色彩系统**
   * 通过 `ColorUtils.calculateLuminance` 自动判断梯度亮度：浅亮渐变自动切换深墨色文字，深/艳渐变自动搭配纯白文字，确保所有主题下都具备高对比度与可读性。

   [![主题工坊配色示意图，同一张首页守护卡片分别采用薄荷奶油、兰花淡紫、赤陶陶土、冰川灰蓝、深流青靛和落日鎏金六款主题](docs/screenshots/theme-gallery.png)](docs/screenshots/theme-gallery.png)

3. **面向普通人的交互设计**
   * 复杂正则表达式默认收纳进「高级识别规则」折叠区；「效果试测」直接用大白话展示会触发什么提醒，以及未命中的具体原因。

---

## 🔒 隐私与安全声明

> [!NOTE]
> **全程本地运行，绝不私自上传任何短信数据。**

* **本地闭环**：短信监听、正则匹配、音频播放、触发记录以及规则配置全部在手机本地完成（Room + DataStore），**没有任何后台统计、埋点或云端收集服务器**。
* **唯一联网场景**：**仅在你主动配置并开启了远程通知渠道（钉钉 / 企业微信 / WxPusher / 自定义 Webhook）且触发命中（或点击“发送测试”）时**，才会向你填写的对应地址发起 HTTP 请求。
* **日志自动脱敏**：本地排障诊断日志会自动打码手机号、4–8 位数字验证码、车牌号及 Webhook 密钥参数，导出分享更安心。

---

## 🧱 技术栈与项目结构

* **语言 & UI**：Kotlin + Jetpack Compose + Material 3
* **架构**：单 Activity + MVVM / UDF (`StateFlow`) + `AppContainer` 轻量依赖注入
* **数据存储**：Room (`sms_rules`, `notification_channels`, `sms_logs`) + Jetpack DataStore + 滚动诊断日志文件
* **媒体与网络**：AndroidX Media3 (`ExoPlayer`) + OkHttp + Kotlinx Serialization

<details>
<summary>📂 展开查看完整项目目录结构</summary>

```text
app/src/main/java/com/one066/smsnotify/
├── data/
│   ├── local/           # Room Database, DAO, Entity, SettingsStore, AppDiagnosticLogger
│   └── repository/      # SmsRepository
├── domain/
│   ├── channel/         # NotificationChannelHandler 抽象接口
│   ├── engine/          # RegexMatcher, SmsDeduplicator, TemplateRenderer, AiPromptHelper
│   └── model/           # SmsRule, NotificationChannelConfig, SmsLog, IncomingSms
├── service/
│   ├── SmsBroadcastReceiver.kt      # SMS_RECEIVED 广播监听与长短信合并
│   ├── BootCompletedReceiver.kt     # 开机/更新自启唤醒广播接收器
│   ├── AlarmPlaybackService.kt      # 前台服务 + ExoPlayer 音乐/闹钟播放
│   ├── LocalAudioChannelHandler.kt  # 本地响铃分发器
│   ├── RemoteChannelSender.kt       # 钉钉 / 企业微信 / WxPusher / Webhook 发送器
│   └── ActionDispatcher.kt          # 规则匹配与多渠道调度中心
└── ui/
    ├── theme/           # 34 款主题预设 (ThemePresets.kt) 与 Material 3 主题
    ├── components/      # GlassDepthCard, BreathingSonarOrb, FloatingNavDock
    ├── rules/           # 首页守护卡片、规则卡片、模拟试测弹窗
    ├── editor/          # 规则编辑器、AI 提示词助手抽屉、效果试测
    ├── logs/            # 触发历史记录页
    ├── settings/        # 渠道管理抽屉、34 款主题工坊、权限引导、脱敏诊断日志
    └── alarm/           # 锁屏全屏响铃控制页
```

</details>

<details>
<summary>📱 权限与国产 ROM（小米 / HyperOS / MIUI 等）适配提示</summary>

1. 首次使用请授予 **短信读取** 与 **通知** 权限，并在系统设置中开启 **忽略电池优化** 与 **允许自启动**。
2. 若在小米澎湃 OS / MIUI 等系统上需要监听验证码或通知类短信，请在系统「应用权限管理」中允许本应用读取通知类短信。

</details>
