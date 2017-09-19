package com.dominik.testapplication;

import java.util.Random;

/**
 * Created by dominik on 16.09.17.
 */

public class Util {

    // Aby uniemożliwić przypadkową próbę inicjalizację klasy narzędziowej
    // zastosowany został bezargumentowy konstruktor prywatny
    private Util() {}

    public static long getCurrentTime() {
        return System.currentTimeMillis() / 1000;
    }

    public static double generateStartingLongitude() {
        Random random = new Random();
        return random.nextDouble() * 360 - 180;
    }

    public static double generateStartingLatitude() {
        Random random = new Random();
        return random.nextDouble() * 180 - 90;
    }

    public static long modifyTime(long startTime, int invokeNumber, int interval) {
        return startTime + 60 * interval * invokeNumber;
    }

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
        for (int i = 0; i < stringArray[1].length(); i++)
            if (i < index)
                sb.append(stringArray[1].charAt(i));

        return sb.toString();
    }

    public static String compressTimestamp(String timestamp1, String timestamp2) {
        char character1;
        char character2;
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < timestamp1.length(); i++) {
            character1 = timestamp1.charAt(i);
            character2 = timestamp2.charAt(i);

            if (character2 != character1)
                sb.append(character2);
        }

        return sb.toString();
    }

    public static String compressCoordinate(String coordinate1, String coordinate2) {
        char character1;
        char character2;
        StringBuilder sb = new StringBuilder();
        String[] coordinate1Array = coordinate1.split("\\.");
        String[] coordinate2Array = coordinate2.split("\\.");
        int length1 = coordinate1Array[0].length();
        int length2 = coordinate2Array[0].length();

        // Kompresja pierwszej części współrzędnej
        for (int i = 0; i < length2; i++) {
            if (i > length1 - 1) {
                sb.append(coordinate2Array[0].charAt(i));
            }
            else {
                character1 = coordinate1Array[0].charAt(i);
                character2 = coordinate2Array[0].charAt(i);
                if (character2 != character1)
                    sb.append(character2);
            }
        }

        sb.append('.');

        // Kompresja drugiej części współrzędnej
        for (int i = 0; i < coordinate1Array[1].length(); i++) {
            character1 = coordinate1Array[1].charAt(i);
            character2 = coordinate2Array[1].charAt(i);

            if (character2 != character1)
                sb.append(character2);
        }

        return sb.toString();
    }
}
