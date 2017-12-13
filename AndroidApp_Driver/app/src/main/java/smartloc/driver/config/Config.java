package smartloc.driver.config;

/**
 * Klasa konfiguracyjna aplikacji Smartloc
 * @author Dominik Kreński
 * @version 1.0
 * @since 19-10-2017
 */
public class Config {

    /**
     * Bezparametrowy, prywatny konstruktor, który ma zabezpieczyć przed utworzeniem
     * instancji danej klasy.
     */
    private Config() {}

    /**
     * Opóźnienie wywołania metody w sekundach
     * Plik: LocationReadSave_service.java
     */
    public static final int DELAY = 1;

    /**
     * Powtarzanie wywołania metody w sekundach
     * Plik: LocationReadSave_service.java
     */
    public static final int REPEAT_TIME = 1;

    /**
     * Interwał między próbami wysłania pozycji przez HTTP (w minutach)
     * Plik: LocationSend_service.java
     */
    public static final int LOCS_SENDING_TRY_HTTP_INTERVAL = 5;

    /**
     * Oczekiwanie na połączenie HTTP przez podany czas (w minutach),
     * w przeciwnym wypadku, wysłanie pozycji przez SMS
     * Plik: LocationSend_service.java
     */
    public static final int LOCS_SENDING_WAIT_FOR_HTTP =  30;

    /**
     * Opóźnienie wywołania metody (w sekundach)
     * Plik: LocationSend_service.java
     */
    public static final int INITIAL_DELAY = 1;

    /**
     * Powtarzanie wywołania metody (w sekundach)
     * Plik: LocationSend_service.java
     */
    public static final int LOCS_SENDING_INTERVAL = 10;

    /**
     * Uaktualnienie pozycji po przebyciu danego dystansu (w metrach)
     * Plik: LocationTrackerProvider.java
     */
    public static final int MIN_DISTANCE_CHANGE = 10;

    /**
     * Minimalny czas pomiędzy odczytami kolejnych pozycji (w milisekundach)
     * Plik: LocationTrackerProvider.java
     */
    public static final int MIN_TIME_BETWEEN_UPDATES = 5000;

    /**
     * ??????????????? (w milisekundach)
     * Plik: Main.java
     */
    public static final int UPDATE_DELTA_MS = 100;

    /**
     * Czas między kolejnymi próbami wysłania wiadomości (w milisekundach)
     * Plik: Sender.java
     */
    public static final int MS_BETWEEN_TRY_SEND = 1000 * 5;

    /**
     * Czas między kolejnymi próbami wysłania wiadomości przez SML (w milisekundach)
     * Plik: Sender.java
     */
    public static final long MS_UNTIL_TRY_SEND_BY_SMS = 1000L * 60L * 60L * 24L * 2L; // 2 days

    /**
     * Adres IP serwera
     * Plik: RawSender.java
     */
//    public static final String SERVER_IP = "192.168.2.254";
//    public static final String SERVER_IP = "smartloc.pl";
    public static final String SERVER_IP = "10.0.2.2:80";

    /**
     * Numer telefonu serwera
     * Plik: RawSender.java
     */
    public static final String SERVER_PHONE = "123456789";

    /**
     * Klucz stosowany do oznaczania COMPOSITE_PACKET
     * Plik: RawSender.java
     */
    public static final String COMPOSITE_PACKET_KEY = "w";

    /**
     * Klucz stosowany do oznaczenia hasła
     * Plik: RawSender.java
     */
    public static final String PASSWORD_KEY = "p";

    /**
     * Klucz stosowany do oznaczania numeru telefonu
     * Plik: RawSender.java
     */
    public static final String PHONE_NUMBER_KEY = "t";

    /**
     * Adres serwera
     * Plik: RawSender_Http.java
     */
//    public static final String SERVER_URL = "http://" + Config.SERVER_IP + "/php/msg_phone/phone_http.php";
    public static final String SERVER_URL = "http://" + Config.SERVER_IP + "/php/msg_phone/phone_http.php";
}
