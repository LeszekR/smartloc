package smartloc.truckPhone.netGsmComm.controller.compression;

import android.support.annotation.NonNull;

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
public class CompressorTools {


    // CONSTRUCTOR
    //==============================================================================================
    /**
     * Bezparametrowy konstruktor prywatny mający na celu uniemożliwienie
     * przypadkowego utworzenia instancji klasy CompressorTools
     */
    private CompressorTools() {}


    // PUBLIC
    //==============================================================================================
    /**
     * Przygotowanie czasu do dalszej obróbki (odcięcie dwóch ostatnich cyfr)
     *
     * @param timestamp czas sytemowy
     * @return String przetworzony czas
     */
    public static String shortenTimestampStr(String timestamp) {

        StringBuilder sb = new StringBuilder();

        // Liczba znaków, które należy dodać do nowego łańcucha znaków
        int maxLength = 8;

        for (int i = 0; i < timestamp.length() && i < maxLength; i++)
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
    public static String prepareCoordinate(String coordinate) {

        StringBuilder sb = new StringBuilder();
        String[] stringArray = coordinate.split("\\.");

        //Liczba znaków po przecinku, które mają zostać dodane do nowego łańcucha znaków
        int maxLength = 4;

        //Dopisanie do StringBuild liczb przed przecinkiem
        sb.append(stringArray[0]);

        // Przecinek
        sb.append('.');

        // Dopisanie do StringBuilder liczb po przecinku
        int i = 0;

        //Przepisanie liczb z tablicy stringArray
        for (; i < stringArray[1].length() && i < maxLength; i++)
            sb.append(stringArray[1].charAt(i));

        //Uzupełnienie pozostałych miejsc 0
        for (; i < maxLength; i++)
            sb.append('0');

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
    private static String compress(@NonNull String number1, String number2) {

        char character1 = '\0';
        char character2 = '\0';
        int length = number2.length();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            character1 = number1.charAt(i);
            character2 = number2.charAt(i);

            if (character2 != character1)
                for (; i < length; i++)
                    sb.append(number2.charAt(i));
        }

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
    public static String compressTimestamp(@NonNull String timestamp1, @NonNull String timestamp2) {
        return compress(timestamp1, timestamp2);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Kompresja współrzędnych geograficznych początkowej pozycji pojazdu (usunięcie kropki
     * dziesiętnej)
     *
     * @param coord długość lub szerokość geograficzna
     * @return String skompresowane współrzędne geograficzne
     */
    public static String compressFirstCoord(String coord) {

        StringBuilder sb = new StringBuilder();
        String[] coordArray = coord.split("\\.");

        sb.append(coordArray[0]);
        sb.append(coordArray[1]);

        return sb.toString();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Kompresja współrzędnych geograficznych kolejnych pozycji
     * <ul>
     * <li>Pozycje mają tyle samo cyfr, przepisywanie pozycji od pierwszej znalezionej różnicy</li>
     * <li>Pozycja do skompresowania ma mnie cyfr, dodanie znaku ! i przepisanie wszystkich cyfr</li>
     * <li>Pozycja do skompresowania ma więcej cyfr, przepisanie wszystkich cyfr</li>
     * </ul>
     *
     * @param coordinate1 pozycja wzorcowa
     * @param coordinate2 pozycja do skompresowania
     * @return String skompresowana pozycja
     */
    public static String compressNextCoord(String coordinate1, String coordinate2) {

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
            String coord1 = coordinate1.replace(".", "");
            String coord2 = coordinate2.replace(".", "");
            sb.append(compress(coord1, coord2));
        }
        else {
            sb.append('!');
            String coord2 = coordinate2.replace(".", "");
            sb.append(coord2);
        }

//        //Kompresja części za przecinkiem
//        sb.append(compress(firstCoordinate[1], secondCoordinate[1]));

        return sb.toString();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Drugi stopień kompresji. Zamiana wartości na ich odpowiednick w systemie o podstawie 240
     *
     * @param value łańcuch znaków otrzymany w wyniku wykonania pierwszej części kompresji
     * @return String skompresowana pozycja
     */
    @NonNull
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
        StringBuilder result = new StringBuilder();
        int resultLength;

        if (value.length() > 0) {
            //Jeśli na początku znajdują się znaki inne niż cyfry - ustawienie ich symbolu w kodzie ASCII
            sign = value.charAt(0);

            if (!isNumeric(String.valueOf(sign))) {
                value = value.substring(1);

                if (sign == '!') {
                    plusMinusSign = (char) exclamationMark;
                }
                else if (value.charAt(0) == '!') {
                    value = value.substring(1);

                    if (sign == '-')
                        plusMinusSign = (char) minusAndExclamationMark;
                    else
                        plusMinusSign = (char) plusAndExclamationMark;
                }
                else if (sign == '-') {
                    plusMinusSign = (char) minusSign;
                }
                else {
                    plusMinusSign = (char) plusSign;
                }
            }

            number = Long.parseLong(value);

            //Zamiana liczby w systemie dziesiętnym na znaki ASCII w systemie 240-kowym
            do {
                result.insert(0, String.valueOf(number % 240));
                number /= 240;
            }
            while (number != 0);

            //Dodanie liczby znaków do odczytania przez dekompresor, jeśli liczba ta jest inna niż domyślna
            resultLength = result.length();

            if (resultLength != defaultLength) {
                readNChars = String.valueOf(zeroChars + resultLength);
            }

            int tmpValue = Integer.parseInt(result.toString());
            char bla = (char) tmpValue;

            if (plusMinusSign == '\0')
                result = new StringBuilder(readNChars + String.valueOf(bla));
            else
                result = new StringBuilder(String.valueOf(plusMinusSign) + readNChars + String.valueOf(bla));
        }

        return result.toString();
    }


    // PRIVATE
    //==============================================================================================
    /**
     * Funkcja sprawdzająca, czy pobrany znak jest liczbą
     *
     * @param value znak do sprawdzenia
     * @return boolean flaga wskazująca, czy dany znak jest liczbą
     * <ul>
     * <li>true - znak jest liczbą</li>
     * <li>false - znak nie jest liczbą</li>
     * </ul>
     */
    private static boolean isNumeric(String value) {
        Pattern pattern = Pattern.compile("\\d");
        Matcher matcher = pattern.matcher(value);

        return matcher.matches();
    }
}
