<div align="center">
  <img src="docs/app_icon.png" alt="AE86 极速叮叮" width="110" />
  <h1>AE86 极速叮叮 (AE86SpeedChime-Android)</h1>
  <p><strong>头文字D漫画风格的 Android 实时 GPS 车速监测与超速「キンコン！叮叮叮！」提示音 App</strong></p>

  <p>
    <a href="https://tony-wang1992.github.io/AE86SpeedChime-Android/">
      <img src="https://img.shields.io/badge/在线交互演示（带声音）-立即体验-e61f2b?style=for-the-badge" alt="在线演示" />
    </a>
    <a href="https://github.com/tony-wang1992/AE86SpeedChime-Android/releases/download/v1.0.0/AE86SpeedChime-Android-v1.0.0.apk">
      <img src="https://img.shields.io/badge/下载_Android_APK-v1.0.0-ffc214?style=for-the-badge&logo=android&logoColor=000" alt="下载 Android APK" />
    </a>
    <a href="https://github.com/tony-wang1992/AE86SpeedChime-Android/releases/download/v1.0.0/AE86SpeedChime-iOS-v1.0.0.ipa">
      <img src="https://img.shields.io/badge/下载_iOS_IPA-v1.0.0-f5f5f0?style=for-the-badge&logo=apple&logoColor=000" alt="下载 iOS IPA" />
    </a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-8.0%2B%20Kotlin%20Compose-22c55e?style=flat-square" />
    <img src="https://img.shields.io/badge/iOS-16.0%2B%20SwiftUI-007aff?style=flat-square" />
    <img src="https://img.shields.io/badge/GMS-零依赖（全品牌通用）-111111?style=flat-square" />
  </p>
</div>

---

## 🎮 在线交互演示（带真实声音）

无需安装 App，直接在浏览器中体验完整的头文字D漫画仪表盘与真实 AE86 超速「叮叮叮」提示音：

👉 **[点击打开在线演示界面（支持一键模拟秋名山加速、拖动车速滑块、调节阈值/音量/节奏及导入本地音频试听）](https://tony-wang1992.github.io/AE86SpeedChime-Android/)**

---

## 📦 双端成品下载（Android APK + iOS IPA）

前往 **[Releases v1.0.0 页面](https://github.com/tony-wang1992/AE86SpeedChime-Android/releases/latest)** 可直接下载双端成品：

| 平台 | 成品文件 | 系统要求 | 安装方式 |
| :--- | :--- | :--- | :--- |
| **Android** | [`AE86SpeedChime-Android-v1.0.0.apk`](https://github.com/tony-wang1992/AE86SpeedChime-Android/releases/download/v1.0.0/AE86SpeedChime-Android-v1.0.0.apk) | Android 8.0+ | 已签名，手机端直接点击安装 |
| **iOS** | [`AE86SpeedChime-iOS-v1.0.0.ipa`](https://github.com/tony-wang1992/AE86SpeedChime-Android/releases/download/v1.0.0/AE86SpeedChime-iOS-v1.0.0.ipa) | iOS 16.0+ | 使用 AltStore / SideStore / Sideloadly / 轻松签 / TrollStore 自签安装 |

> 本仓库同时包含完整的 **Android（Kotlin + Jetpack Compose）** 与 **iOS（SwiftUI）** 双端源码，以及 GitHub Actions 双端自动编译发布工作流。

---

## ✨ 核心功能

- **实时原生 GPS 测速 + 前台服务后台保活**
  - 基于 Android 原生 `LocationManager.GPS_PROVIDER`，**不依赖 Google Play 服务（GMS）**，完美兼容小米、华为、荣耀、OPPO、vivo、三星、Pixel 等全部机型。
  - 内置 `foregroundServiceType="location"` 前台定位服务，常驻通知栏实时显示当前车速与超速预警，锁屏或切换至高德 / 百度 / 腾讯地图导航时持续稳定监测。
  - 采用轻度 EMA 指数平滑滤波（`0.35 / 0.65`）与 `2 km/h` 迟滞区间防抖，消除 GPS 漂移与临界点反复触发。
- **头文字D AE86 定制双音节叮叮声 + 混音播放**
  - 内置清晰截取并做响度标准化的双音节金属电铃提示音（`res/raw/ae86_chime.wav`，单次时长 `0.78s`，默认间隔 `1.20s`）。
  - 播放提示音时**不抢占系统音频焦点**，与车载音乐、蓝牙音频、导航语音播报自然混音，互不打断。
- **头文字D漫画分镜风 UI**
  - 黑白红高对比度漫画分镜面板 + 锐利硬阴影 + 随车速增强的放射状漫画速度线。
  - 36 段复古 AE86 数字弧形仪表盘 + 红色阈值三角标尺 + 超速时屏幕红框闪烁与倾斜弹跳的 `キンコン！叮叮叮！` 漫画拟声横幅。
- **自由调校与室内模拟测速**
  - **预警阈值**：30–200 km/h 自由调节，内置 `80` / `105 AE86 原厂` / `120 高速` / `140` 快捷档位。
  - **自定义音频**：支持通过系统文件选择器导入任意 `mp3 / wav / m4a / ogg / flac` 音频替换提示音，并支持一键恢复默认。
  - **室内模拟测速**：无需上路开车，打开「模拟测速」拖动滑块即可实时测试仪表动效与超速叮叮响铃。

---

## 🏗️ 项目结构

```text
AE86SpeedChime-Android/
├── .github/workflows/
│   ├── build-apk.yml                     # GitHub Actions 自动签名打包 Android APK 并发布 Release
│   └── build-ipa.yml                     # GitHub Actions 自动编译打包 iOS IPA 并发布 Release
├── docs/                                 # GitHub Pages 在线交互演示界面（带真实音频）
│   ├── index.html                        # 纯前端交互式 AE86 仪表盘 + Web Audio 响铃演示
│   ├── ae86_chime.wav                    # 定制 AE86 叮叮提示音
│   └── app_icon.png                      # 应用图标
├── ios/                                  # iOS 原生 SwiftUI 工程源码
│   ├── AE86SpeedChime.xcodeproj/         # Xcode 工程配置
│   └── AE86SpeedChime/
│       ├── AE86SpeedChimeApp.swift       # iOS App 入口
│       ├── SpeedMonitorManager.swift     # CoreLocation + AVAudioPlayer 后台测速与混音
│       ├── MangaComponents.swift         # 漫画速度线与 36 段 AE86 仪表盘
│       ├── ContentView.swift             # iOS 主界面
│       ├── SettingsView.swift            # iOS 调校设置页
│       └── ae86_chime.wav                # 定制 AE86 叮叮提示音
├── app/src/main/
│   ├── AndroidManifest.xml               # 定位、前台服务、通知权限与 Service 声明
│   ├── res/
│   │   ├── raw/ae86_chime.wav            # 内置超速提示音资源
│   │   ├── mipmap-xxxhdpi/               # 应用图标
│   │   └── values/                       # 应用名称与暗黑漫画主题
│   └── java/com/fujiwara/ae86speedchime/
│       ├── MainActivity.kt               # 主入口、运行时权限申请、屏幕常亮控制
│       ├── SpeedMonitorService.kt        # 前台定位保活 Service + 实时通知栏更新
│       ├── SpeedMonitorRepository.kt     # 状态管理 (StateFlow)、迟滞逻辑、本地持久化
│       ├── ChimeAudioEngine.kt           # 混音 MediaPlayer 引擎与自定义音频加载
│       └── ui/
│           ├── MangaComponents.kt        # 漫画速度线、分镜面板、36 段 AE86 弧形仪表
│           ├── MainScreen.kt             # 主界面（藤原豆腐店顶栏、仪表、遥测、控制栏）
│           └── SettingsSheet.kt          # AE86 调校设置页（阈值、音量、节奏、音频导入）
└── README.md
```

---

## 🔋 后台保活与权限设置建议

为了确保锁屏或切到地图导航后台时不被系统杀进程，建议按以下方式配置：

1. **定位权限**：首次点击「开始监测车速」时允许**精确定位**；如需长时间后台运行，在系统设置中将定位权限设为 **「始终允许」**。
2. **通知权限**（Android 13+）：允许通知权限，以便前台服务在通知栏显示实时车速并防止系统回收进程。
3. **电池优化**：在系统「设置 → 应用管理 → AE86 极速叮叮 → 省电策略/电池」中设为 **「无限制」**（小米/红米 HyperOS、华为 HarmonyOS、OPPO/一加 ColorOS、vivo OriginOS 强烈建议开启）。

---

## 🛠️ 本地或云端自行编译

### 方式一：GitHub Actions 一键云端编译（推荐）
Fork 本仓库后，在 **Actions** 页面运行 **Build & Release Android APK**，约 1–2 分钟即可自动生成签名好的 `AE86SpeedChime-Android-v1.0.0.apk`。

### 方式二：Android Studio / Gradle 本地编译
1. 使用 Android Studio（支持 JDK 17、Android SDK 35）打开本项目根目录。
2. 等待 Gradle Sync 完成，或执行命令：
   ```bash
   gradle assembleDebug
   ```
3. 在 `app/build/outputs/apk/debug/` 目录即可获得 `app-debug.apk`。

---

## 📄 开源许可

本项目仅供学习与个人车机/驾车辅助娱乐使用，请遵守当地交通法规，安全驾驶，切勿超速行驶。
