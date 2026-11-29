/* Derived from the AOSP NotePad sample, Apache-2.0. See docs/upstream. */
package com.example.android.notepad;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.SQLException;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class NoteEditor extends Activity {
    private Uri uri;
    private EditText title, content;
    private Spinner category;
    private String originalTitle = "", originalContent = "";
    private int originalCategory;
    @Override public void onCreate(Bundle state) {
        NoteUi.applyTheme(this); super.onCreate(state); setContentView(R.layout.note_editor);
        title=findViewById(R.id.title); content=findViewById(R.id.content); category=findViewById(R.id.editor_category);
        category.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, NoteUi.CATEGORIES));
        uri=getIntent().getData();
        if (uri != null) {
            try (Cursor c=getContentResolver().query(uri, new String[]{"title", "note", "category", "created", "modified"}, null, null, null)) {
                if (c == null || !c.moveToFirst()) { Toast.makeText(this, "笔记已不存在", Toast.LENGTH_SHORT).show(); finish(); return; }
                originalTitle=c.getString(0); originalContent=c.getString(1);
                for (int i=0;i<NoteUi.CATEGORIES.length;i++) if (NoteUi.CATEGORIES[i].equals(c.getString(2))) originalCategory=i;
                ((TextView)findViewById(R.id.editor_time)).setText(getString(R.string.editor_dates, NoteUi.time(c.getLong(3)), NoteUi.time(c.getLong(4))));
            }
        } else { ((TextView)findViewById(R.id.editor_time)).setText(R.string.new_note_time); }
        title.setText(originalTitle); content.setText(originalContent); category.setSelection(originalCategory);
        findViewById(R.id.delete).setVisibility(uri == null ? View.GONE : View.VISIBLE);
        findViewById(R.id.save).setOnClickListener(v -> save());
        findViewById(R.id.delete).setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("删除这条笔记？")
            .setMessage("删除后无法恢复。").setNegativeButton("取消", null).setPositiveButton("删除", (d,w) -> {
                getContentResolver().delete(uri,null,null); Toast.makeText(this,"已删除",Toast.LENGTH_SHORT).show(); finish();
            }).show());
    }
    private void save() {
        String t=title.getText().toString().trim(), body=content.getText().toString();
        if (t.isEmpty() && body.trim().isEmpty()) { title.setError("请填写标题或内容"); return; }
        if (t.isEmpty()) t="无标题笔记";
        ContentValues values=new ContentValues();
        values.put("title",t); values.put("note",body); values.put("category",category.getSelectedItem().toString());
        values.put("modified",System.currentTimeMillis());
        try {
            if (uri == null) {
                Uri saved = getContentResolver().insert(NotePad.Notes.CONTENT_URI, values);
                if (saved == null) { showSaveError(); return; }
                uri = saved;
            } else if (getContentResolver().update(uri, values, null, null) != 1) {
                showSaveError(); return;
            }
            Toast.makeText(this, R.string.note_saved, Toast.LENGTH_SHORT).show();
            finish();
        } catch (SQLException error) {
            showSaveError();
        }
    }
    private void showSaveError() {
        Toast.makeText(this, R.string.save_failed, Toast.LENGTH_LONG).show();
    }
    @Override public void onBackPressed() {
        boolean dirty=!originalTitle.equals(title.getText().toString()) || !originalContent.equals(content.getText().toString()) || originalCategory!=category.getSelectedItemPosition();
        if (!dirty) { super.onBackPressed(); return; }
        new AlertDialog.Builder(this).setTitle("保存修改？").setMessage("返回前可以保存当前笔记。")
            .setPositiveButton("保存",(d,w)->save()).setNegativeButton("放弃",(d,w)->finish()).setNeutralButton("继续编辑",null).show();
    }
}
