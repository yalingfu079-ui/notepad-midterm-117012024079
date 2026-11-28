/* Derived from the AOSP NotePad sample, Apache-2.0. See docs/upstream. */
package com.example.android.notepad;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentUris;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.util.ArrayList;

public class NotesList extends Activity {
    private SearchView search;
    private Spinner category;
    private ListView list;
    private TextView empty, count;
    private int sort;
    private final ArrayList<NoteRow> rows = new ArrayList<>();
    private BaseAdapter adapter;
    @Override public void onCreate(Bundle state) {
        NoteUi.applyTheme(this);
        super.onCreate(state);
        setContentView(R.layout.notes_list);
        search = findViewById(R.id.search);
        category = findViewById(R.id.category_filter);
        list = findViewById(R.id.list);
        empty = findViewById(R.id.empty);
        count = findViewById(R.id.count);
        sort = NoteUi.prefs(this).getInt("sort", 0);
        String[] filters = {"全部分类", "未分类", "学习", "工作", "生活", "灵感"};
        category.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filters));
        adapter = new BaseAdapter() {
            public int getCount() { return rows.size(); }
            public Object getItem(int i) { return rows.get(i); }
            public long getItemId(int i) { return rows.get(i).id; }
            public View getView(int i, View view, ViewGroup parent) {
                if (view == null) view = getLayoutInflater().inflate(R.layout.noteslist_item, parent, false);
                NoteRow row = rows.get(i);
                ((TextView)view.findViewById(R.id.row_title)).setText(row.title);
                ((TextView)view.findViewById(R.id.row_preview)).setText(row.content);
                ((TextView)view.findViewById(R.id.row_meta)).setText(getString(R.string.note_meta, row.category, NoteUi.time(row.modified)));
                return view;
            }
        };
        list.setAdapter(adapter);
        list.setEmptyView(empty);
        list.setOnItemClickListener((p, v, position, id) -> startActivity(new Intent(this, NoteEditor.class).setData(ContentUris.withAppendedId(NotePad.Notes.CONTENT_URI, id))));
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            public boolean onQueryTextChange(String text) { refresh(); return true; }
            public boolean onQueryTextSubmit(String text) { refresh(); search.clearFocus(); return true; }
        });
        category.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int position, long id) { refresh(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        findViewById(R.id.add).setOnClickListener(v -> startActivity(new Intent(this, NoteEditor.class)));
        findViewById(R.id.sort).setOnClickListener(v -> { hideKeyboard(); new AlertDialog.Builder(this).setTitle("笔记排序")
            .setSingleChoiceItems(NoteUi.SORT_LABELS, sort, (dialog, which) -> {
                sort = which; NoteUi.prefs(this).edit().putInt("sort", sort).apply(); dialog.dismiss(); refresh();
            }).setNegativeButton("取消", null).show(); });
        findViewById(R.id.theme).setOnClickListener(v -> { hideKeyboard(); new AlertDialog.Builder(this).setTitle("选择主题")
            .setSingleChoiceItems(new String[]{"浅色 · 清新绿", "深色 · 夜间"}, NoteUi.prefs(this).getBoolean("dark", false) ? 1 : 0,
            (dialog, which) -> { NoteUi.prefs(this).edit().putBoolean("dark", which == 1).apply(); dialog.dismiss(); recreate(); })
            .setNegativeButton("取消", null).show(); });
        if (state != null) {
            category.setSelection(state.getInt("category", 0));
            search.setQuery(state.getString("query", ""), false);
        }
        search.clearFocus();
    }
    private void hideKeyboard() {
        search.clearFocus();
        android.view.inputmethod.InputMethodManager keyboard =
            (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(search.getWindowToken(), 0);
    }
    @Override protected void onResume() { super.onResume(); refresh(); }
    @Override protected void onSaveInstanceState(Bundle out) {
        out.putString("query", search.getQuery().toString()); out.putInt("category", category.getSelectedItemPosition()); super.onSaveInstanceState(out);
    }
    private void refresh() {
        if (search == null || adapter == null) return;
        String keyword = search.getQuery().toString().trim();
        ArrayList<String> clauses = new ArrayList<>(), args = new ArrayList<>();
        if (!keyword.isEmpty()) {
            // Bound parameters and escaped LIKE wildcards make %, _ and quotes literal input.
            clauses.add("(title LIKE ? ESCAPE '\\' OR note LIKE ? ESCAPE '\\')");
            String pattern = "%" + keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            args.add(pattern); args.add(pattern);
        }
        if (category.getSelectedItemPosition() > 0) { clauses.add("category = ?"); args.add(category.getSelectedItem().toString()); }
        rows.clear();
        try (Cursor c = getContentResolver().query(NotePad.Notes.CONTENT_URI,
                new String[]{"_id", "title", "note", "category", "modified"},
                clauses.isEmpty() ? null : String.join(" AND ", clauses), args.toArray(new String[0]), NoteUi.SORT_SQL[sort])) {
            if (c != null) while (c.moveToNext()) rows.add(new NoteRow(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4)));
        }
        adapter.notifyDataSetChanged();
        count.setText(getString(R.string.note_count, rows.size(), NoteUi.SORT_LABELS[sort]));
        empty.setText(keyword.isEmpty() && category.getSelectedItemPosition() == 0 ? "还没有笔记\n点击下方按钮，记录第一个想法。" : "没有匹配的笔记\n试试其他关键词或分类。");
    }
    private static class NoteRow {
        final long id, modified; final String title, content, category;
        NoteRow(long id, String title, String content, String category, long modified) {
            this.id=id; this.title=title; this.content=content; this.category=category; this.modified=modified;
        }
    }
}
