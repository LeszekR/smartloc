package com.dominik.testapplication;

import java.util.Random;

/**
 * Klasa narzędziowa zawierająca funkcje wykorzystywane przy kompresji danych
 * przesyłanych z telefonu na serwer.
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 16-09-2017
 */
public class Util {
    /**
     * Bezparametrowy konstruktor prywatny mający na celu uniemożliwienie
     * przypadkowego utworzenia instancji klasy Util.
     */
    private Util() {}

    /**
     * Pobiera aktualny czas systemowy w sekundach (Unix timestamp)
     * @return long czas systemowy (w sekundach)
     */
    public static long getCurrentTime() {
        return System.currentTimeMillis() / 1000;
    }

    /**
     * Generuje początkową długość geograficzną
     * @return double początkowa długość geograficzna
     */
    public static double generateStartingLongitude() {
        Random random = new Random();
        return random.nextDouble() * 360 - 180;
    }

    /**
     * Generuje początkową szerokość geograficzną
     * @return double początkowa szerokość geograficzna
     */
    public static double generateStartingLatitude() {
        Random random = new Random();
        return random.nextDouble() * 180 - 90;
    }

    /**
     * Zwiększenie czasu początkowego o zadaną wartość
     * @param startTime czas początkowy
     * @param invokeNumber liczba wywołań metody
     * @param interval przyrost czasu
     * @return long zmodyfikowany czas
     */
    public static long modifyTime(long startTime, int invokeNumber, int interval) {
        return startTime + 60 * interval * invokeNumber;
    }

    /**
     * Zmiana długości geograficznej. W przypadku prawdopodobieństwa < 0.2 długość jest zmniejszana,
     * w przeciwnym wypadku długośc zostanie zwiększona.
     * @param distance przejechana odległość w kilometrach
     * @param longitudeFactor zmiana długości geograficznej przy przejechaniu odległości distance
     * @param longitude początkowa długość geograficzna
     * @return double nowa długość geograficzna
     */
    public static double changeLongitude(int distance, double longitudeFactor, double longitude) {
        Random random = new Random();
        int currentDistance = random.nextInt(distance + 1);
        double probability = random.nextDouble();

        double longitudeInterval = (longitudeFactor * currentDistance) / distance;  //Nowa długość geograficzna przy przyjechaniu dystansu z przedziału [0;20]

        if (probability <= 0.2)
            longitude -= longitudeInterval;
        else
            longitude += longitudeInterval;

        return longitude;
    }

    /**
     * Zmiana szerokości geograficznej. W przypadku prawdopodobieństwa < 0.2, szerokość jest
     * zmniejszana, w przeciwnym wypdadku szerokość zostanie zwiększona
     * @param distance przejechana odległość w kilometrach
     * @param latitudeFactor zmiana szerokości geograficznej przy przejechaniu odległości distance
     * @param latitude początkowa szerokość geograficzna
     * @return double nowa szerokość geograficzna
     */
    public static double changeLatitude(int distance, double latitudeFactor, double latitude) {
        Random random = new Random();
        int currentDistance = random.nextInt(distance + 1);
        double probability = random.nextDouble();

        double latitudeInterval = (latitudeFactor * currentDistance) / distance;

        if (probability <= 0.2)
            latitude -= latitudeInterval;
        else
            latitude += latitudeInterval;

        return latitude;
    }

    /**
     * Przygotowanie czasu do dalszej obróbki (odcięcie dwóch ostatnich cyfr)
     * @param timestamp czas systemowy
     * @return String przetworzony czas
     */
    public static String prepareTimestamp(long timestamp) {
        StringBuilder sb = new StringBuilder();
        String originalTimestamp = String.valueOf(timestamp);

        int index = 8; // Ilość znaków, które należy dodać do nowego łańcucha znaków

        for (int i = 0; i < originalTimestamp.length(); i++) {
            if (i < index)
                sb.append(originalTimestamp.charAt(i));
        }

        return sb.toString();
    }

    /**
     * Przygotowanie współrzędnej geograficznej do dalszej obróbki
     * (współrzędna będzie posiadać 6 cyfr po przecinku)
     * @param coordinate współrzędna geograficzna
     * @return String przetworzona współrzędna geograficzna
     */
    public static String prepareCoordinate(double coordinate) {
        StringBuilder sb = new StringBuilder();
        String originalCoordinate = String.valueOf(coordinate);
        String[] stringArray = originalCoordinate.split("\\.");

        int index = 6; // Liczba znaków po przecinku, które mają zostać dodane do nowego łańcucha znaków

        // Dopisanie do StringBuilder liczb przed przecinkiem
        for (int i = 0; i < stringArray[0].length(); i++)
            sb.append(stringArray[0].charAt(i));

        sb.append('.');

        // Dopisanie do StringBuilder liczb po przecinku
        if (stringArray[1].length() < index) {
            int i = 0;

            // Przepisanie liczb z tablicy stringArray
            for (; i < stringArray[1].length(); i++)
                sb.append(stringArray[1].charAt(i));

            // Uzupełnienie pozostałych miejsc 0
            for (; i < index; i++)
                sb.append('0');
        } else {
            for (int i = 0; i < stringArray[1].length(); i++)
                if (i < index)
                    sb.append(stringArray[1].charAt(i));
        }
        return sb.toString();
    }

    /**
     * Funkcja pomocnicza wykorzystywana przy kompresji czasu.
     * @param number1 czas wzorcowy
     * @param number2 czas do skompresowania
     * @return String skompresowany czas
     */
    private static String compress(String number1, String number2) {
        char character1;
        char character2;
        int length = number2.length();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            character1 = number1.charAt(i);
            character2 = number2.charAt(i);

            if (character2 != character1) {
                sb.append(character2);
                for (i++; i < length; i++)
                    sb.append(number2.charAt(i));
            }
        }

        return sb.toString();
    }

    /**
     * Kompresja współrzędnych geograficznych początkowej pozycji pojazdu (usunięcie kropki
     * dziesiętnej)
     * @param longitude długość geograficzna
     * @param latitude szerokość geograficzna
     * @return String skompresowane współrzędne geograficzne
     */
    public static String compressFirstPosition(double longitude, double latitude) {
        String firstCoordinate = String.valueOf(longitude);
        String secondCoordinate = String.valueOf(latitude);
        String[] firstCoordinateArray = firstCoordinate.split("\\.");
        String[] secondCoordinateArray = secondCoordinate.split("\\.");
        StringBuilder sb = new StringBuilder();
        sb.append(firstCoordinateArray[0]);
        sb.append(firstCoordinateArray[1]);
        sb.append("*");
        sb.append(secondCoordinateArray[0]);
        sb.append(secondCoordinateArray[1]);
        sb.append("*");
        return sb.toString();
    }

    /**
     * Kompresja czasu systemowego.
     * @param timestamp1 czas wzorcowy
     * @param timestamp2 czas do skompresowania
     * @return String skompresowany czas
     */
    public static String compressTimestamp(String timestamp1, String timestamp2) {
        return compress(timestamp1, timestamp2);
    }

    /**
     * Kompresja współrzędnych geograficznych kolejnych pozycji.
     * <ul>
     *     <li>Pozycje mają tyle samo cyfr, przepisywanie pozycji od pierwszej znalezionej różnicy</li>
     *     <li>Pozycja do skompresowania ma mniej cyfr, dodanie znaku ! i przepisanie wszystkich cyfr </li>
     *     <li>Pozycja do skompresowania ma więcej cyft, przepisanie wszystkich cyfr</li>
     * </ul>
     * @param coordinate1 pozycja wzorcowa
     * @param coordinate2 pozycja do skompresowania
     * @return String skompresowana pozycja
     */
    public static String compressCoordinate(String coordinate1, String coordinate2) {
        StringBuilder sb = new StringBuilder();
        char character1 = coordinate1.charAt(0);
        char character2 = coordinate2.charAt(0);

        // Ustalenie, czy znak należy dopisać do ciągu wynikowego czy też nie
        if (character1 == '-' && character2 != '-') {
            sb.append('+');
            coordinate1 = coordinate1.substring(1);
        }

        if (character1 == '-' && character2 == '-') {
            coordinate1 = coordinate1.substring(1);
            coordinate2 = coordinate2.substring(1);
        }

        if (character1 != '-' && character2 == '-') {
            sb.append('-');
            coordinate2 = coordinate2.substring(1);
        }

        // Podział koordynatów na część przed i za przecinkiem
        String[] firstCoordinate = coordinate1.split("\\.");
        String[] secondCoordinate = coordinate2.split("\\.");
        int length1 = firstCoordinate[0].length();
        int length2 = secondCoordinate[0].length();

        // Kompresja części przed przecinkiem
        if (length1 == length2) {
            sb.append(compress(firstCoordinate[0], secondCoordinate[0]));
        } else if (length2 < length1) {
            sb.append('!');
            sb.append(secondCoordinate[0]);
        } else {
            sb.append(secondCoordinate[0]);
        }

        // Kompresja części za przecinkiem
        sb.append(compress(firstCoordinate[1], secondCoordinate[1]));

        return sb.toString();
    }
}
