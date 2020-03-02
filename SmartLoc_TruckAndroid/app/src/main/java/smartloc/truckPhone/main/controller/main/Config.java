package smartloc.truckPhone.main.controller.main;


//==================================================================================================

/**
 * Klasa konfiguracyjna aplikacji Smartloc
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 19-10-2017
 */
public class Config {


    // CONSTRUCTOR
    //==============================================================================================

    /**
     * Bezparametrowy, prywatny konstruktor, który ma zabezpieczyć przed utworzeniem
     * instancji danej klasy.
     */
    private Config() {
    }


    // APP'S PARAMS
    //==============================================================================================
    public static final String MAIN_TAG = "SMARTLOC";


    // SERVER ADDRESS
    // ........................................................................
    /**
     * Adres IP serwera
     */
//    public static final String SERVER_IP_WEB = "31.179.162.230";
    public static final String SERVER_IP_WEB = "smartloc.pl";
    public static final String SERVER_IP_EMULATOR = "10.0.2.2";
    public static final String SERVER_IP_LAN_LR = "192.168.0.18";
    public static final String SERVER_IP_LAN_OFFICE = "192.168.2.254";

    /**
     * Adres serwera
     */
//    public static final String SERVER_URL = "https://" + Config.SERVER_IP_WEB + "/php/msg_phone/phone_http.php";
    public static final String SERVER_URL = "https://***/php/msg_phone/phone_http.php";

    /**
     * Numer telefonu serwera
     */
    public static final String SERVER_PHONE = "123456789";


    // TRACKING PARAMS
    // ........................................................................
    /**
     * Uaktualnienie pozycji po przebyciu danego dystansu (w metrach)
     */
    // TODO: odkomentować po testach
    public static final int MIN_DISTANCE_CHANGE_M = 10;
    // TODO: usunąc po testach
//    public static final int MIN_DISTANCE_CHANGE_M = 0;


    // TIME INTERVALS FOR UPDATE OF EVERYTHING
    // ........................................................................
    /**
     * Seconds between location reads by Location Provider
     */
    public static final int INSTANT_RUN_ONCE_INTERVAL = 1;    // runs once TaskRunner's timeNextRun-expired tasks
    public static final int TRACKING_FAST_INTERVAL = 1;     // immediate location read - e.g. event_report
    public static final int TRACKING_MEDIUM_INTERVAL = 60;  // e.g. geofencing
    public static final int TRACKING_SLOW_INTERVAL = 900;   // default - location save


    // MAIN_TASK_RUNNER INTERVALS
    // ........................................................................
    public static final int CHECK_REQUIREMENTS_INTERVAL = 60;
    public static final int SLOW_DOWN_CHECK_REQS_INTERVAL = 120;

    public static final int CHECK_SERVER_INTERVAL = 60;
    public static final int AUTHENTICATION_INTERVAL = 5;

    public static final int CHECK_TRACKING_INTERVAL = 60;
    public static final int START_STOP_TRACKING_INTERVAL = 60;
    public static final int CHECK_LOCATING_RESTORED = 15;
    public static final int AUTOSTART_TRACKING_INTERVAL = 60;
    public static final int SLOW_DOWN_TRACKING_INTERVAL = 60;

    public static final int TRY_SEND_NOW_INTERVAL = 60;
    public static final int TRY_SEND_ROUTE_VIA_NETWORK_INTERVAL = 3600;
    public static final int CHECK_OLD_PACKETS_INTERVAL = 3600;
    public static final int SEND_OLD_PACKETS_NOW_INTERVAL = 600;

    public static final int REMINDER_INTERVAL = 3600;
    public static final int DELETE_OLD_MSGS_INTERVAL = 3600;


    // MISC
    // ........................................................................
    public static final long TRACK_FAST_MAX_DURATION = 3600;
    public static final long TRACK_DELAY_WHEN_MUST_CHECK = 4 * 3600;
    public static final long TRACK_WAIT_FOR_FRESH_LOC_MAX_DURATION = 5 * 3600;

    // TODO properly define 19:00 hrs time for TIME_DEL_OLD_MSGS
    //public static final LocalDateTime TIME_DEL_OLD_MSGS		= 19:00 hrs;

    public static final int INTERV_CHECK_REQS_NORM = 60;
    public static final int INTERV_CHECK_REQS_FAST = 100;  // milliseconds!
    public static final int TIME_SLOW_DOWN_CHECK_REQS = 120;

    public static final int MAX_AGE_LAST_LOC = 5 * 60;


    /**
     * Częstotliwość wywoływania Main.triggerUpdateOfEverything()
     * Ta metoda wywołuje update() na wszystkich obiektach cyklicznie wykonujących jakieś
     * procedury - żądanie hasła, odczyt pozycji, wysłanie pakietów, itd.
     */
    public static final int UPDATE_INTERVAL_MS = 100;

    /**
     * Czas między kolejnymi próbami wysłania wiadomości (w milisekundach)
     */
    // TODO: przestawić po testach na wersję produkcyjną
//    public static final int TRY_SEND_INTERVAL_MS = 1000 * 60;
    public static final int TRY_SEND_INTERVAL_MS = 1000 * 15;

    /**
     * Minimalny czas pomiędzy odczytami kolejnych pozycji (w milisekundach)
     */
    // TODO: przestawić po testach na wersję produkcyjną
//    public static final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 60 * 10;    // 10 min
//    public static final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 5;
    public static final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 30;

    /**
     * Max time for which last location is still regarded valid. After it passess
     * without fresh location read LocationProvider.hasLocation() will return false.
     * Rationale: for truck driving at 85 km/h 20 min results in location changed by approx. 30km,
     * what we assume here as the biggest acceptable error in truck position for forwarder.
     * At the same time we try to keep location reads as infrequent as possible - like only every 10 min,
     * to keep phone messages transferring locations to server as short as possible.
     */
    // TODO: przestawić po testach na wersję produkcyjną
    public static final int MAX_WAIT_FOR_NEW_LOCATION_MS = 1000 * 60 * 20;
//    public static final int MAX_WAIT_FOR_NEW_LOCATION_MS = LOCATION_READSAVE_INTERVAL_MS * 2;

    /**
     * Czas między kolejnymi próbami wysłania wiadomości przez SML (w milisekundach)
     */
    public static final long WAIT_BEFORE_TRY_SEND_VIA_SMS_MS = 1000L * 60L * 60L * 24L * 1L; // 1 day

    /**
     * Interwał żądania nowego hasła od serwera, wywoływanego dopóki nie otrzymamy hasła
     */
    public static final int CHECK_PASSWORD_INTERVAL_MS = 1000;


    // MESSAGE TO SERVER KEYS
    // ........................................................................
    /**
     * Klucz stosowany do oznaczania COMPOSITE_PACKET
     */
    public static final String COMPOSITE_PACKET_KEY = "w";

    /**
     * Klucz stosowany do oznaczenia hasła
     */
    public static final String PASSWORD_KEY = "p";

    /**
     * Klucz stosowany do oznaczania numeru telefonu
     */
    public static final String PHONE_NUMBER_KEY = "t";


    // REQUEST CODES
    // ........................................................................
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
}
