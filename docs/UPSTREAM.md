# 原始源码与改动说明

基于课程指定的 https://github.com/fjnu-cse/NotePad （main）。原始 Java 源码保存在 upstream/，保留 AOSP 的 Apache 2.0 版权声明。

保留 NotePad.Notes 数据契约与 NotePadProvider 的 SQLite、URI 匹配、增删改查和通知机制。在数据契约和投影中增加 category，数据库由版本 2 升级至 3，使用 ALTER TABLE 保留旧数据。

NotesList 和 NoteEditor 基于原有列表与编辑职责改写，使用 Java、XML、ListView 和 ContentResolver。移除过时的 LiveFolder 与单独标题编辑入口；标题和内容在统一编辑页维护。构建升级为 Gradle 9.6.0 和 Android Gradle Plugin 9.4.0。

应用 provider 不对外导出，authority 改为应用专属值，避免与其他 NotePad 示例冲突。targetSdk 28 用于课程经典 Activity 行为；正式上架需要升级目标版本并适配边到边布局及返回导航。
