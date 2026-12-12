<div align="center">
  <img src="docs/app_icon.png" alt="AE86极速提示音" width="110" />
  <h1>AE86极速提示音 (AE86 Speed Chime · 澎湃OS / Android / iOS)</h1>
  <p><strong>头文字D漫画风格的实时 GPS 车速监测与超速「キンコン！叮叮叮！」提示音 App（含小米澎湃OS 专版）</strong></p>

  <p>
    <a href="https://tony-wang1992.github.io/AE86-SpeedChime/">
      <img src="https://img.shields.io/badge/在线交互演示（带声音）-立即体验-e61f2b?style=for-the-badge" alt="在线演示" />
    </a>
    <a href="https://github.com/tony-wang1992/AE86-SpeedChime/releases/download/v1.2.0/AE86SpeedChime-Car8155-v1.2.0.apk">
      <img src="https://img.shields.io/badge/8155_车机横屏版-v1.2.0-22c55e?style=for-the-badge&logo=androidauto&logoColor=fff" alt="下载 8155 车机横屏版" />
    </a>
    <a href="https://github.com/tony-wang1992/AE86-SpeedChime/releases/download/v1.2.0/AE86SpeedChime-HyperOS-v1.2.0.apk">
      <img src="https://img.shields.io/badge/小米澎湃OS_专版-v1.2.0-ff6900?style=for-the-badge&logo=xiaomi&logoColor=fff" alt="下载小米澎湃OS专版" />
    </a>
    <a href="https://github.com/tony-wang1992/AE86-SpeedChime/releases/download/v1.2.0/AE86SpeedChime-Android-v1.2.0.apk">
      <img src="https://img.shields.io/badge/Android_通用版-v1.2.0-ffc214?style=for-the-badge&logo=android&logoColor=000" alt="下载 Android APK" />
    </a>
    <a href="https://github.com/tony-wang1992/AE86-SpeedChime/releases/download/v1.2.0/AE86SpeedChime-iOS-v1.2.0.ipa">
      <img src="https://img.shields.io/badge/iOS_灵动岛版-v1.2.0-f5f5f0?style=for-the-badge&logo=apple&logoColor=000" alt="下载 iOS IPA" />
    </a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-8.0%2B%20Kotlin%20Compose-22c55e?style=flat-square" />
    <img src="https://img.shields.io/badge/iOS-16.0%2B%20SwiftUI-007aff?style=flat-square" />
    <img src="https://img.shields.io/badge/GMS-零依赖（全品牌通用）-111111?style=flat-square" />
    <img src="https://img.shields.io/badge/CI%2FCD-GitHub%20Actions%20双端自动打包-e61f2b?style=flat-square" />
  </p>
</div>

---

## 🎮 在线交互演示与下载页（带真实声音）

无需安装 App，直接在浏览器中体验完整的头文字D漫画仪表盘与真实 AE86 超速「叮叮叮」提示音：

👉 **[点击打开在线演示与双端下载页（支持一键模拟秋名山加速、拖动车速滑块、调节阈值/音量/节奏及导入本地音频试听）](https://tony-wang1992.github.io/AE86-SpeedChime/)**

---

## 📦 全平台成品下载（v1.2.0 · 新增小米澎湃OS 专版）

前往 **[Releases v1.2.0 页面](https://github.com/tony-wang1992/AE86-SpeedChime/releases/latest)** 可直接下载全平台成品：

| 平台 | 成品文件 | 系统要求 | 专属特性与安装方式 |
| :--- | :--- | :--- | :--- |
| **车机横屏版 (8155)** | [`AE86SpeedChime-Car8155-v1.2.0.apk`](https://github.com/tony-wang1992/AE86-SpeedChime/releases/download/v1.2.0/AE86SpeedChime-Car8155-v1.2.0.apk) | Android 11 (API 30) / 骁龙 8155 QNX | **全分辨率自动识别与等比自适应缩放** + **横屏仪表座舱 UI** + **4 路 8155 硬件声道切换 (`BUS02_NAV` / `BUS01_ALARM` / `BUS01_SYS` / `BUS00_MEDIA`)** + **10%–200% 独立数字增益**，连接 CarPlay 时后台照常响铃 |
| **小米澎湃OS 专版** | [`AE86SpeedChime-HyperOS-v1.2.0.apk`](https://github.com/tony-wang1992/AE86-SpeedChime/releases/download/v1.2.0/AE86SpeedChime-HyperOS-v1.2.0.apk) | HyperOS 1/2/3 / MIUI | **焦点通知/超级岛协议 (`miui.focus.param`)** + 息屏 AOD + **X 轴马达同步振感** + **4×2 桌面小组件** + 一键直达澎湃自启动/神隐模式保活中心 |
| **Android 通用版** | [`AE86SpeedChime-Android-v1.2.0.apk`](https://github.com/tony-wang1992/AE86-SpeedChime/releases/download/v1.2.0/AE86SpeedChime-Android-v1.2.0.apk) | Android 8.0+ | 已签名直装；含 WakeLock 后台保活 + **全机型灵动岛悬浮胶囊（上岛）** |
| **iOS 版** | [`AE86SpeedChime-iOS-v1.2.0.ipa`](https://github.com/tony-wang1992/AE86-SpeedChime/releases/download/v1.2.0/AE86SpeedChime-iOS-v1.2.0.ipa) | iOS 16.0+ (iPhone X–18) | 静音保活音频通道 + **CarPlay 后台响铃** + **原生灵动岛 / 锁屏实时活动**，支持自签侧载安装 |

---

## 📝 更新日志

### v1.2.0（最新更新：8155 车机横屏版分辨率自动适配）
- **分辨率自动识别与等比自适应缩放**：新增 `AdaptiveDisplay.kt`，实时读取车机扣除顶部状态栏与底部空调栏后的实际可用窗口像素分辨率（支持 1280×720、1920×720、1920×1080、2560×1440、2880×1080、4K 及分屏模式），自动计算最优显示密度，彻底解决高分低 DPI 车机大屏字体、图标、按钮过小的问题。
- **仪表盘自适应放大与横屏驾驶舱优化**：解除左侧 AE86 漫画表盘 `1.15f` 缩放上限，按容器可用空间等比放大至最佳占比；按宽高比动态调整左右分栏（超宽带鱼屏 40:60 / 常规宽屏 46:54），左上角显示当前识别分辨率，并优化触控按钮高度与右侧面板间距。
- **设置页与悬浮胶囊同步适配**：调校设置页接入自适应密度与宽屏居中限宽布局（最大 `780dp`），车机版灵动岛悬浮胶囊同步等比放大。

---

## ✨ 双端核心功能

- **实时原生 GPS 测速 + 后台持续保活**
  - **Android 端**：基于原生 `LocationManager.GPS_PROVIDER`（**零 Google Play 服务依赖**，兼容国内全品牌手机）+ `foregroundServiceType="location"` 前台常驻定位服务，锁屏或切到高德 / 百度 / 腾讯地图导航持续监测。
  - **iOS 端**：基于 `CoreLocation` 导航级定位精度，已配置 `location` + `audio` 后台运行模式，锁屏与切后台无缝保活。
  - 双端均采用 EMA 指数平滑滤波（`0.35 / 0.65`）与 `2 km/h` 迟滞防抖，消除 GPS 漂移与临界点反复触发。
- **头文字D AE86 定制双音节叮叮声 + 混音播放**
  - 内置精准截取并做响度标准化的双音节金属电铃提示音（`ae86_chime.wav`，单次时长 `0.78s`，默认间隔 `1.20s`）。
  - 双端均采用混音模式（Android 不抢占音频焦点 / iOS `mixWithOthers`），响铃时与车载音乐、蓝牙音频、导航语音自然叠加，互不打断。
- **头文字D漫画分镜风 UI**
  - 黑白红高对比度漫画分镜面板 + 锐利硬阴影 + 随车速增强的放射状漫画速度线。
  - 36 段复古 AE86 数字弧形仪表盘 + 红色阈值三角标尺 + 超速时屏幕红框闪烁与倾斜弹跳的 `キンコン！叮叮叮！` 漫画拟声横幅。
- **自由调校与室内模拟测速**
  - **预警阈值**：30–200 km/h 自由调节，内置 `80` / `105 AE86 原厂` / `120 高速` / `140` 快捷档位。
  - **自定义音频**：支持从手机本地文件导入任意 `mp3 / wav / m4a / caf / ogg` 音频替换提示音，并支持一键恢复默认。
  - **室内模拟测速**：无需上路开车，打开「模拟测速」拖动滑块即可实时测试仪表动效与超速叮叮响铃。

---

## 🏗️ 项目结构（双端一体仓库）

```text
AE86SpeedChime/
├── .github/workflows/
│   ├── build-apk.yml                     # GitHub Actions 自动签名打包 Android APK 并发布 Release
│   └── build-ipa.yml                     # GitHub Actions 自动编译打包 iOS IPA 并发布 Release
├── docs/                                 # GitHub Pages 在线交互演示与下载页（带真实音频）
│   ├── index.html                        # 纯前端交互式 AE86 仪表盘 + Web Audio 响铃演示
│   ├── ae86_chime.wav                    # 定制 AE86 叮叮提示音
│   └── app_icon.png                      # 应用图标
├── app/                                  # Android 原生 Kotlin + Jetpack Compose 工程源码
│   └── src/main/
│       ├── AndroidManifest.xml           # 定位、前台服务、通知权限与 Service 声明
│       ├── res/raw/ae86_chime.wav        # 内置超速提示音资源
│       └── java/com/fujiwara/ae86speedchime/
│           ├── MainActivity.kt           # 主入口、运行时权限申请、屏幕常亮控制
│           ├── SpeedMonitorService.kt    # 前台定位保活 Service + 实时通知栏更新
│           ├── SpeedMonitorRepository.kt # 状态管理 (StateFlow)、迟滞逻辑、本地持久化
│           ├── ChimeAudioEngine.kt       # 混音 MediaPlayer 引擎与自定义音频加载
│           └── ui/                       # MangaComponents / MainScreen / SettingsSheet
├── ios/                                  # iOS 原生 SwiftUI 工程源码
│   ├── AE86SpeedChime.xcodeproj/         # Xcode 工程配置
│   └── AE86SpeedChime/
│       ├── AE86SpeedChimeApp.swift       # iOS App 入口
│       ├── SpeedMonitorManager.swift     # CoreLocation + AVAudioPlayer 后台测速与混音
│       ├── MangaComponents.swift         # 漫画速度线与 36 段 AE86 仪表盘
│       ├── ContentView.swift             # iOS 主界面
│       ├── SettingsView.swift            # iOS 调校设置页
│       └── ae86_chime.wav                # 定制 AE86 叮叮提示音
└── README.md
```

---

## 🔋 后台保活与权限设置建议

### Android 端
1. **定位权限**：首次点击「开始监测车速」时允许**精确定位**；如需长时间后台运行，在系统设置中设为 **「始终允许」**。
2. **通知权限**（Android 13+）：允许通知，以便前台服务在通知栏显示实时车速并防止系统回收进程。
3. **电池优化**：在「设置 → 应用管理 → AE86极速提示音 → 电池/省电策略」中设为 **「无限制」**（小米 HyperOS、华为 HarmonyOS、OPPO ColorOS、vivo OriginOS 强烈建议开启）。

### iOS 端
1. 首次启动允许定位后，前往 iPhone **「设置 → 隐私与安全性 → 定位服务 → AE86极速提示音」** 设为 **「始终」**，即可确保锁屏与切换导航 App 时持续监测并响铃。

---

## 🛠️ 自行编译指南

### 方式一：GitHub Actions 双端云端自动编译（推荐）
Fork 本仓库后，在 **Actions** 页面可一键触发：
- **Build & Release Android APK**（`ubuntu-latest`）：自动签名并生成 `AE86SpeedChime-Android-v1.0.0.apk`。
- **Build & Release iOS IPA**（`macos-latest`）：自动编译并生成 `AE86SpeedChime-iOS-v1.0.0.ipa`。

### 方式二：本地编译
- **Android**：使用 Android Studio（JDK 17 + Android SDK 35）打开项目根目录，执行 `gradle assembleDebug` 即可在 `app/build/outputs/apk/debug/` 生成 APK。
- **iOS**：在 Mac 上使用 Xcode 打开 `ios/AE86SpeedChime.xcodeproj` 直接运行或归档打包。

---

## 📄 开源说明

本项目仅供学习与个人驾车辅助娱乐使用，请遵守当地交通法规，安全驾驶，切勿超速行驶。
