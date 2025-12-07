package com.example.mydemo.data.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * SQLite helper that stores the demo login accounts required in PART2.
 */
public class UserDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "user_auth.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_DISPLAY_NAME = "display_name";
    public static final String COLUMN_SIGNATURE = "signature";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USERNAME + " TEXT NOT NULL UNIQUE, " +
                    COLUMN_PASSWORD + " TEXT NOT NULL, " +
                    COLUMN_DISPLAY_NAME + " TEXT NOT NULL, " +
                    COLUMN_SIGNATURE + " TEXT NOT NULL" +
                    ");";

    public UserDatabaseHelper(@NonNull Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        insertSeedUser(db, "demo@xingtu.com", "123456", "醒图体验官", "热爱用影像记录生活");
        insertSeedUser(db, "android@camp.com", "camp2025", "安卓训练营", "相信持续学习的力量");
    }

    private void insertSeedUser(SQLiteDatabase db, String username, String password, String displayName, String signature) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_DISPLAY_NAME, displayName);
        values.put(COLUMN_SIGNATURE, signature);
        db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    @Nullable
    public UserAccount authenticate(@NonNull String username, @NonNull String password) {
        SQLiteDatabase db = getReadableDatabase();
        String selection = COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_USERNAME, COLUMN_DISPLAY_NAME, COLUMN_SIGNATURE},
                selection,
                selectionArgs,
                null,
                null,
                null
        );
        try {
            if (cursor.moveToFirst()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME));
                String displayName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DISPLAY_NAME));
                String signature = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SIGNATURE));
                return new UserAccount(id, name, displayName, signature);
            }
        } finally {
            cursor.close();
        }
        return null;
    }
}
