package com.dominik.testapplication;

import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

/**
 * Klasa rozszerzająca <b>BroadcastReceiver</b> mająca za zadanie odbieranie komunikatów wysyłanych
 * przez serwis <b>FirstService</b>
 * @author Dominik Kreński
 * @version 1.0
 * @since 16-09-2017
 */

public class FirstReceiver extends BroadcastReceiver {

    /** komunikat odbierany przez klasę */
    public final static String FIRST_RECEIVER_MESSAGE = "FIRST_BROADCAST_RECEIVER";

    /** tag dla logów */
    private final static String LOG_TAG = "FIRST_RECEIVER";

    /** interwał czasu */
    private final static int INTERVAL = 20;

    /** liczba wywołań konstruktora */
    private static int INVOKE_NUMBER = 0;

    /** zmiana długości geograficznej po przejechaniu 20 km */
    private static double LONGITUDE_FACTOR = 0.114498;

    /** zmiana szerokości geograficznej po przejechaniu 20 km */
    private static double LATITUDE_FACTOR = 0.166843;

    /** przejechana odległość w kilometrach */
    private static int DISTANCE = 20;

    /** aktualny czas */
    private static long TIMESTAMP; // Bieżący czas

    /** aktualna szerokość geograficzna */
    private static double LATITUDE;

    /** aktualna długość geograficzna */
    private static double LONGITUDE;

    /** indeks ostatniego wiersza w tabeli */
    public static long LAST_ROW_INDEX;

    static {
        TIMESTAMP = FirstService.STARTING_TIMESTAMP;
        LATITUDE = FirstService.STARTING_LATITUDE;
        LONGITUDE = FirstService.STARTING_LONGITUDE;
        LAST_ROW_INDEX = 0;
    }

    /**
     * Inicjalizuje instancję klasy.
     */
    public FirstReceiver() {
        super();
        INVOKE_NUMBER++;
        TIMESTAMP = Util.modifyTime(FirstService.STARTING_TIMESTAMP, INVOKE_NUMBER, INTERVAL);
        LONGITUDE = Util.changeLongitude(DISTANCE, LONGITUDE_FACTOR, LONGITUDE);
        LATITUDE = Util.changeLatitude(DISTANCE, LATITUDE_FACTOR, LATITUDE);
    }

    /**
     * Metoda wywoływana podczas otrzymania komunikatu od FirstService
     * @param context kontekst wywołania
     * @param intent przekazana intencja
     */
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
