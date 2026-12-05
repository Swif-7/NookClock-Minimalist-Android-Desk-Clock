# NookClock 构建依赖清点

本文件是 AGP 方案的历史依赖与缓存清点，不代表批准下载。**项目现已改为使用本机 Android SDK Build-Tools 直接构建 APK，本清单中的 111 个依赖模块不再需要下载或审批。**

## 汇总

- 模块总数：112（包含 AGP 主构件）。
- AGP 直接依赖：39。
- 其余间接依赖：72。
- 未解析项：0。
- Gradle 标准缓存已有二进制：0。
- Maven 本地仓库已有二进制（当前工程未配置 mavenLocal，不会自动复用）：0。
- Gradle 仅有元数据、无二进制：0。
- AGP 主 JAR 仅暂存在项目 .tooling：1。
- 两种标准缓存均未找到：111。
- Gradle 已缓存二进制合计：0 MiB。

检查位置：

- Gradle：`C:\Users\32876\.gradle\caches\modules-2\files-2.1`
- Maven：`C:\Users\32876\.m2\repository`

未找到只表示上述本机缓存没有精确版本，不代表官方仓库不存在。仅有 POM/Module 元数据不等于 JAR/AAR 已下载；元数据型平台模块也可能本身不需要二进制。Android Studio 安装目录里的同名库没有计入，因为标准 Gradle 构建不会自动把它们当作项目依赖缓存。

## 按 Group 汇总

| Group | 模块数 |
|---|---:|
| androidx.databinding | 2 |
| com.android | 2 |
| com.android.databinding | 1 |
| com.android.tools | 6 |
| com.android.tools.analytics-library | 4 |
| com.android.tools.build | 13 |
| com.android.tools.build.jetifier | 2 |
| com.android.tools.ddms | 1 |
| com.android.tools.layoutlib | 1 |
| com.android.tools.lint | 2 |
| com.android.tools.utp | 1 |
| com.google.auto.value | 1 |
| com.google.code.findbugs | 1 |
| com.google.code.gson | 1 |
| com.google.crypto.tink | 1 |
| com.google.dagger | 1 |
| com.google.errorprone | 1 |
| com.google.flatbuffers | 1 |
| com.google.guava | 3 |
| com.google.j2objc | 1 |
| com.google.jimfs | 1 |
| com.google.protobuf | 2 |
| com.googlecode.juniversalchardet | 1 |
| com.squareup | 2 |
| com.sun.istack | 1 |
| com.sun.xml.fastinfoset | 1 |
| commons-codec | 1 |
| commons-io | 1 |
| commons-logging | 1 |
| jakarta.activation | 1 |
| jakarta.xml.bind | 1 |
| javax.inject | 1 |
| net.java.dev.jna | 2 |
| net.sf.jopt-simple | 1 |
| net.sf.kxml | 1 |
| org.apache.commons | 2 |
| org.apache.httpcomponents | 3 |
| org.bitbucket.b_c | 1 |
| org.bouncycastle | 3 |
| org.checkerframework | 1 |
| org.glassfish.jaxb | 2 |
| org.jdom | 1 |
| org.jetbrains | 1 |
| org.jetbrains.kotlin | 23 |
| org.jetbrains.kotlinx | 3 |
| org.jvnet.staxex | 1 |
| org.ow2.asm | 5 |
| org.slf4j | 1 |
| org.tensorflow | 1 |

## 完整模块与缓存状态

| 类型 | Group | Artifact | Version | 本机状态 |
|---|---|---|---|---|
| 直接 | androidx.databinding | databinding-common | 9.5.3 | 未找到 |
| 直接 | androidx.databinding | databinding-compiler-common | 9.5.3 | 未找到 |
| 间接 | com.android | signflinger | 9.5.3 | 未找到 |
| 间接 | com.android | zipflinger | 9.5.3 | 未找到 |
| 直接 | com.android.databinding | baseLibrary | 9.5.3 | 未找到 |
| 间接 | com.android.tools | annotations | 32.5.3 | 未找到 |
| 间接 | com.android.tools | common | 32.5.3 | 未找到 |
| 间接 | com.android.tools | dvlib | 32.5.3 | 未找到 |
| 直接 | com.android.tools | repository | 32.5.3 | 未找到 |
| 直接 | com.android.tools | sdk-common | 32.5.3 | 未找到 |
| 直接 | com.android.tools | sdklib | 32.5.3 | 未找到 |
| 直接 | com.android.tools.analytics-library | crash | 32.5.3 | 未找到 |
| 间接 | com.android.tools.analytics-library | protos | 32.5.3 | 未找到 |
| 直接 | com.android.tools.analytics-library | shared | 32.5.3 | 未找到 |
| 间接 | com.android.tools.analytics-library | tracker | 32.5.3 | 未找到 |
| 直接 | com.android.tools.build | aapt2-proto | 9.5.3-16666295 | 未找到 |
| 直接 | com.android.tools.build | aaptcompiler | 9.5.3 | 未找到 |
| 间接 | com.android.tools.build | apksig | 9.5.3 | 未找到 |
| 间接 | com.android.tools.build | apkzlib | 9.5.3 | 未找到 |
| 直接 | com.android.tools.build | builder | 9.5.3 | 未找到 |
| 直接 | com.android.tools.build | builder-model | 9.5.3 | 未找到 |
| 直接 | com.android.tools.build | builder-test-api | 9.5.3 | 未找到 |
| 直接 | com.android.tools.build | bundletool | 1.18.3 | 未找到 |
| AGP 主构件 | com.android.tools.build | gradle | 9.5.3 | 主 JAR 已暂存（非标准缓存） |
| 直接 | com.android.tools.build | gradle-api | 9.5.3 | 未找到 |
| 间接 | com.android.tools.build | gradle-common-api | 9.5.3 | 未找到 |
| 直接 | com.android.tools.build | gradle-settings-api | 9.5.3 | 未找到 |
| 间接 | com.android.tools.build | manifest-merger | 32.5.3 | 未找到 |
| 直接 | com.android.tools.build.jetifier | jetifier-core | 1.0.0-beta10 | 未找到 |
| 直接 | com.android.tools.build.jetifier | jetifier-processor | 1.0.0-beta10 | 未找到 |
| 直接 | com.android.tools.ddms | ddmlib | 32.5.3 | 未找到 |
| 直接 | com.android.tools.layoutlib | layoutlib-api | 32.5.3 | 未找到 |
| 直接 | com.android.tools.lint | lint-model | 32.5.3 | 未找到 |
| 直接 | com.android.tools.lint | lint-typedef-remover | 32.5.3 | 未找到 |
| 直接 | com.android.tools.utp | gradle-work-action-api | 32.5.3 | 未找到 |
| 间接 | com.google.auto.value | auto-value-annotations | 1.6.2 | 未找到 |
| 间接 | com.google.code.findbugs | jsr305 | 3.0.2 | 未找到 |
| 直接 | com.google.code.gson | gson | 2.11.0 | 未找到 |
| 直接 | com.google.crypto.tink | tink | 1.7.0 | 未找到 |
| 间接 | com.google.dagger | dagger | 2.28.3 | 未找到 |
| 间接 | com.google.errorprone | error_prone_annotations | 2.36.0 | 未找到 |
| 间接 | com.google.flatbuffers | flatbuffers-java | 1.12.0 | 未找到 |
| 间接 | com.google.guava | failureaccess | 1.0.2 | 未找到 |
| 间接 | com.google.guava | guava | 33.4.0-jre | 未找到 |
| 间接 | com.google.guava | listenablefuture | 9999.0-empty-to-avoid-conflict-with-guava | 未找到 |
| 间接 | com.google.j2objc | j2objc-annotations | 3.0.0 | 未找到 |
| 间接 | com.google.jimfs | jimfs | 1.1 | 未找到 |
| 直接 | com.google.protobuf | protobuf-java | 3.25.5 | 未找到 |
| 直接 | com.google.protobuf | protobuf-java-util | 3.25.5 | 未找到 |
| 间接 | com.googlecode.juniversalchardet | juniversalchardet | 1.0.3 | 未找到 |
| 直接 | com.squareup | javapoet | 1.13.0 | 未找到 |
| 间接 | com.squareup | javawriter | 2.5.0 | 未找到 |
| 间接 | com.sun.istack | istack-commons-runtime | 3.0.8 | 未找到 |
| 间接 | com.sun.xml.fastinfoset | FastInfoset | 1.2.16 | 未找到 |
| 间接 | commons-codec | commons-codec | 1.17.1 | 未找到 |
| 直接 | commons-io | commons-io | 2.16.1 | 未找到 |
| 间接 | commons-logging | commons-logging | 1.2 | 未找到 |
| 间接 | jakarta.activation | jakarta.activation-api | 1.2.1 | 未找到 |
| 间接 | jakarta.xml.bind | jakarta.xml.bind-api | 2.3.2 | 未找到 |
| 间接 | javax.inject | javax.inject | 1 | 未找到 |
| 间接 | net.java.dev.jna | jna | 5.6.0 | 未找到 |
| 间接 | net.java.dev.jna | jna-platform | 5.6.0 | 未找到 |
| 直接 | net.sf.jopt-simple | jopt-simple | 4.9 | 未找到 |
| 间接 | net.sf.kxml | kxml2 | 2.3.0 | 未找到 |
| 间接 | org.apache.commons | commons-compress | 1.27.1 | 未找到 |
| 间接 | org.apache.commons | commons-lang3 | 3.16.0 | 未找到 |
| 间接 | org.apache.httpcomponents | httpclient | 4.5.14 | 未找到 |
| 间接 | org.apache.httpcomponents | httpcore | 4.4.16 | 未找到 |
| 直接 | org.apache.httpcomponents | httpmime | 4.5.6 | 未找到 |
| 间接 | org.bitbucket.b_c | jose4j | 0.9.5 | 未找到 |
| 间接 | org.bouncycastle | bcpkix-jdk18on | 1.80.2 | 未找到 |
| 间接 | org.bouncycastle | bcprov-jdk18on | 1.80.2 | 未找到 |
| 间接 | org.bouncycastle | bcutil-jdk18on | 1.80.2 | 未找到 |
| 间接 | org.checkerframework | checker-qual | 3.43.0 | 未找到 |
| 直接 | org.glassfish.jaxb | jaxb-runtime | 2.3.2 | 未找到 |
| 间接 | org.glassfish.jaxb | txw2 | 2.3.2 | 未找到 |
| 间接 | org.jdom | jdom2 | 2.0.6 | 未找到 |
| 间接 | org.jetbrains | annotations | 23.0.0 | 未找到 |
| 间接 | org.jetbrains.kotlin | abi-tools-api | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | fus-statistics-gradle-plugin | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-build-statistics | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-build-tools-api | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-compiler-runner | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-daemon-client | 2.2.10 | 未找到 |
| 直接 | org.jetbrains.kotlin | kotlin-gradle-plugin | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-gradle-plugin-annotations | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-gradle-plugin-api | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-gradle-plugin-idea | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-gradle-plugin-idea-proto | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-gradle-plugin-model | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-gradle-plugins-bom | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-klib-commonizer-api | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-native-utils | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-reflect | 2.2.10 | 未找到 |
| 直接 | org.jetbrains.kotlin | kotlin-stdlib | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-stdlib-jdk7 | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-stdlib-jdk8 | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-tooling-core | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-util-io | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-util-klib | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlin | kotlin-util-klib-metadata | 2.2.10 | 未找到 |
| 间接 | org.jetbrains.kotlinx | kotlinx-coroutines-bom | 1.9.0 | 未找到 |
| 间接 | org.jetbrains.kotlinx | kotlinx-coroutines-core | 1.9.0 | 未找到 |
| 间接 | org.jetbrains.kotlinx | kotlinx-coroutines-core-jvm | 1.9.0 | 未找到 |
| 间接 | org.jvnet.staxex | stax-ex | 1.8.1 | 未找到 |
| 直接 | org.ow2.asm | asm | 9.9 | 未找到 |
| 直接 | org.ow2.asm | asm-analysis | 9.9 | 未找到 |
| 直接 | org.ow2.asm | asm-commons | 9.9 | 未找到 |
| 间接 | org.ow2.asm | asm-tree | 9.9 | 未找到 |
| 直接 | org.ow2.asm | asm-util | 9.9 | 未找到 |
| 间接 | org.slf4j | slf4j-api | 1.7.30 | 未找到 |
| 直接 | org.tensorflow | tensorflow-lite-metadata | 0.2.0 | 未找到 |

## 安装目录中的同版本文件

共发现 14 个模块在 Android Studio、Gradle 或 Build-Tools 安装目录中存在同版本文件名。它们不计入标准 Gradle 缓存，不会自动减少同步下载，也没有被复制到项目或缓存中。若要利用这些文件，必须后续单独设计可审计的官方本地仓库方案并再次审批。

| 模块 | 文件路径 |
|---|---|
| com.android.tools.build.jetifier:jetifier-core:1.0.0-beta10 | `C:\Program Files\Android\Android Studio\plugins\android\lib\jetifier-core-1.0.0-beta10.jar` |
| com.google.code.findbugs:jsr305:3.0.2 | `E:\CODE\NookClock\.tooling\gradle-9.6.0\lib\jsr305-3.0.2.jar` |
| com.google.flatbuffers:flatbuffers-java:1.12.0 | `C:\Program Files\Android\Android Studio\plugins\android\lib\flatbuffers-java-1.12.0.jar` |
| com.google.protobuf:protobuf-java-util:3.25.5 | `C:\Program Files\Android\Android Studio\plugins\android\lib\protobuf-java-util-3.25.5.jar` |
| com.google.protobuf:protobuf-java-util:3.25.5 | `C:\Program Files\Android\Android Studio\plugins\firebase\lib\protobuf-java-util-3.25.5.jar` |
| com.googlecode.juniversalchardet:juniversalchardet:1.0.3 | `C:\Program Files\Android\Android Studio\plugins\android\lib\juniversalchardet-1.0.3.jar` |
| com.squareup:javapoet:1.13.0 | `C:\Program Files\Android\Android Studio\plugins\android\lib\javapoet-1.13.0.jar` |
| javax.inject:javax.inject:1 | `C:\Program Files\Android\Android Studio\plugins\android\lib\javax.inject-1.jar` |
| javax.inject:javax.inject:1 | `E:\CODE\NookClock\.tooling\gradle-9.6.0\lib\javax.inject-1.jar` |
| net.sf.kxml:kxml2:2.3.0 | `C:\Program Files\Android\Android Studio\plugins\android\lib\kxml2-2.3.0.jar` |
| org.apache.httpcomponents:httpclient:4.5.14 | `E:\CODE\NookClock\.tooling\gradle-9.6.0\lib\httpclient-4.5.14.jar` |
| org.ow2.asm:asm-analysis:9.9 | `C:\Program Files\Android\Android Studio\plugins\android\lib\asm-analysis-9.9.jar` |
| org.ow2.asm:asm-commons:9.9 | `C:\Program Files\Android\Android Studio\plugins\android\lib\asm-commons-9.9.jar` |
| org.ow2.asm:asm-commons:9.9 | `E:\CODE\NookClock\.tooling\gradle-9.6.0\lib\asm-commons-9.9.jar` |
| org.ow2.asm:asm-tree:9.9 | `C:\Program Files\Android\Android Studio\plugins\android\lib\asm-tree-9.9.jar` |
| org.ow2.asm:asm-tree:9.9 | `E:\CODE\NookClock\.tooling\gradle-9.6.0\lib\asm-tree-9.9.jar` |
| org.ow2.asm:asm-util:9.9 | `C:\Program Files\Android\Android Studio\plugins\android\lib\asm-util-9.9.jar` |
| org.ow2.asm:asm:9.9 | `C:\Program Files\Android\Android Studio\plugins\android\lib\asm-9.9.jar` |
| org.ow2.asm:asm:9.9 | `E:\CODE\NookClock\.tooling\gradle-9.6.0\lib\asm-9.9.jar` |

## 后续审批边界

这份清单尚未逐项补充用途、知名度和稳定性，因此不是下载审批单。正式同步前需要按全局 AGENTS.md 的格式补齐这些信息；用户明确批准后才可以下载缺失构件。版本冲突以 Gradle 最终选择的版本为准，选择原因保存在 .tooling/dependency-inventory/dependencies.json。
