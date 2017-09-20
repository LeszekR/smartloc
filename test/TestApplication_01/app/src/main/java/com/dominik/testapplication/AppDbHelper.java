package com.dominik.testapplication;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Created by dominik on 16.09.17.
 */

public class AppDbHelper extends SQLiteOpenHelper {

    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "TestApplication.db";

    private static final String  SQL_CREATE_COORDINATES_TABLE =
            "CREATE TABLE " + AppDbContract.Coordinates.TABLE_NAME + "(" +
                    AppDbContract.Coordinates._ID + " INTEGER PRIMARY KEY," +
                    AppDbContract.Coordinates.TIMESTAMP_COLUMN + " INTEGER NOT NULL," +
                    AppDbContract.Coordinates.LONGITUDE_COLUMN + " REAL NOT NULL," +
                    AppDbContract.Coordinates.LATITUDE_COLUMN + " REAL NOT NULL);";

    private static final String SQL_DELETE_COORDINATES_TABLE =
            "DROP TABLE IF EXISTS " + AppDbContract.Coordinates.TABLE_NAME + ";";

    public AppDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(SQL_DELETE_COORDINATES_TABLE);
        db.execSQL(SQL_CREATE_COORDINATES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(SQL_DELETE_COORDINATES_TABLE);
        onCreate(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
}
