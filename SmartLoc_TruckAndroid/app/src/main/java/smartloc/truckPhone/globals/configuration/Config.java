package smartloc.truckPhone.globals.configuration;

import javax.inject.Inject;
import javax.inject.Singleton;


//==================================================================================================
/**
 * Klasa konfiguracyjna aplikacji Smartloc.
 * <br></be><br>All constants here are non-static to make it mockable for tests.
 * @author Dominik Kreński
 * @version 1.0
 * @since 19-10-2017
 */
@Singleton
public class Config {


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public Config() {}


    // SERVER ADDRESS
    // ........................................................................
    /**
     * Adres IP serwera
     */
//    public final String SERVER_IP_WEB = "31.179.162.230";
    public final String SERVER_IP_WEB = "smartloc.pl";
    public final String SERVER_IP_EMULATOR = "10.0.2.2";
    public final String SERVER_IP_LAN_LR = "192.168.0.18";
    public final String SERVER_IP_LAN_OFFICE = "192.168.2.254";

    /**
     * Adres serwera
     */
//    public final String SERVER_URL = "https://" + Config.SERVER_IP_WEB + "/php/msg_phone/phone_http.php";
    public final String SERVER_URL = "https://***/php/msg_phone/phone_http.php";

    /**
     * Numer telefonu serwera
     */
    public final String SERVER_PHONE = "123456789";


    // TRACKING PARAMS
    // ........................................................................
    /**
     * Uaktualnienie pozycji po przebyciu danego dystansu (w metrach)
     */
    // TODO: odkomentować po testach
    public final int MIN_DISTANCE_CHANGE_M = 10;
    // TODO: usunąc po testach
//    public final int MIN_DISTANCE_CHANGE_M = 0;


    // TIME INTERVALS FOR UPDATE OF EVERYTHING
    // ........................................................................
    /**
     * Seconds between location reads by Location Provider
     */
    public final int INSTANT_RUN_ONCE_INTERVAL = 1;    // runs once TaskRunner's timeNextRun-expired tasks
    public final int TRACKING_IMMEDIATE_INTERVAL = 1;     // immediate location read - e.g. event_report
    public final int TRACKING_FAST_INTERVAL = 60;  // e.g. geofencing
    public final int TRACKING_SLOW_INTERVAL = 900;   // default - location save


    // MAIN_TASK_RUNNER INTERVALS
    // ........................................................................
    public final int CHECK_REQUIREMENTS_INTERVAL = 60;
    public final int SLOW_DOWN_CHECK_REQS_INTERVAL = 120;

    public final int CHECK_SERVER_INTERVAL = 60;
    public final int AUTHENTICATION_INTERVAL = 5;

    public final int CHECK_TRACKING_INTERVAL = 60;
    public final int TRY_START_TRACKING_INTERVAL = 60;
    public final int CHECK_LOCATING_RESTORED = 15;
    public final int AUTOSTART_TRACKING_INTERVAL = 60;
    public final int SLOW_DOWN_TRACKING_INTERVAL = 60;

    public final int TRY_SEND_NOW_INTERVAL = 60;
    public final int TRY_SEND_ROUTE_VIA_NETWORK_INTERVAL = 3600;
    public final int CHECK_OLD_PACKETS_INTERVAL = 3600;
    public final int SEND_OLD_PACKETS_NOW_INTERVAL = 600;

    public final int REMINDER_INTERVAL = 3600;
    public final int DELETE_OLD_MSGS_INTERVAL = 3600;


    // MISC
    // ........................................................................
    public final long TRACK_FAST_MAX_DURATION = 3600;
    public final long TRACK_DELAY_WHEN_MUST_CHECK = 4 * 3600;
    public final long TRACK_WAIT_FOR_FRESH_LOC_MAX_DURATION = 5 * 3600;

    // TODO properly define 19:00 hrs time for TIME_DEL_OLD_MSGS
    //public final LocalDateTime TIME_DEL_OLD_MSGS		= 19:00 hrs;

    public final int INTERV_CHECK_REQS_NORM = 60;
    public final int INTERV_CHECK_REQS_FAST = 100;  // milliseconds!
    public final int TIME_SLOW_DOWN_CHECK_REQS = 120;

    public final int MAX_AGE_LAST_LOC = 5 * 60;


    /**
     * Częstotliwość wywoływania Main.triggerUpdateOfEverything()
     * Ta metoda wywołuje update() na wszystkich obiektach cyklicznie wykonujących jakieś
     * procedury - żądanie hasła, odczyt pozycji, wysłanie pakietów, itd.
     */
    public final int UPDATE_INTERVAL_MS = 100;

    /**
     * Czas między kolejnymi próbami wysłania wiadomości (w milisekundach)
     */
    // TODO: przestawić po testach na wersję produkcyjną
//    public final int TRY_SEND_INTERVAL_MS = 1000 * 60;
    public final int TRY_SEND_INTERVAL_MS = 1000 * 15;

    /**
     * Minimalny czas pomiędzy odczytami kolejnych pozycji (w milisekundach)
     */
    // TODO: przestawić po testach na wersję produkcyjną
//    public final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 60 * 10;    // 10 min
//    public final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 5;
    public final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 30;

    /**
     * Max time for which last location is still regarded valid. After it passess
     * without fresh location read LocationProvider.hasLocation() will return false.
     * Rationale: for truck driving at 85 km/h 20 min results in location changed by approx. 30km,
     * what we assume here as the biggest acceptable error in truck position for forwarder.
     * At the same time we try to keep location reads as infrequent as possible - like only every 10 min,
     * to keep phone messages transferring locations to server as short as possible.
     */
    // TODO: przestawić po testach na wersję produkcyjną
    public final int MAX_WAIT_FOR_NEW_LOCATION_MS = 1000 * 60 * 20;
//    public final int MAX_WAIT_FOR_NEW_LOCATION_MS = LOCATION_READSAVE_INTERVAL_MS * 2;

    /**
     * Czas między kolejnymi próbami wysłania wiadomości przez SML (w milisekundach)
     */
    public final long WAIT_BEFORE_TRY_SEND_VIA_SMS_MS = 1000L * 60L * 60L * 24L * 1L; // 1 day

    /**
     * Interwał żądania nowego hasła od serwera, wywoływanego dopóki nie otrzymamy hasła
     */
    public final int CHECK_PASSWORD_INTERVAL_MS = 1000;
}
