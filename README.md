# NotePad 记事本期中实验

姓名：傅雅玲

学号：117012024079

课程：移动软件开发

本实验在 [NotePad](https://github.com/fjnu-cse/NotePad) 的基础上增加笔记时间戳和搜索功能，并完成主题切换、笔记分类和排序。项目采用 Java、XML 布局、SQLite 和 ContentProvider。

## 一、基本功能

### 1. 笔记时间戳

列表中显示每条笔记的修改时间，格式为 `yyyy-MM-dd HH:mm:ss`。编辑页面同时显示创建时间和修改时间。新建笔记时记录两个时间，修改保存时只更新修改时间。

<img src="screenshots/01-list-light.png" width="300" alt="笔记列表与时间戳" />

### 2. 笔记搜索

搜索框支持标题和正文关键词查询，输入后即时更新列表。清空关键词后恢复列表，没有匹配结果时显示提示。

| 标题搜索 | 正文搜索 |
| --- | --- |
| <img src="screenshots/user/02-user.png" width="300" alt="标题搜索周末" /> | <img src="screenshots/03-search-content.png" width="300" alt="正文搜索 SQLite" /> |

输入“周末”可以找到“周末计划”；输入只出现在正文中的“SQLite”，可以找到“移动软件开发”。

## 二、扩展功能

### 1. 主题切换

提供浅色和深色两种主题，列表与编辑页使用统一样式。采用统一的绿色配色、圆角列表和高对比度文字。主题设置保存在 SharedPreferences 中，重新打开应用后仍然生效。

| 主题设置 | 深色界面 |
| --- | --- |
| <img src="screenshots/07-theme-menu.png" width="300" alt="主题设置" /> | <img src="screenshots/08-list-dark.png" width="300" alt="深色界面" /> |

### 2. 笔记分类

编辑时可以选择未分类、学习、工作、生活、灵感。列表中的分类下拉框用于筛选笔记，也可以与关键词搜索一起使用。

| 学习分类 | 笔记编辑 |
| --- | --- |
| <img src="screenshots/04-category.png" width="300" alt="学习分类筛选" /> | <img src="screenshots/05-editor.png" width="300" alt="编辑标题、正文与分类" /> |

### 3. 笔记排序

支持按修改时间、创建时间和标题排序。时间排序为最新优先；标题按设备的本地化规则升序排列。排序选项在重新打开应用后保留。

<img src="screenshots/06-sort-menu.png" width="300" alt="笔记排序菜单" />

| 创建时间排序 | 修改时间排序 | 标题排序 |
| --- | --- | --- |
| <img src="screenshots/10-sort-created.png" width="240" alt="创建时间排序" /> | <img src="screenshots/11-sort-modified.png" width="240" alt="修改时间排序" /> | <img src="screenshots/12-sort-title.png" width="240" alt="标题排序" /> |

“移动软件开发”创建较早、修改较晚，所以在前两种排序中的位置不同。

## 三、主要实现

| 文件 | 作用 |
| --- | --- |
| `NotePad.java` | 定义数据库字段和内容 URI |
| `NotePadProvider.java` | 创建 SQLite 数据库，提供笔记增删改查 |
| `NotesList.java` | 显示列表，处理搜索、分类筛选和排序 |
| `NoteEditor.java` | 编辑标题、正文和分类，保存或删除笔记 |
| `NoteUi.java` | 统一时间格式、分类选项和主题设置 |

时间字段 `created`、`modified` 存储毫秒时间。列表查询 `modified` 后格式化显示。搜索使用 `title LIKE ? OR note LIKE ?`，通过参数绑定传入关键词，并转义 `%`、`_` 和反斜线。分类筛选追加 `category = ?` 条件。

分类字段 `category` 添加在数据库版本 3 中。版本升级使用 `ALTER TABLE` 增加字段，不删除原有笔记。界面通过 ContentResolver 访问数据库，查询结束后关闭 Cursor。

笔记支持新建、编辑和删除。保存时检查数据库返回结果，失败时保留当前编辑内容。标题与正文均为空时不保存；只有正文时使用“无标题笔记”。删除前进行确认，返回未保存的编辑页面时可以选择保存、放弃或继续编辑。

原始源码与改动说明见 [UPSTREAM.md](docs/UPSTREAM.md)。

## 四、运行方法

环境：Android Studio、JDK 17 或以上、Android SDK Platform 35。Gradle 版本为 9.6.0，Android Gradle Plugin 版本为 9.4.0。

1. 在 Android Studio 中打开仓库根目录，等待 Gradle 同步完成。
2. 根据本机 SDK 路径配置 `local.properties`，例如 `sdk.dir=D\:/Android/Sdk`。
3. 选择模拟器或连接手机，运行 `app`。

命令行构建：

```powershell
./gradlew.bat assembleDebug
```

安装包位于 `app/build/outputs/apk/debug/app-debug.apk`。macOS 或 Linux 使用 `./gradlew assembleDebug`。首次同步需要下载依赖，仓库配置了阿里云镜像和官方 Maven 仓库。

## 五、测试情况

在 Pixel 9a API 37 模拟器上测试了笔记增删改、时间戳、搜索、分类、排序、主题及重启后的数据保存。构建成功，Android Lint 检查结果为 0 个错误、2 条版本更新提示。

详细记录见 [测试记录](docs/VERIFICATION.md)，实验要求对应情况见 [完成情况](docs/SCORING.md)。截图均来自模拟器，拍摄记录见 [截图说明](docs/SCREENSHOTS.md)。

横屏使用紧凑布局，减少页头占用的高度，保留搜索、筛选、排序和新建入口。

<img src="screenshots/13-landscape.png" width="600" alt="横屏列表布局" />

## 六、参考资料

- [课程 NotePad 源码](https://github.com/fjnu-cse/NotePad)
- [SQLite 数据存储](https://developer.android.com/training/data-storage/sqlite)
- [ContentProvider](https://developer.android.com/guide/topics/providers/content-providers)

原始 Java 源码保存在 `docs/upstream/`，保留 AOSP 版权声明。本项目使用 [Apache 2.0 许可证](LICENSE)。

