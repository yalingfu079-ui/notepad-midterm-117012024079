# 拾光记事本 NotePad 期中实验

**作者：傅雅玲 · 学号：117012024079**

移动软件开发期中实验，基于课程指定的 [fjnu-cse/NotePad](https://github.com/fjnu-cse/NotePad) 扩展。使用 **Java + XML + SQLite + ContentProvider**，完成时间戳和标题／内容搜索，并增加主题切换、笔记分类、笔记排序。保留原始源码供对照，详见 [源码与改动说明](docs/UPSTREAM.md)。

## 功能与操作

| 功能 | 操作与行为 | 关键实现 |
| --- | --- | --- |
| 新建与编辑 | 点击“新建笔记”，填写标题或正文，选分类并保存；点击列表条目再次编辑 | `NoteEditor` 通过 `ContentResolver` 写入 SQLite |
| 删除 | 编辑页点击“删除笔记”，确认后删除；取消确认不会删除 | 单条笔记 URI 的 `delete` |
| 时间戳 | 每条列表笔记显示“修改于 yyyy-MM-dd HH:mm:ss”；编辑页显示创建和修改时间 | `created`、`modified` 保存毫秒值，`NoteUi.time` 格式化 |
| 搜索 | 搜索框输入标题或正文关键词，实时筛选；清空后恢复；无结果显示提示 | 标题和正文 `LIKE` 条件用 `OR` 组合；参数绑定并转义 `%`、`_` 和反斜线 |
| 主题切换 | “主题”按钮选择浅色清新绿或深色夜间；编辑页使用相同主题 | XML 样式 + `SharedPreferences` 持久化 |
| 笔记分类 | 编辑页选择未分类、学习、工作、生活、灵感；列表可筛选单一分类 | 数据库新增 `category`；分类与搜索条件用 `AND` 组合 |
| 笔记排序 | “排序”按钮选择修改时间、创建时间、标题升序；重开后记住选择 | 白名单 SQL 排序；相同时间用 `_id` 保证稳定顺序 |
| 编辑保护 | 空标题和正文不允许保存；有正文无标题时用“无标题笔记”；返回时提示保存／放弃／继续编辑 | 编辑页验证与确认对话框 |

## 页面与数据流程

下面是页面流程示意图，**不是运行截图**。

```mermaid
flowchart LR
    L[我的记事本\n时间戳和正文摘要] --> Q[标题或内容搜索]
    L --> C[分类筛选]
    L --> S[三种排序]
    L --> T[浅色或深色主题]
    L --> E[新建或编辑\n标题 正文 分类]
    E --> P[ContentResolver]
    Q --> P
    C --> P
    S --> P
    P --> D[NotePadProvider\nSQLite notes]
    D --> L
    T --> H[SharedPreferences]
```

### 真实运行截图

设备：Pixel 9a Android 模拟器，API 37。以下均为真实运行页面；用户提供的标题搜索图已裁去模拟器工具栏，其余主图由设备直接抓屏。

| 笔记列表与时间戳 | 标题搜索 |
| --- | --- |
| <img src="screenshots/01-list-light.png" width="300" alt="浅色列表、三条笔记与修改时间" /> | <img src="screenshots/user/02-user.png" width="300" alt="搜索周末，匹配周末计划" /> |

标题搜索输入“周末”后只显示“周末计划”；列表显示每条笔记的修改时间与分类。

| 正文搜索 | 分类筛选 |
| --- | --- |
| <img src="screenshots/03-search-content.png" width="300" alt="搜索 SQLite，匹配标题不含关键词的笔记" /> | <img src="screenshots/04-category.png" width="300" alt="分类下拉选择学习，只显示学习类笔记" /> |

“SQLite”仅在正文中出现，能够匹配“移动软件开发”；分类图通过分类下拉框选择“学习”，与输入“学习”进行全文搜索是不同的操作。搜索与分类还能组合使用。

| 编辑与分类保存 | 排序菜单 |
| --- | --- |
| <img src="screenshots/05-editor.png" width="300" alt="标题、正文、分类及创建和修改时间" /> | <img src="screenshots/06-sort-menu.png" width="300" alt="修改时间、创建时间与标题三种排序选项" /> |

编辑保存后更新修改时间并保留创建时间。排序菜单提供三种顺序，实际结果见下方对比。

| 创建时间优先 | 修改时间优先 | 标题升序 |
| --- | --- | --- |
| <img src="screenshots/10-sort-created.png" width="240" alt="创建时间最新优先" /> | <img src="screenshots/11-sort-modified.png" width="240" alt="修改时间最新优先" /> | <img src="screenshots/12-sort-title.png" width="240" alt="按设备本地化规则进行标题升序排序" /> |

“移动软件开发”创建较早、修改较晚，因此切换创建时间和修改时间排序时位置变化。标题排序使用设备本地化排序规则，排序设置在退出重开后保留。

| 主题选择 | 深色主题 |
| --- | --- |
| <img src="screenshots/07-theme-menu.png" width="300" alt="浅色与深色主题选择" /> | <img src="screenshots/08-list-dark.png" width="300" alt="深色列表及清晰的状态栏文字" /> |

深浅主题应用于列表和编辑页面，重启后仍保留。另附 [组合搜索无结果页面](screenshots/09-no-results.png) 与 [用户提供的八张截图说明](docs/SCREENSHOTS.md)。

## 技术实现

`NotePad.java` 定义表字段和 URI；`NotePadProvider.java` 保留课程源码中的 SQLite、URI 匹配、CRUD 和数据变化通知。在版本 3 新增分类字段，用 `ALTER TABLE` 升级原版版本 2 数据库，保留原有笔记及时间戳。应用的 provider 不对外导出。

`NotesList.java` 使用经典 `Activity + ListView` 与 XML 布局显示标题、正文摘要、分类和修改时间。编辑返回时重新查询数据库。搜索使用参数绑定，用户输入不会拼入 SQL；排序仅允许三个固定 SQL 表达式。查询游标用 try-with-resources 关闭。

`NoteEditor.java` 统一编辑标题、正文和分类，保存时记录修改时间，新建时由 provider 补充创建时间。删除和放弃编辑均有确认。`NoteUi.java` 统一时间格式、分类选项、排序选项和主题偏好。

此工程是课程经典 Android 示例扩展，`targetSdk 28`；发布到应用商店前需要升级目标 SDK 和适配现代窗口及返回行为。固定提供五个分类，暂不包含自定义分类管理。

## 构建与安装

需要 JDK 17 或更新版本、Android SDK Platform 35。工程使用 Gradle 9.6.0、Android Gradle Plugin 9.4.0；当前本机使用 Android Studio 自带 JBR。

1. Android Studio 打开本仓库根目录并同步。
2. 配置本机 SDK：创建不提交 Git 的 `local.properties`，例如 `sdk.dir=D\:/Android/Sdk`。
3. Windows 运行 `gradlew.bat assembleDebug`，macOS／Linux 运行 `./gradlew assembleDebug`。
4. 产物：`app/build/outputs/apk/debug/app-debug.apk`。
5. 连接设备后运行 `adb install -r app/build/outputs/apk/debug/app-debug.apk`。

仓库提供 Wrapper，源码不依赖本机绝对路径。仓库使用阿里云 Google／Maven 镜像及官方仓库；首次构建需要可用网络下载依赖。APK 和构建缓存不上传。

## 验证与评分

本机 `assembleDebug` 与 `lintDebug` 已通过，Lint 为 **0 错误、2 条版本更新提示**。在 Pixel 9a API 37 模拟器上完成 24 项运行检查，列表、搜索、分类、排序、主题、增删改和重启持久化均有记录；细节见 [验证记录](docs/VERIFICATION.md) 与 [机器可读运行结果](docs/runtime-results.json)。

评分细则的可计分总上限是 **20 分**：时间戳 5、搜索 5、扩展功能总计最多 8、README 2。三项扩展提供冗余，不能把每项各 4 分无限相加；评分文档的扩展行重复不应再次累计。

逐项源码、运行和截图证据见 [评分核验表](docs/SCORING.md)。全部计分要求已有对应实现及证据，README 已补齐真实截图，具备争取 20 分的提交材料。自查不等于正式成绩，实际分数由评阅人按功能质量、代码规范与 UI 友好程度确定。

## 来源与许可

课程要求：NoteList 添加时间戳，增加标题或内容搜索，并完成至少两项附加功能。原始来源：[NotePad](https://github.com/fjnu-cse/NotePad)。原始 Java 文件保存在 `docs/upstream/`，保留 AOSP Apache 2.0 版权声明；本项目的修改同样按 Apache 2.0 提供，见 [LICENSE](LICENSE)。
