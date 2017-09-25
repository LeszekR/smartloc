package com.dominik.testapplication;

import android.provider.BaseColumns;

/**
 * Klasa opakowująca klasy definiujące struktury tabel w bazie danych
 * @author Dominik Kreński
 * @version 1.0
 * @since 16-09-2017
 */
public final class AppDbContract {

    /**
     * Konstruktor prywatny uniemożliwiający przypadkową inicjalizację obiektów klasy.
     */
    private AppDbContract() {}

    /**
     * Klasa wewnętrzna definiująca strukturę tabeli Coordinates.
     * @author Dominik Kreński
     * @version 1.0
     * @since 16-09-2017
     */
    public static class Coordinates implements BaseColumns {
        /** nazwa tabeli */
        public static final String TABLE_NAME = "COORDINATES";
        /** nazwa kolumny przechowującej czas systemowy */
        public static final String TIMESTAMP_COLUMN = "TIMESTAMP";

        /** nazwa kolumny przechowującej długość geograficzną */
        public static final String LONGITUDE_COLUMN = "LONGITUDE";

        /** nazwa kolumny przechowującej szerokość geograficzną */
        public static final String LATITUDE_COLUMN = "LATITUDE";
    }
}
