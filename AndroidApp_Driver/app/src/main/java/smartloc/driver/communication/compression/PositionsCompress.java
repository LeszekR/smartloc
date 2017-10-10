package smartloc.driver.communication.compression;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Klasa narzędziowa zawierająca funkcje wykorzystywane przy kompresji donych
 * przesyłanych z telefonu na serwer.
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 16-09-2017
 */

//==================================================================================================
public class PositionsCompress {


    // CONSTRUCTOR
    //==============================================================================================
    /**
     * Bezparametrowy konstruktor prywatny mający na celu uniemożliwienie
     * przypadkowego utworzenia instancji klasy PositionsCompress
     */
    private PositionsCompress() {}


    // PUBLIC
    //==============================================================================================
    /**
     * Przygotowanie czasu do dalszej obróbki (odcięcie dwóch ostatnich cyfr)
     *
     * @param timestamp czas sytemowy
     * @return String przetworzony czas
     */
//    public static String prepareTimestamp(long timestamp) {
//
//        StringBuilder sb = new StringBuilder();
//        String originalTimestamp = String.valueOf(timestamp);
//
//        int index = 8;  //Ilość znaków, które należy dodać do nowego łańcucha znaków
//
//        for (int i = 0; i < originalTimestamp.length(); i++) {
//            if (i < index)
//                sb.append(originalTimestamp.charAt(i));
//        }
//
//        return sb.toString();
//    }
    public static String prepareTimestamp(String timestamp) {

        StringBuilder sb = new StringBuilder();

        // Liczba znaków, które należy dodać do nowego łańcucha znaków
        int index = 8;

        for (int i = 0; i < timestamp.length(); i++)
            if (i < index)
                sb.append(timestamp.charAt(i));

        return sb.toString();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Przygotowanie współrzędnej geograficznej do dalszej obróbki
     * (współrzędna będzie posiadać 4 cyfry po przecinku)
     *
     * @param coordinate współrzędna geograficzna
     * @return String przetworzona współrzędna geograficzna
     */
//    public static String prepareCoordinate(double coordinate) {
    public static String prepareCoordinate(String originalCoordinate) {

        StringBuilder sb = new StringBuilder();
//        String originalCoordinate = String.valueOf(coordinate);
        String[] stringArray = originalCoordinate.split("\\.");

        int index = 4;  //Liczba znaków po przecinku, które mają zostać dodane do nowego łańcucha znaków

        //Dopisanie do StringBuild liczb przed przecinkiem
        for (int i = 0; i < stringArray[0].length(); i++)
            sb.append(stringArray[0].charAt(i));

        sb.append('.');

        // Dopisanie do StringBuilder liczb po przecinku
        if (stringArray[1].length() < index) {
            int i = 0;

            //Przepisanie liczb z tablicy stringArray
            for (; i < stringArray[1].length(); i++)
                sb.append(stringArray[1].charAt(i));

            //Uzupełnienie pozostałych miejsc 0
            for (; i < index; i++)
                sb.append('0');
        } else {
            for (int i = 0; i < stringArray[1].length(); i++)
                if (i < index)
                    sb.append(stringArray[1].charAt(i));
        }
        return sb.toString();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Funkcja pomocnicza wykorzystywana przy kompresji czasu
     *
     * @param number1 czas wzorcowy
     * @param number2 czas do skompresowania
     * @return String skompresowany czas
     */
    private static String compress(String number1, String number2) {

        char character1 = '\0';
        char character2 = '\0';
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

    //----------------------------------------------------------------------------------------------
    /**
     * Kompresja współrzędnych geograficznych początkowej pozycji pojazdu (usunięcie kropki
     * dziesiętnej)
     *
     * @param longitude długość geograficzna
     * @param latitude szerokość geograficzna
     * @return String skompresowane współrzędne geograficzne
     */
    public static String compressFirstPosition(String longitude, String latitude) {

        String[] firstCoordinateArray = longitude.split("\\.");
        String[] secondCoordinateArray = latitude.split("\\.");
        StringBuilder sb = new StringBuilder();

        sb.append(firstCoordinateArray[0]);
        sb.append(firstCoordinateArray[1]);
        sb.append("*");
        sb.append(secondCoordinateArray[0]);
        sb.append(secondCoordinateArray[1]);
        sb.append("*");

        return sb.toString();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Kompresja czasu systemowego
     *
     * @param timestamp1 czas wzorcowy
     * @param timestamp2 czas do skompresowania
     * @return String skompresowany czas
     */
    public static String compressTimestamp(String timestamp1, String timestamp2) {
        return compress(timestamp1, timestamp2);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Kompresja współrzędnych geograficznych kolejnych pozycji
     * <ul>
     *     <li>Pozycje mają tyle samo cyfr, przepisywanie pozycji od pierwszej znalezionej różnicy</li>
     *     <li>Pozycja do skompresowania ma mnie cyfr, dodanie znaku ! i przepisanie wszystkich cyfr</li>
     *     <li>Pozycja do skompresowania ma więcej cyfr, przepisanie wszystkich cyfr</li>
     * </ul>
     *
     * @param coordinate1 pozycja wzorcowa
     * @param coordinate2 pozycja do skompresowania
     * @return String skompresowana pozycja
     */
    public static String compressCoordinate(String coordinate1, String coordinate2) {
        StringBuilder sb = new StringBuilder();
        char character1 = coordinate1.charAt(0);
        char character2 = coordinate2.charAt(0);

        // Ustalenie, czy znak należy dopisać do ciągu wynikowego czy nie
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

        //Podział koordynatów na część przed i za przecinkiem
        String[] firstCoordinate = coordinate1.split("\\.");
        String[] secondCoordinate = coordinate2.split("\\.");
        int length1 = firstCoordinate[0].length();
        int length2 = secondCoordinate[0].length();

        //Kompresja części przed przecinkiem
        if (length1 == length2) {
            sb.append(compress(firstCoordinate[0], secondCoordinate[0]));
        } else if (length2 < length1) {
            sb.append('!');
            sb.append(secondCoordinate[0]);
        } else {
            sb.append(secondCoordinate[0]);
        }

        //Kompresja części za przecinkiem
        sb.append(compress(firstCoordinate[1], secondCoordinate[1]));

        return sb.toString();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Drugi stopień kompresji. Zamiana wartości na ich odpowiednick w systemie o podstawie 240
     *
     * @param value łańcuch znaków otrzymany w wyniku wykonania pierwszej części kompresji
     * @return String skompresowana pozycja
     */
    public static String secondCompression(String value, int defaultLength) {
        final int exclamationMark = 255;
        final int minusAndExclamationMark = 254;
        final int plusAndExclamationMark = 253;
        final int minusSign = 252;
        final int plusSign = 251;
        final int zeroChars = 247;

        long number = 0;
        char plusMinusSign = '\0';
        char sign = '\0';
        String readNChars = "";
        String result = "";
        int resultLength;

        if (value.length() > 0) {
            //Jeśli na początku znajdują się znaki inne niż cyfry - ustawienie ich symbolu w kodzie ASCII
            sign = value.charAt(0);

            if (!isNumeric(String.valueOf(sign))) {
                value = value.substring(1);

                if (sign == '!') {
                    plusMinusSign = (char) exclamationMark;
                } else if (value.charAt(0) == '!') {
                    value = value.substring(1);

                    if (sign == '-')
                        plusMinusSign = (char) minusAndExclamationMark;
                    else
                        plusMinusSign = (char) plusAndExclamationMark;
                } else if (sign == '-') {
                    plusMinusSign = (char) minusSign;
                } else {
                    plusMinusSign = (char) plusSign;
                }
            }

            number = Long.parseLong(value);

            //Zamiana liczby w systemie dziesiętnym na znaki ASCII w systemie 240-kowym
            do {
                result = String.valueOf(number % 240) + result;
                number /= 240;
            } while (number != 0);

            //Dodanie liczby znaków do odczytania przez dekompresor, jeśli liczba ta jest inna niż domyślna
            resultLength = result.length();

            if (resultLength != defaultLength) {
                readNChars = String.valueOf(zeroChars + resultLength);
            }

            int tmpValue = Integer.parseInt(result);
            char bla = (char) tmpValue;

            if (plusMinusSign == '\0')
                result = readNChars + String.valueOf(bla);
            else
                result = String.valueOf(plusMinusSign) + readNChars + String.valueOf(bla);
        }

        return result;
    }


    // PRIVATE
    //==============================================================================================
    /**
     * Funkcja sprawdzająca, czy pobrany znak jest liczbą
     *
     * @param value znak do sprawdzenia
     * @return boolean flaga wskazująca, czy dany znak jest liczbą
     *                  <ul>
     *                      <li>true - znak jest liczbą</li>
     *                      <li>false - znak nie jest liczbą</li>
     *                  </ul>
     */
    private static boolean isNumeric(String value) {
        Pattern pattern = Pattern.compile("\\d");
        Matcher matcher = pattern.matcher(value);

        return matcher.matches();
    }
}
