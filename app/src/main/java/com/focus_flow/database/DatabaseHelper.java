package com.focus_flow.database;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import com.focus_flow.models.Task;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "focusflow.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_TABLE = "CREATE TABLE " + TaskContract.TABLE_NAME + " ("
                + TaskContract.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TaskContract.COLUMN_TITLE + " TEXT NOT NULL, "
                + TaskContract.COLUMN_DEADLINE + " TEXT, "
                + TaskContract.COLUMN_PRIORITY + " TEXT, "
                + TaskContract.COLUMN_CATEGORY + " TEXT, "
                + TaskContract.COLUMN_STATUS + " INTEGER DEFAULT 0)";

        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TaskContract.TABLE_NAME);
        onCreate(db);
    }

    // INSERT
    public long insertTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(TaskContract.COLUMN_TITLE, task.getTitle());
        values.put(TaskContract.COLUMN_DEADLINE, task.getDeadline());
        values.put(TaskContract.COLUMN_PRIORITY, task.getPriority());
        values.put(TaskContract.COLUMN_CATEGORY, task.getCategory());
        values.put(TaskContract.COLUMN_STATUS, task.getStatus());

        return db.insert(TaskContract.TABLE_NAME, null, values);
    }

    // FETCH ALL
    public List<Task> getAllTasks() {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TaskContract.TABLE_NAME + " ORDER BY deadline ASC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task();
                task.setId(cursor.getInt(cursor.getColumnIndexOrThrow(TaskContract.COLUMN_ID)));
                task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(TaskContract.COLUMN_TITLE)));
                task.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow(TaskContract.COLUMN_DEADLINE)));
                task.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(TaskContract.COLUMN_PRIORITY)));
                task.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(TaskContract.COLUMN_CATEGORY)));
                task.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow(TaskContract.COLUMN_STATUS)));

                list.add(task);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    // UPDATE
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(TaskContract.COLUMN_TITLE, task.getTitle());
        values.put(TaskContract.COLUMN_DEADLINE, task.getDeadline());
        values.put(TaskContract.COLUMN_PRIORITY, task.getPriority());
        values.put(TaskContract.COLUMN_CATEGORY, task.getCategory());
        values.put(TaskContract.COLUMN_STATUS, task.getStatus());

        return db.update(
                TaskContract.TABLE_NAME,
                values,
                TaskContract.COLUMN_ID + "=?",
                new String[]{String.valueOf(task.getId())}
        );
    }

    // DELETE
    public void deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(
                TaskContract.TABLE_NAME,
                TaskContract.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }
}