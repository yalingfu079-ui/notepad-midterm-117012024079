# 最终构建与运行验收记录

本次验收使用 Pixel 9a Android 模拟器（API 37），用户提供截图拍摄于 2026-11-28。最终版 APK 已在同一模拟器覆盖安装并复查页面，保留原有笔记。

## 构建与静态检查

Android Studio JBR、Gradle 9.6.0、AGP 9.4.0、compileSdk 35。`assembleDebug` 和 `lintDebug` 均成功。Lint 最终为 **0 errors, 2 warnings**，两条均为 Gradle／compileSdk 有更新版本可用的提示，保持课程构建版本，不将其当作功能错误。

修复了 local.properties 的 Windows 冒号转义、界面硬编码文字、setText 拼接、缺少应用图标、笔记编辑框 autofill 提示、深色状态栏文字颜色和菜单键盘遮挡。保留经典 NotePad targetSdk 28；当前阶段不用于应用商店上架。

本机网络与缓存环境下的构建命令：

```powershell
gradlew.bat assembleDebug lintDebug --offline -I D:/Android/Gradle/midterm-local.init.gradle -Pandroid.aapt2FromMavenOverride=D:/Android/Sdk/build-tools/35.0.0/aapt2.exe
```

本机 init script 只注入临时 Maven 缓存，不在提交源码中。普通联网环境按 README 使用 Wrapper 构建。最终 Lint 文本报告保存为 `docs/lint-results-debug.txt`。

## 模拟器运行检查

以下为真实 UI 操作以及只读 SQLite 核对的结果，不是仅查看源码后推断。使用独立 QA 笔记验证增删改，测试后删除该 QA 笔记；用户原有三条笔记的全部字段保持不变。

| 编号 | 检查 | 结果 |
| --- | --- | --- |
| 1 | User-created notes persisted in SQLite | PASS |
| 2 | Notes survive process restart | PASS |
| 3 | Body-only search | PASS |
| 4 | Category filter | PASS |
| 5 | Search AND category | PASS |
| 6 | Body search in other category | PASS |
| 7 | Creation time ordering | PASS |
| 8 | Modification time ordering | PASS |
| 9 | Title sort contains all notes | PASS |
| 10 | Sort persists after restart | PASS |
| 11 | Empty note rejected | PASS |
| 12 | New note saved | PASS |
| 13 | Literal percent and underscore search | PASS |
| 14 | Quote search is safe | PASS |
| 15 | Edit preserves created and updates modified | PASS |
| 16 | Edited category persisted | PASS |
| 17 | Delete cancellation | PASS |
| 18 | Confirmed deletion | PASS |
| 19 | Theme persists after restart | PASS |
| 20 | Original user notes unchanged | PASS |
| 21 | Final APK retains original notes | PASS |
| 22 | Final APK body search | PASS |
| 23 | Final APK category filter | PASS |
| 24 | Final APK theme retained | PASS |

机器可读记录：`runtime-results.json`。标题排序使用设备本地化排序规则；已展示三种排序页面，并比对创建／修改时间排序与原始数据库记录。

## 验收范围

用户标题搜索截图展示“周末”匹配“周末计划”。补充截图展示正文 SQLite 搜索、真正的学习分类筛选、分类与关键词组合无结果、编辑页、排序及主题切换。

尚未专门执行的兼容性检查包括不同屏幕尺寸、旋转、原版本 2 安装升级夹具和未保存编辑对话框的所有分支；这些不作为已通过结果虚报。核心计分功能均有实现、运行或截图证据。

APK SHA-256：`f69e338b9518e5ea9bfc5a0d9e73511d34ce036c01917ea9e2fad07720c53ec3`。APK 保留在本机，源码仓库排除 APK、local.properties、构建缓存与 Android Studio 自动生成的本机 JVM 设置。
