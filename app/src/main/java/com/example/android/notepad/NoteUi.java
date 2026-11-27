package com.example.android.notepad;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class NoteUi {
    static final String[] CATEGORIES = {"未分类", "学习", "工作", "生活", "灵感"};
    static final String[] SORT_LABELS = {"修改时间：最新优先", "创建时间：最新优先", "标题：升序"};
    static final String[] SORT_SQL = {"modified DESC, _id DESC", "created DESC, _id DESC", "title COLLATE LOCALIZED ASC, _id DESC"};
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("notepad_preferences", Context.MODE_PRIVATE); }
    static void applyTheme(Activity a) { a.setTheme(prefs(a).getBoolean("dark", false) ? R.style.DarkTheme : R.style.AppTheme); }
    static String time(long value) { return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date(value)); }
    private NoteUi() {}
}
