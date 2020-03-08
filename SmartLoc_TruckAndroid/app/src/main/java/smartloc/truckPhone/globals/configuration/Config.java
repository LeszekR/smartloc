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
//    public final String SERVER_IP_WEB = "31.179.162.230";
    public final String SERVER_IP_WEB = "smartloc.pl";
    public final String SERVER_IP_EMULATOR = "10.0.2.2";
    public final String SERVER_IP_LAN_LR = "192.168.0.18";
    public final String SERVER_IP_LAN_OFFICE = "192.168.2.254";

//    public final String SERVER_URL = "https://" + Config.SERVER_IP_WEB + "/php/msg_phone/phone_http.php";
    public final String SERVER_URL = "https://***/php/msg_phone/phone_http.php";

    public final String SERVER_PHONE = "123456789";



    // TASK RUNNER
    // ........................................................................
    public final long INTERVAL_MARGIN = 20;
    public final long INTERVAL_INSTANT_RUN_ONCE = 1000;    // runs once TaskRunner's timeNextRun-expired tasks


    // MAIN_TASK_RUNNER INTERVALS
    // ........................................................................
    public final long INTERVAL_CHECK_REQUIREMENTS = 60 * 1000;
    public final long INTERVAL_CHECK_REQUIREMENTS_FAST = 500;
    public final long INTERVAL_SLOW_DOWN_CHECK_REQS = 120 * 1000;

    public final long INTERVAL_CHECK_SERVER = 60 * 1000;
    public final long INTERVAL_AUTHENTICATION = 5 * 1000;

    public final long INTERVAL_CHECK_TRACKING = 60 * 1000;
    public final long INTERVAL_TRY_START_TRACKING = 60 * 1000;
    public final long INTERVAL_CHECK_LOCATING_RESTORED = 15 * 1000;
    public final long INTERVAL_AUTOSTART_TRACKING = 60 * 1000;
    public final long INTERVAL_SLOW_DOWN_TRACKING = 60 * 1000;

    public final long INTERVAL_TRY_SEND_NOW = 60 * 1000;
    public final long INTERVAL_TRY_SEND_ROUTE_VIA_NETWORK = 3600 * 1000;
    public final long INTERVAL_CHECK_OLD_PACKETS = 3600 * 1000;
    public final long INTERVAL_SEND_OLD_PACKETS_NOW = 600 * 1000;

    public final long INTERVAL_REMINDER = 3600 * 1000;
    public final long INTERVAL_DELETE_OLD_MSGS = 3600 * 1000;


    // TRACKING
    // ........................................................................
    public final long INTERVAL_TRACKING_IMMEDIATE = 2 * 1000;       // immediate location read - e.g. event_report
    public final long INTERVAL_TRACKING_FAST = 60 * 1000;           // e.g. geofencing
    public final long INTERVAL_TRACKING_SLOW = 900 * 1000;          // default - location save

    public final long TRACK_FAST_MAX_DURATION = 3600;               // 1 hr
    public final long TRACK_WAIT_FOR_FRESH_LOC_TIMEOUT = 5 * 60;    // 5 min
    public final long MAX_AGE_LAST_LOC = 5 * 60 * 1000;

    // TODO: odkomentować po testach
    public final int MIN_DISTANCE_CHANGE_M = 10;
    // TODO: usunąc po testach
//    public final int MIN_DISTANCE_CHANGE_M = 0;


    // TODO properly define 19:00 hrs time for TIME_DEL_OLD_MSGS
    //public final LocalDateTime TIME_DEL_OLD_MSGS		= 19:00 hrs;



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
