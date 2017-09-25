package com.dominik.testapplication;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Klasa pomocnicza umożliwiająca połączenie z bazą danych
 * @author Dominik Kreński
 * @version 1.0
 * @since 17-09-2017
 */
public class AppDbHelper extends SQLiteOpenHelper {

    /** wersja bazy danych */
    public static final int DATABASE_VERSION = 1;

    /** nazwa bazy danych */
    public static final String DATABASE_NAME = "TestApplication.db";

    /** SQL do tworzenia tabeli COORDINATES */
    private static final String  SQL_CREATE_COORDINATES_TABLE =
            "CREATE TABLE " + AppDbContract.Coordinates.TABLE_NAME + "(" +
                    AppDbContract.Coordinates._ID + " INTEGER PRIMARY KEY," +
                    AppDbContract.Coordinates.TIMESTAMP_COLUMN + " INTEGER NOT NULL," +
                    AppDbContract.Coordinates.LONGITUDE_COLUMN + " REAL NOT NULL," +
                    AppDbContract.Coordinates.LATITUDE_COLUMN + " REAL NOT NULL);";

    /** SQL do usuwania tabeli COORDINATES */
    private static final String SQL_DELETE_COORDINATES_TABLE =
            "DROP TABLE IF EXISTS " + AppDbContract.Coordinates.TABLE_NAME + ";";

    /**
     * Inicjalizuje instancję klasy przekazanym do niej kontekstem wywołania klasy
     * @param context kontekst wywołania klasy
     */
    public AppDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Metoda wywoływana podczas tworzenia połączenia z bazą danych
     * @param db referencja do obiektu bazy danych
     */
    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(SQL_DELETE_COORDINATES_TABLE);
        db.execSQL(SQL_CREATE_COORDINATES_TABLE);
    }

    /**
     * Metoda wywoływana podczas aktualizacji bazy danych
     * @param db referencja do obiektu bazy danych
     * @param oldVersion poprzednia wersja bazy danych
     * @param newVersion nowa wersja bazy danych
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(SQL_DELETE_COORDINATES_TABLE);
        onCreate(db);
    }

    /**
     * Metoda wywoływana podczas cofania zmian wprowadzanych do bazy danych
     * @param db referencja do obiektu bazy danych
     * @param oldVersion poprzednia wersja bazy danych
     * @param newVersion nowa wersja bazy danych
     */
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
}
