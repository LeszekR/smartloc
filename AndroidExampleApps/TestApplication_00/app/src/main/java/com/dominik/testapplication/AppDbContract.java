package com.dominik.testapplication;

import android.provider.BaseColumns;

/**
 * Created by dominik on 16.09.17.
 */

public final class AppDbContract {

    // W celu zabezpieczenia się przed przypadkowym utworzeniem egzemplarza klasy, utworzony jest konstruktor prywatny
    private AppDbContract() {}

    // Klasa wewnętrzna, która definiuje struktury tabel w bazie danych
    public static class Coordinates implements BaseColumns {
        public static final String TABLE_NAME = "COORDINATES";
        public static final String TIMESTAMP_COLUMN = "TIMESTAMP";
        public static final String LONGITUDE_COLUMN = "LONGITUDE";
        public static final String LATITUDE_COLUMN = "LATITUDE";
    }
}
