package com.example.note;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class NoteDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "notes.db";
    private static final int DATABASE_VERSION = 3;

    // Bảng ghi chú chính: cho phép 1 ngày có nhiều note
    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_DATE = "note_date"; // dd-MM-yyyy
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_CONTENT = "content";
    // 0 = hiển thị theo ngày, 1 = hiển thị theo tiêu đề
    public static final String COLUMN_DISPLAY_MODE = "display_mode";

    // Bảng To-Do (hiện chưa dùng, để mở rộng sau)
    public static final String TABLE_TODOS = "todos";
    public static final String COLUMN_TODO_ID = "_id";
    public static final String COLUMN_TODO_TEXT = "text";
    public static final String COLUMN_TODO_DONE = "done";

    // Bảng Quick Note (hiện chưa dùng, để mở rộng sau)
    public static final String TABLE_QUICK = "quick_note";
    public static final String COLUMN_QUICK_ID = "_id";
    public static final String COLUMN_QUICK_CONTENT = "content";

    public NoteDbHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createNotes = "CREATE TABLE " + TABLE_NOTES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_DATE + " TEXT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_CONTENT + " TEXT, " +
                COLUMN_DISPLAY_MODE + " INTEGER DEFAULT 1" +
                ");";
        db.execSQL(createNotes);

        String createTodos = "CREATE TABLE " + TABLE_TODOS + " (" +
                COLUMN_TODO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TODO_TEXT + " TEXT, " +
                COLUMN_TODO_DONE + " INTEGER DEFAULT 0" +
                ");";
        db.execSQL(createTodos);

        String createQuick = "CREATE TABLE " + TABLE_QUICK + " (" +
                COLUMN_QUICK_ID + " INTEGER PRIMARY KEY, " +
                COLUMN_QUICK_CONTENT + " TEXT" +
                ");";
        db.execSQL(createQuick);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            String createTodos = "CREATE TABLE IF NOT EXISTS " + TABLE_TODOS + " (" +
                    COLUMN_TODO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TODO_TEXT + " TEXT, " +
                    COLUMN_TODO_DONE + " INTEGER DEFAULT 0" +
                    ");";
            db.execSQL(createTodos);

            String createQuick = "CREATE TABLE IF NOT EXISTS " + TABLE_QUICK + " (" +
                    COLUMN_QUICK_ID + " INTEGER PRIMARY KEY, " +
                    COLUMN_QUICK_CONTENT + " TEXT" +
                    ");";
            db.execSQL(createQuick);
        }

        if (oldVersion < 3) {
            // Thay đổi cấu trúc bảng notes để hỗ trợ nhiều note / ngày.
            // Cách đơn giản nhất: drop bảng cũ và tạo lại (sẽ mất dữ liệu ghi chú cũ).
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
            onCreate(db);
        }
    }

    // ====== Note CRUD (nhiều note / ngày, có tiêu đề và mode hiển thị) ======

    public static class NoteItem {
        public long id;
        public String date;
        public String title;
        public String content;
        public int displayMode; // 0 = ngày, 1 = tiêu đề

        public NoteItem(long id, String date, String title, String content, int displayMode) {
            this.id = id;
            this.date = date;
            this.title = title;
            this.content = content;
            this.displayMode = displayMode;
        }
    }

    public long insertNote(String date, String title, String content, int displayMode) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_CONTENT, content);
        values.put(COLUMN_DISPLAY_MODE, displayMode);
        return db.insert(TABLE_NOTES, null, values);
    }

    public void updateNote(long id, String date, String title, String content, int displayMode) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_CONTENT, content);
        values.put(COLUMN_DISPLAY_MODE, displayMode);
        db.update(TABLE_NOTES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteNote(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_NOTES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public NoteItem getNoteById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_NOTES,
                new String[]{COLUMN_ID, COLUMN_DATE, COLUMN_TITLE, COLUMN_CONTENT, COLUMN_DISPLAY_MODE},
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
        NoteItem note = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                note = new NoteItem(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4)
                );
            }
            cursor.close();
        }
        return note;
    }

    public List<NoteItem> getAllNotes() {
        List<NoteItem> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_NOTES,
                new String[]{COLUMN_ID, COLUMN_DATE, COLUMN_TITLE, COLUMN_CONTENT, COLUMN_DISPLAY_MODE},
                null,
                null,
                null,
                null,
                COLUMN_DATE + " DESC, " + COLUMN_ID + " DESC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                notes.add(new NoteItem(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4)
                ));
            }
            cursor.close();
        }
        return notes;
    }
}


