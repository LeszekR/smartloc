package smartloc.truckPhone.config;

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
     * Adres IP serwera
     * Plik: RawSender.java
     */
//    public static final String SERVER_IP_WEB = "31.179.162.230";
    public static final String SERVER_IP_WEB = "smartloc.pl";
    public static final String SERVER_IP_EMULATOR = "10.0.2.2";
    public static final String SERVER_IP_LAN_LR = "192.168.0.18";
    public static final String SERVER_IP_LAN_OFFICE = "192.168.2.254";

    /**
     * Adres serwera
     * Plik: RawSender_Http.java
     */
//    public static final String SERVER_URL = "https://" + Config.SERVER_IP_WEB + "/php/msg_phone/phone_http.php";
    public static final String SERVER_URL = "https://***/php/msg_phone/phone_http.php";

    /**
     * Numer telefonu serwera
     * Plik: RawSender.java
     */
    public static final String SERVER_PHONE = "123456789";

    /**
     * Częstotliwość wywoływania Main.triggerUpdateOfEverything()
     * Ta metoda wywołuje update() na wszystkich
     * obiektach cyklicznie wykonujących jakieś procedury -
     * żądanie hasła, odczyt pozycji, wysłanie pakietów, itd.
     * Plik: Main.java
     */
    public static final int UPDATE_INTERVAL_MS = 100;

    /**
     * Interwał żądania nowego hasła od serwera, wywoływanego dopóki nie otrzymamy hasła
     * Plik: AuthenticationChecker.java
     */
    public static final int CHECK_PASSWORD_INTERVAL_MS = 1000;

    /**
     * Uaktualnienie pozycji po przebyciu danego dystansu (w metrach)
     * Plik: LocationTrackerProvider.java
     */
    // TODO: odkomentować po testach
//     public static final int MIN_DISTANCE_CHANGE_M = 10;
    // TODO: usunąc po testach
    public static final int MIN_DISTANCE_CHANGE_M = 0;

    /**
     * Minimalny czas pomiędzy odczytami kolejnych pozycji (w milisekundach)
     * Plik: LocationTrackerProvider.java
     */
    // TODO: odkomentować po testach
//    public static final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 60;
    // TODO: usunąc po testach
    public static final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 15;

    /**
     * Czas między kolejnymi próbami wysłania wiadomości (w milisekundach)
     * Plik: Sender.java
     */
    public static final int TRY_SEND_INTERVAL_MS = 1000 * 15;

    /**
     * Czas między kolejnymi próbami wysłania wiadomości przez SML (w milisekundach)
     * Plik: Sender.java
     */
    public static final long WAIT_BEFORE_TRY_SEND_VIA_SMS_MS = 1000L * 60L * 60L * 24L * 2L; // 2 days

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
     * Kod żądania RODO
     */
    public static final int RODO_AGREEMENT_REQUEST_CODE = 1000;

    /**
     * Kod odpowiedzi RODO
     */
    public static final String RODO_RESPONSE = "rodo_response";

    /**
     * Kod żądania uprawnień
     */
    public static final int PERMISSIONS_REQUEST_CODE = 12345;

//    /**
//     * Interwał zapisywania kolejnej lokalizacji geograficznej
//     * Plik: LocationReadSave_receiver.java
//     */
//    public static final int MS_BETWEEN_LOCATION_SAVE = 2000;
//
//    /**
//     * Interwał między próbami wysłania pozycji przez HTTP (w minutach)
//     * Plik: LocationSend_service.java
//     */
//    public static final int MIN_LOCS_SENDING_TRY_HTTP_INTERVAL = 5;
//
//    /**
//     * Oczekiwanie na połączenie HTTP przez podany czas (w minutach),
//     * w przeciwnym wypadku, wysłanie pozycji przez SMS
//     * Plik: LocationSend_service.java
//     */
//    public static final int MIN_LOCS_SENDING_WAIT_FOR_HTTP =  30;
//
//    /**
//     * Powtarzanie wywołania metody w sekundach
//     * Plik: LocationReadSave_service.java
//     */
//    public static final int REPEAT_TIME_S = 1;
//
//    /**
//     * Opóźnienie wywołania metody w sekundach
//     * Plik: LocationReadSave_service.java
//     */
//    public static final int DELAY_S = 1;
//
//    /**
//     * Opóźnienie wywołania metody (w sekundach)
//     * Plik: LocationSend_service.java
//     */
//    public static final int INITIAL_DELAY_S = 1;
//
//    /**
//     * Powtarzanie wywołania metody (w sekundach)
//     * Plik: LocationSend_service.java
//     */
//    public static final int LOCS_SENDING_INTERVAL_S = 10;

}
