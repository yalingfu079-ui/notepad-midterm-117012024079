# 构建与验证记录

验证日期：2026-11-27（Asia/Shanghai）。

## 已通过

使用 Android Studio JBR、Gradle 9.6.0、AGP 9.4.0 和 Android SDK Platform 35 编译。Java 和 XML 编译成功，`assembleDebug` 返回 `BUILD SUCCESSFUL`，生成 `app/build/outputs/apk/debug/app-debug.apk`。

网络获取依赖不稳定，本机把缺失 Maven 依赖下载到临时本地仓库，并使用以下参数调用本机 SDK 自带 AAPT2：

```powershell
gradlew.bat assembleDebug --offline -Pandroid.aapt2FromMavenOverride=D:/Android/Sdk/build-tools/35.0.0/aapt2.exe
```

本机临时 Maven 仓库通过不提交的 Gradle init script 注入；正式源码不包含本机仓库路径，普通联网环境使用仓库中的远程 Maven 配置构建。`local.properties`、APK、`.gradle` 和 `build` 目录都被 Git 排除。

## 尚未通过或执行

Android Lint 因缺少 `com.android.tools.lint:lint-gradle:32.4.0` 离线依赖未完成。没有把依赖失败当作代码检查通过。

当前 `adb devices` 没有可用设备，未执行安装、运行、UI 交互或升级夹具验证。此前约定暂缓模拟器截图，所以未补运行截图。按 `ACCEPTANCE.md` 完成设备验收后，才可确认各交互功能的运行结果。

## 已做的源码核验

核对了数据库建表、版本升级、字段投影、搜索参数绑定与 LIKE 字面转义、时间字段保存与格式化、分类和搜索组合、固定排序白名单、主题及排序偏好持久化、删除确认、未保存编辑确认。确认原始 AOSP 版权声明保留，provider 不对外导出，工程没有 Kotlin 或 Compose 源码。
