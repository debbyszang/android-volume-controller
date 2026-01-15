# 📱 Android 音量控制器

<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="App Icon" width="120"/>
</p>

<p align="center">
  <strong>开源 · 免费 · 无广告</strong>
</p>

<p align="center">
  一款现代化的 Android 音量控制应用，支持快速设置磁贴、通知栏控制和自定义音量调节
</p>

<p align="center">
  <a href="#功能特性">功能特性</a> •
  <a href="#快速开始">快速开始</a> •
  <a href="#使用说明">使用说明</a> •
  <a href="#系统要求">系统要求</a> •
  <a href="#贡献">贡献</a>
</p>

---

## ✨ 功能特性

### 🎯 核心功能
- **🔧 快速设置磁贴**：在下拉快捷面板添加音量控制磁贴，一键调节音量
- **🔊 三种音量类型**：支持媒体、铃声、通知三种独立音量控制
- **🎨 自定义音量档位**：长按磁贴可自定义音量值（0-100%）
- **⚡ 一键静音/恢复**：快速静音所有音量或恢复到自定义值
- **📊 视觉反馈**：彩色音量级别指示和实时百分比显示

### 🎨 设计亮点
- **Material Design 3**：现代化界面设计，符合最新设计规范
- **动态颜色**：支持 Android 12+ 动态主题颜色
- **触觉反馈**：操作时提供触觉振动反馈
- **流畅动画**：精心打磨的 UI 动画和过渡效果

### 🚀 便捷体验
- **无需打开应用**：通过快速设置磁贴直接控制音量
- **权限最小化**：仅需音频设置权限，无需网络等敏感权限
- **轻量高效**：APK 仅 10MB，内存占用小
- **开源透明**：完全开源，无广告，无数据收集

---

## 📥 快速开始

### 方式一：直接安装（推荐）

1. **下载最新版本**
   - 前往 [Releases](../../releases) 页面
   - 下载 `VolumeController-v4.3-new-icon.apk`

2. **安装应用**
   ```bash
   # 通过 adb 安装
   adb install VolumeController-v4.3-new-icon.apk
   
   # 或直接在手机上点击 APK 文件安装
   ```

3. **添加快速设置磁贴**
   - 下拉通知栏，展开快速设置面板
   - 点击编辑按钮（通常是铅笔图标）
   - 找到"音量控制"磁贴并拖入面板

### 方式二：从源码构建

```bash
# 1. 克隆仓库
git clone https://github.com/yourusername/volume-controller.git
cd volume-controller

# 2. 构建 Debug APK
./gradlew assembleDebug

# 3. 安装到设备
./gradlew installDebug
```

---

## 📖 使用说明

### 1️⃣ 快速设置磁贴使用

#### 点击磁贴
- **第一次点击**：静音所有音量（媒体、铃声、通知）
- **第二次点击**：恢复到自定义音量值
- **视觉反馈**：磁贴会显示当前音量状态

#### 长按磁贴（自定义音量）
1. 长按快速设置磁贴
2. 在弹出的应用界面中设置自定义音量值（0-100%）
3. 点击"保存自定义音量"
4. 下次点击磁贴恢复时将使用该值

### 2️⃣ 应用内控制

打开应用后，可以：
- **拖动滑块**：精确调节媒体、铃声、通知三种音量
- **实时显示**：查看当前音量百分比和彩色级别指示
- **快速操作**：使用"静音"和"恢复默认"按钮
- **自定义设置**：设置恢复时使用的音量值

---

## 🔧 系统要求

| 项目 | 要求 |
|------|------|
| **最低 Android 版本** | Android 6.0 (API 23) |
| **目标 Android 版本** | Android 14 (API 34) |
| **HarmonyOS 兼容** | HarmonyOS 4.2.0+ |
| **架构支持** | ARM64-v8a, ARMv7, x86, x86_64 |
| **存储空间** | 约 15 MB |

### 必需权限

```xml
<!-- 音频设置权限：用于调节系统音量 -->
<uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS"/>
```

**无需其他敏感权限**：不需要网络、存储、位置等权限

---

## ❓ 常见问题

<details>
<summary><b>Q: 点击磁贴没有反应？</b></summary>

A: 请检查：
1. 应用是否已授予"音频设置修改"权限
2. 在系统设置 → 应用管理中找到本应用，确认权限已开启
3. 尝试重新添加磁贴
</details>

<details>
<summary><b>Q: 如何修改自定义音量值？</b></summary>

A: 长按快速设置磁贴 → 进入应用 → 调整滑块到期望值 → 点击"保存自定义音量"
</details>

<details>
<summary><b>Q: 在某些设备上无法使用？</b></summary>

A: 部分定制系统（MIUI、EMUI 等）可能需要：
1. 允许应用后台运行
2. 关闭电池优化限制
3. 在权限设置中授予"修改系统设置"权限
</details>

<details>
<summary><b>Q: 应用是否收集数据？</b></summary>

A: **完全不收集任何数据**。本应用：
- 无网络权限，无法联网
- 无存储权限，无法读写文件
- 仅调用系统音量 API，所有操作在本地完成
- 开源代码可审查
</details>

---

## 🛠️ 技术栈

- **开发语言**：Kotlin
- **UI 框架**：Jetpack Compose + Material Design 3
- **架构模式**：MVVM + Clean Architecture
- **系统 API**：AudioManager, TileService
- **最小 SDK**：API 23 (Android 6.0)
- **目标 SDK**：API 34 (Android 14)

---

## 🤝 贡献

欢迎贡献代码、提交 Issue 或建议功能！请阅读 [贡献指南](CONTRIBUTING.md) 了解详情。

### 开发构建

```bash
# 克隆项目
git clone https://github.com/yourusername/volume-controller.git

# 构建 Debug 版本
./gradlew assembleDebug

# 运行测试
./gradlew test

# 安装到设备
./gradlew installDebug
```

---

## 📄 许可证

本项目采用 [MIT 许可证](LICENSE)。

**开源 · 免费 · 无广告 · 无数据收集**

---

## 🌟 支持项目

如果这个项目对你有帮助，请：
- ⭐ 给项目点个 Star
- 🐛 提交 Bug 报告和功能建议
- 🔧 贡献代码改进
- 📢 推荐给朋友使用

---

<p align="center">
  Made with ❤️ for Android Users
</p>

<p align="center">
  <sub>没有广告 · 没有追踪 · 只为更好的音量控制体验</sub>
</p>
