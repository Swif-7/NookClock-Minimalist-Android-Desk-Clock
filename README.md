# NookClock

<img src="docs/assets/readme-banner.svg" alt="NookClock 黑白灰胶囊极简横幅：让旧手机，成为桌面时钟" width="100%" />

把老旧 Android 手机重新利用为横屏桌面数字时钟。NookClock 使用原生 Java 与 Android SDK 绘制界面，不依赖跨平台框架，也不依赖网络服务。

> 当前处于早期迭代阶段。核心功能已在 Android 7.0 真机上验证，Android 5.0 实机兼容性仍待验证。

## 设计原则

- **轻量**：单应用模块，APK 小于 1 MB，无第三方运行时库。
- **离线**：无网络权限、无广告、无统计、无后台常驻服务。
- **克制**：黑白灰胶囊界面，减少分隔线和非必要装饰。
- **独立配置**：每款预设分别保存背景、显隐、位置和缩放，方便来回切换。

## 功能概览

| 模块 | 当前能力 |
|---|---|
| 数字时钟 | 12/24 小时制、秒、日期、星期、横屏沉浸式全屏 |
| 时钟预设 | 经典时钟、宽体堆叠、ASCII 秒矩阵、瑞士极简、瑞士极简 · 白字 |
| 背景 | 静态图片、顺序轮播、日间/夜间切换、预设配套默认背景 |
| 布局调整 | 支持的元素可独立拖动和缩放；ASCII 矩阵支持整体缩放 |
| 复位 | 二次确认后恢复当前预设的布局或矩阵大小，不影响背景和其他预设 |
| 显示控制 | 保持常亮、应用内亮度调节、12/24 小时制切换 |
| 资源管理 | 图片降采样、预渲染缩略图、页面不可见时停止刷新任务 |

## 时钟预设

| 预设 | 默认字体 | 调整能力 |
|---|---|---|
| 经典时钟 | 系统无衬线字体 | 元素显隐、排列、位置及独立缩放 |
| 01 宽体堆叠 | Oxanium ExtraBold | 固定布局；29% 字形底部下沉；交错滚动 |
| 02 ASCII 秒矩阵 | Monocraft Black | 紧凑点阵、逐秒高亮、50%–250% 整体缩放 |
| 03 瑞士极简 | Maple Mono Regular | 元素显隐、独立位置和缩放 |
| 04 瑞士极简 · 白字 | Maple Mono Regular | 深色默认背景与白色文字；调整能力同 03 |

固定布局的预设不会开放无意义的单元素拖动。ASCII 的调整模式只提供整体大小控制，不改变点阵结构。

## 背景与配置

- **静态**：选择一张图片。
- **轮播**：选择多张图片并设置切换间隔。
- **昼夜**：分别设置日间、夜间图片及切换时间，支持跨越午夜。
- **默认背景**：首次进入特殊预设时使用配套背景，之后恢复该预设自己的配置。
- **失效回退**：已选图片被删除或文件缺失时，特殊预设回退到配套默认背景；轮播仍有有效图片时继续播放。经典时钟使用黑底。
- **无遮盖显示**：瑞士极简及其白字版本使用自定义背景时，不叠加颜色层或额外暗化。

图片通过系统文件选择器导入并复制到应用私有目录。删除设备中的外部原图，不会影响已经导入的副本。

## 使用方式

1. 安装并打开 NookClock，设备以横屏显示时钟。
2. 点击时钟区域，显示“调整”“设置”和“退出”。
3. 在“设置 → 样式”中选择预设；背景、显隐和布局会按预设分别保存。
4. 对支持调整的预设，进入“调整”后拖动元素或修改缩放；ASCII 只调整整体大小。
5. 需要还原时，点击“复位”并再次确认。背景和其他预设不受影响。

## 从源码构建

当前构建脚本面向 **Windows + 本机 Android SDK**，不需要执行 Gradle 同步，也不会在构建过程中访问网络。

### 环境要求

- Android SDK Platform 37.0
- Android SDK Build-Tools 36.0.0
- Android SDK Platform-Tools 37.0.3
- Android Studio 自带 JDK 25.0.4.1

请通过 Android Studio、SDK Manager 或对应工具的官方发行渠道准备这些组件，不使用第三方镜像站。

在 `local.properties` 中配置本机路径；该文件已被 Git 忽略：

```properties
sdk.dir=C:\\Users\\你的用户名\\AppData\\Local\\Android\\Sdk
jdk.dir=C:\\Program Files\\Android\\Android Studio\\jbr
```

### 构建命令

```bat
build.cmd debug
build.cmd release
```

输出文件：

```text
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/app-release.apk
app/build/outputs/apk/release/app-release-unsigned.apk
```

Debug 使用本地调试密钥签名。配置正式发布签名时输出 `app-release.apk`；未配置时输出 `app-release-unsigned.apk`。

正式发布签名使用本机 `.tooling/nookclock-release.keystore` 和 `.tooling/nookclock-release-signing.ps1`，两者均被 Git 忽略，不应上传或提交。其他开发者需要使用自己的发布密钥；正式分发前必须完成签名与安装验收。

## 兼容性与验证

| 项目 | 当前状态 |
|---|---|
| 最低系统版本 | Android 5.0 / API 21 |
| 目标 SDK | API 37 |
| 已验证设备 | Sony SO-02J，Android 7.0 / API 24 |
| 横屏分辨率 | 已在 1280×720 真机环境验证 |
| Android 5.0 实机 | 尚未实测 |
| Release 签名 | 尚未配置正式发布密钥 |

详细实现与验证记录见 [PLAN.md](PLAN.md)。最低系统版本是构建配置，不等同于已经完成该版本的全量兼容性验收。

## 隐私与权限

NookClock 不声明网络、定位或存储权限，不请求账号信息，不上传使用数据。背景图片、预设配置和布局均保存在本机；移除应用前，可由系统管理应用数据。

## 项目结构

```text
app/src/main/java/com/nookclock/   原生界面、时钟绘制、配置和背景管理
app/src/main/assets/              内置字体、许可证与预渲染缩略图
app/src/main/AndroidManifest.xml  应用声明
build.cmd / build.ps1             本机 SDK 构建入口
sdk-build.properties              应用及 SDK 版本配置
designs/                          离线 HTML 预设与字体对比稿
docs/assets/                      README 使用的本地视觉资源
```

## 第三方与开源许可

NookClock 自有代码采用 [MIT License](LICENSE)。第三方字体及其许可证保持独立，不随 MIT 重新授权。

APK 当前内置三款字体，均使用 SIL OFL 1.1：

| 字体 | 用途 | 许可文件 |
|---|---|---|
| Oxanium ExtraBold | 宽体堆叠 | `app/src/main/assets/licenses/Oxanium-OFL.txt` |
| Monocraft Black | ASCII 秒矩阵 | `app/src/main/assets/licenses/Monocraft-OFL.txt` |
| Maple Mono Regular | 瑞士极简与白字版 | `app/src/main/assets/licenses/MapleMono-OFL.txt` |

第三方运行时依赖、设计字库、构建工具和许可文件状态见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。`DEPENDENCIES.md` 仅记录旧 AGP 构建方案的历史依赖，不代表当前需要下载这些模块。

## 当前边界

首版专注于数字桌面时钟，不包含模拟表盘、闹钟、秒表、计时器、网络校时、天气或动态视频背景。自定义字体界面和动态背景仅作为后续扩展方向，不属于当前已完成功能。
