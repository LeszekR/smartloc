package com.dominik.testapplication;

import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

/**
 * Created by dominik on 16.09.17.
 */

public class FirstReceiver extends BroadcastReceiver {

    public final static String FIRST_RECEIVER_MESSAGE = "FIRST_BROADCAST_RECEIVER";

    private final static String LOG_TAG = "FIRST_RECEIVER";
    private final static int INTERVAL = 20; // Miniony czas w minutach
    private static int INVOKE_NUMBER = 0; // Liczba wywołań konstruktora
    private static double LONGITUDE_FACTOR = 0.114498; // Zmiana długości geograficznej po przejechaniu 20 km
    private static double LATITUDE_FACTOR = 0.166843; // Zmiana szerokości geograficznej po przejechaniu 20 km
    private static int DISTANCE = 20; // Przejechana odległość w kilometrach

    private static long TIMESTAMP; // Bieżący czas
    private static double LATITUDE; // Bieżąca szerokość geograficzna
    private static double LONGITUDE; // Bieżąca długość geograficzna
    public static long LAST_ROW_INDEX;  // Indeks ostatniego wiersza w bazie danych

    static {
        TIMESTAMP = FirstService.STARTING_TIMESTAMP;
        LATITUDE = FirstService.STARTING_LATITUDE;
        LONGITUDE = FirstService.STARTING_LONGITUDE;
        LAST_ROW_INDEX = 0;
    }

    public FirstReceiver() {
        super();
        INVOKE_NUMBER++;
        TIMESTAMP = Util.modifyTime(FirstService.STARTING_TIMESTAMP, INVOKE_NUMBER, INTERVAL);
        LONGITUDE = Util.changeLongitude(DISTANCE, LONGITUDE_FACTOR, LONGITUDE);
        LATITUDE = Util.changeLatitude(DISTANCE, LATITUDE_FACTOR, LATITUDE);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(LOG_TAG, "CURRENT TIME: " + TIMESTAMP + " CURRENT LONGITUDE: " + LONGITUDE + " CURRENT LATITUDE: " + LATITUDE);

        // Utworzenie połączenia z bazą danych
        AppDbHelper dbHelper = new AppDbHelper(context);

        // Pobranie bazy danych w trybie do zapisu
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Utworzenie mapy z wartościami do zapisu, gdzie kluczami są nazwy kolumn
        ContentValues values = new ContentValues();
        values.put(AppDbContract.Coordinates.TIMESTAMP_COLUMN, TIMESTAMP);
        values.put(AppDbContract.Coordinates.LONGITUDE_COLUMN, LONGITUDE);
        values.put(AppDbContract.Coordinates.LATITUDE_COLUMN, LATITUDE);

        // Zapisanie wartości w bazie danych
        LAST_ROW_INDEX = db.insert(AppDbContract.Coordinates.TABLE_NAME, null, values);
    }
}
