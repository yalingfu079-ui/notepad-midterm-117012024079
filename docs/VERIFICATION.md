# 测试记录

## 测试环境

- 模拟器：Pixel 9a，API 37
- 编译 SDK：35
- Gradle：9.6.0
- Android Gradle Plugin：9.4.0
- Java 环境：Android Studio 自带 JBR

`assembleDebug`、`lintDebug` 均运行成功。Lint 结果为 0 个错误、2 条版本更新提示，报告见 [lint-results-debug.txt](lint-results-debug.txt)。

## 功能测试

| 测试内容 | 操作与结果 |
| --- | --- |
| 数据保存 | 新建后退出重开，笔记仍存在；覆盖安装后数据保留 |
| 时间戳 | 修改保存后修改时间增加，创建时间不变 |
| 标题搜索 | 输入“周末”，显示“周末计划” |
| 正文搜索 | 输入“SQLite”或“GitHub”，显示正文匹配的笔记 |
| 特殊字符 | 搜索百分号、下划线和单引号，匹配正确，无查询错误 |
| 分类筛选 | 选择学习分类，只显示学习类笔记；编辑分类后保存生效 |
| 搜索与分类 | 两个条件同时生效；没有匹配项时显示提示 |
| 时间排序 | 创建时间和修改时间排序与数据库记录一致 |
| 标题排序 | 切换后按设备本地化规则排列，笔记数量不变 |
| 排序保存 | 重新打开应用，仍使用上次选择的排序 |
| 主题保存 | 切换深浅主题，重新打开应用后设置保留 |
| 横屏布局 | 列表仍有可见区域，搜索和分类状态保持 |
| 编辑状态 | 旋转后草稿保持，继续编辑及放弃操作正常 |
| 空笔记 | 标题和正文均为空时拦截保存 |
| 编辑笔记 | 标题、正文、分类可保存并在列表中显示 |
| 删除笔记 | 取消确认后笔记保留；确认删除后笔记移除 |

测试时使用单独的测试笔记验证新增、修改和删除，完成后清理。原有三条示例笔记保持不变。25 项检查的原始结果保存在 [runtime-results.json](runtime-results.json)，其中包括覆盖安装后的复查。

## 构建说明

本机使用临时 Maven 缓存和 SDK 自带 AAPT2 完成构建：

```powershell
gradlew.bat assembleDebug lintDebug --offline -I D:/Android/Gradle/midterm-local.init.gradle -Pandroid.aapt2FromMavenOverride=D:/Android/Sdk/build-tools/35.0.0/aapt2.exe
```

其他电脑联网后可按 README 使用 Gradle Wrapper 构建，无需上述本机缓存配置。`local.properties`、APK 和构建目录不提交到仓库。

## 测试范围

以上记录针对 API 37 模拟器。本次补测了列表横竖屏切换、搜索与分类状态恢复，以及未保存编辑的继续编辑和放弃分支。尚未单独测试其他屏幕尺寸、版本 2 数据库安装升级及数据库故障注入。数据库升级代码使用 `ALTER TABLE`，未删除旧表。
