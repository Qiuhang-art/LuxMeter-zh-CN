<p align="center"><img src="logo.svg" width="80" alt="LuxMeter"></p>

# LuxMeter 简体中文版

适用于 Android 的胶片摄影测光表。用手机摄像头或光线传感器测光，也可以按阳光 16 法则估算曝光。选好胶片和拍摄感光度后，可查看推荐的快门或光圈，并按卷记录拍摄参数。

**[下载 Android 安装包](https://github.com/Qiuhang-art/LuxMeter-zh-CN/releases/download/v1.0.6-zh.1/LuxMeter-1.0.6-zh-CN.apk)** · [版本说明与汉化补丁](https://github.com/Qiuhang-art/LuxMeter-zh-CN/releases/tag/v1.0.6-zh.1) · [原版英文说明](README.upstream.md)

本项目是基于 [gdwrd/LuxMeter 1.0.6](https://github.com/gdwrd/LuxMeter/tree/1ef7d759d6dfafe57a1f10f1c1f4fb5ed7e73e59) 的非官方中文预览版。中文界面保留胶片商品名，以及 ISO、EI 和 EV 等常用标记。

| 测光 | 胶卷 | 设置 |
|:---:|:---:|:---:|
| ![测光页](docs/zh-CN/zh-meter-permission.png) | ![胶卷管理](docs/zh-CN/zh-rolls.png) | ![测光设置](docs/zh-CN/zh-settings.png) |

## 安装与语言

1. 在 Android 7.0 或更新系统上下载并打开上方的 APK。首次使用摄像头测光时，请授予相机权限。
2. 系统使用简体中文时，应用显示为 **LuxMeter 测光表**。Android 13 及以上系统也可在应用语言设置中单独选择简体中文或英语。
3. 测光页可上下滚动。先选择胶片和拍摄感光度，再选择光圈优先、快门优先或手动曝光。锁定读数后可将曝光参数保存到当前胶卷。

此 APK 使用调试签名和包名 `com.nsheremet.luxmeter.debug`，可与上游正式版共存，数据各自独立。同签名的预览版会被更新。若系统提示签名冲突，请先妥善保存拍摄记录，卸载会清除本地数据。

## 汉化内容

- 测光、相机配置、曝光补偿、滤镜减光、景深、校准和阳光 16 法则。
- 胶片库、迫冲、倒易律失效校正说明、长曝光计时和胶卷记录。
- 操作提示、错误消息与无障碍朗读。保留用户填写的名称和备注，以及原版 CSV 格式。

本版包含 483 条中英文资源，见 [简体中文](app/src/main/res/values-zh/localization.xml) 和 [英文](app/src/main/res/values/localization.xml)。原有曝光计算保持不变。183 项本地自动化测试通过，其中 12 项针对中文界面。截图来自 Robolectric 测试。尚未实机验证摄像头和光线传感器，重要拍摄前建议与参考测光表对比。

## 从源码构建

使用 JDK 21、Android SDK Platform 36.1 和 Build Tools 36.0.0。配置 `ANDROID_HOME` 后，在仓库根目录运行以下命令。

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

macOS 或 Linux 可用 `./gradlew`。生成的 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。自行构建的调试签名通常与此处下载的版本不同。

如需将汉化单独应用至上游 v1.0.6，可下载发布页的 `.patch`，在干净的上游源码目录运行 `git apply LuxMeter-1.0.6-zh-CN.patch`。本仓库已包含这些改动。

## 来源与许可

感谢 [LuxMeter 原项目](https://github.com/gdwrd/LuxMeter) 的作者和贡献者。本仓库保留上游 Git 历史和 [Apache License 2.0](LICENSE)，新增简体中文支持、中文测试与预览截图。上游自动发布流程保存在 [工作流示例](docs/android-ci.upstream.yml) 中，未启用。
