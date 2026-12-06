# 第三方声明

本文区分 NookClock 的运行时依赖、随 APK 分发的字体、设计用字库和构建工具。项目自有代码采用 MIT License；第三方字体继续遵循各自的 SIL OFL 1.1，不被项目许可证覆盖。

## 当前运行时依赖

当前 APK 没有第三方 Java 或 Android 运行时库，不使用 AndroidX、Compose、Material、广告、统计或网络 SDK。界面、图片解码、配置和绘制能力来自 Android SDK 与 JDK 自带能力。

## 随 APK 分发的字体

以下字体均保持原文件，未修改字体内容；对应 OFL 文本已随 APK 打包。

| 字体 | 用途 | 项目来源 | 许可文件 |
|---|---|---|---|
| Oxanium ExtraBold | 01 宽体堆叠 | [sevmeyer/oxanium](https://github.com/sevmeyer/oxanium) | `app/src/main/assets/licenses/Oxanium-OFL.txt` |
| Monocraft Black | 02 ASCII 秒矩阵 | [IdreesInc/Monocraft](https://github.com/IdreesInc/Monocraft) | `app/src/main/assets/licenses/Monocraft-OFL.txt` |
| Maple Mono Regular v7.9 | 03、04 瑞士极简 | [subframe7536/maple-font](https://github.com/subframe7536/maple-font) | `app/src/main/assets/licenses/MapleMono-OFL.txt` |

## 设计用完整字库

`third party-font/` 中的字体主要用于 HTML 预设与字体对比。即使不进入 APK，这些文件也会随公开源码仓库分发，因此同样需要保留版权和许可文本。

| 字体 | 许可证 | 当前许可文件状态 |
|---|---|---|
| Source Han Sans HW SC | SIL OFL 1.1 | `third party-font/14_SourceHanSansHWSC/LICENSE.txt` 已附 |
| Fira Code v6.2 | SIL OFL 1.1 | `third party-font/Fira_Code_v6.2/LICENSE` 已附 |
| Maple Mono v7.9 | SIL OFL 1.1 | `third party-font/MapleMono-TTF/LICENSE.txt` 已附 |
| Monocraft | SIL OFL 1.1 | `third party-font/Monocraft-ttf/Monocraft-ttf/LICENSE` 已附 |
| Orbitron | SIL OFL 1.1 | `third party-font/Orbitron/OFL.txt` 已附；不再打入 APK |
| Oxanium | SIL OFL 1.1 | `third party-font/Oxanium/OFL.txt` 已附 |
| Smiley Sans 得意黑 v2.0.1 | SIL OFL 1.1 | `third party-font/smiley-sans-v2.0.1/LICENSE` 已附 |

上述许可文件均随对应字体目录保留；公开分发时应继续保留版权与许可文本。

## 构建期组件

以下组件仅参与本机构建，不作为 NookClock 的运行时依赖或 APK 内的第三方库：

| 组件 | 当前版本 | 用途 |
|---|---|---|
| Android SDK Platform | 37.0 | 提供编译用 `android.jar` |
| Android SDK Build-Tools | 36.0.0 | 提供 AAPT2、D8、zipalign 和 apksigner |
| Android SDK Platform-Tools | 37.0.3 | 提供真机安装与验证所用的 adb |
| Android Studio JDK | 25.0.4.1 | 提供 javac、jar、keytool 等构建工具 |

这些工具应通过 Android Studio、SDK Manager 或对应官方发行渠道获取。

## 历史构建方案

`build.gradle`、`settings.gradle`、`app/build.gradle` 和 Gradle Wrapper 属于保留的历史构建配置，当前入口是 `build.cmd` / `build.ps1`，不会执行 Gradle 同步。

- Gradle Wrapper 指向 Gradle 9.6.0，当前构建不调用；Gradle 项目与许可证见其[官方站点](https://gradle.org)。
- AGP 9.5.3 配置不属于当前构建路径。
- `DEPENDENCIES.md` 是旧 AGP 方案的历史依赖与缓存清点，不需要下载其中的模块来构建当前项目。
- 调试密钥、机器相关路径、构建输出和字体 ZIP 均由 `.gitignore` 排除。
