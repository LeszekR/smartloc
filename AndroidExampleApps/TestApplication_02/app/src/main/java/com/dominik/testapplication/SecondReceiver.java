package com.dominik.testapplication;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/** Klasa rozszerzająca <b>BroadcastReceiver</b> mająca za zadanie odbieranie komunikatów
 * wysyłanych przez serwis <b>SecondService</b>
 * @author Dominik Kreński
 * @version 1.0
 * @since 19-09-2017
 */
public class SecondReceiver extends BroadcastReceiver {

    /** komunikat odbierany przez klasę */
    public final static String SECOND_RECEIVER_MESSAGE = "SECOND_BROADCAST_RECEIVER";

    /** tag dla logów */
    private final static String LOG_TAG = "SECOND_RECEIVER";

    /** symbol rozdzielający kolejne składowe pozycji */
    private final static String ASTERISK = "*";

    /** indeks ostatniego wiersza w tabeli */
    private static long LAST_INDEX;

    private List<Position> positions = new ArrayList<>();

    static {
        LAST_INDEX = 0;
    }

    /**
     * Metoda wywoływana podczas otrzymywania komunikatów od SecondService
     * @param context przekazany kontekst wywołania
     * @param intent przekazana intencja
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        positions.add(new Position(1505903888, 0.883214, -132.281728));
        positions.add(new Position(1505905088, 0.882214, -127.576973));
        positions.add(new Position(1505906288, 1.234400, -101.413289));
        positions.add(new Position(1505907488, 83.005412, 0.992581));
        positions.add(new Position(1505908688, -50.234888, 10.825641));
        positions.add(new Position(1505909888, -2.444936, -3.172385));
        positions.add(new Position(1505911088, 163.183341, 179.002536));
        // Utworzenie połączenia z bazą danych
        //AppDbHelper dbHelper = new AppDbHelper(context);

        // Pobranie bazy danych w trybie do odczytu
        //SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Zdefiniowanie projekcji
        //String[] projection = {
        //        AppDbContract.Coordinates._ID,
        //        AppDbContract.Coordinates.TIMESTAMP_COLUMN,
        //        AppDbContract.Coordinates.LONGITUDE_COLUMN,
        //        AppDbContract.Coordinates.LATITUDE_COLUMN
        //};

        //String offsetLimit = "" + LAST_INDEX + ", 50";

        /*Cursor cursor = db.query(
                AppDbContract.Coordinates.TABLE_NAME,
                projection,
                null,
                null,
                null,
                null,
                null,
                offsetLimit
        );*/

        String timestamp1 = "";
        String timestamp2 = "";
        String longitude1 = "";
        String longitude2 = "";
        String latitude1 = "";
        String latitude2 = "";
        StringBuilder sb = new StringBuilder();

        /*while (cursor.moveToNext()) {
            LAST_INDEX++;
            long id = cursor.getLong(cursor.getColumnIndex(AppDbContract.Coordinates._ID));
            long timestamp = cursor.getLong(cursor.getColumnIndex(AppDbContract.Coordinates.TIMESTAMP_COLUMN));
            double longitude = cursor.getDouble(cursor.getColumnIndex(AppDbContract.Coordinates.LONGITUDE_COLUMN));
            double latitude = cursor.getDouble(cursor.getColumnIndex(AppDbContract.Coordinates.LATITUDE_COLUMN));

            //Utworzenie klasy Position i dodanie jej do listy
            Position position = new Position(timestamp, longitude, latitude);
            positions.add(position);
        }*/

        // Wykonanie kompresji na przekazanych danych
        for (int i = 0; i < positions.size(); i++) {
            if (i == 0) {
                sb.append(Util.prepareTimestamp(positions.get(i).getTimestamp()));
                sb.append(ASTERISK);
                sb.append(Util.compressFirstPosition(positions.get(i).getLongitude(), positions.get(i).getLatitude()));
            } else {
                timestamp1 = Util.prepareTimestamp(positions.get(i - 1).getTimestamp());
                longitude1 = Util.prepareCoordinate(positions.get(i - 1).getLongitude());
                latitude1 = Util.prepareCoordinate(positions.get(i - 1).getLatitude());

                timestamp2 = Util.prepareTimestamp(positions.get(i).getTimestamp());
                longitude2 = Util.prepareCoordinate(positions.get(i).getLongitude());
                latitude2 = Util.prepareCoordinate(positions.get(i).getLatitude());

                sb.append(Util.compressTimestamp(timestamp1, timestamp2));
                sb.append(ASTERISK);
                sb.append(Util.compressCoordinate(longitude1, longitude2));
                sb.append(ASTERISK);
                sb.append(Util.compressCoordinate(latitude1, latitude2));
                sb.append(ASTERISK);
            }
        }

        Log.d(LOG_TAG, sb.toString());
    }
}
