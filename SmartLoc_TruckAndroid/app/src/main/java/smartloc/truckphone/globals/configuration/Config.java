package smartloc.truckphone.globals.configuration;

import javax.inject.Singleton;

import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.globals.components.taskRunner.TaskRunner;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;


/**
 * Klasa konfiguracyjna aplikacji Smartloc.
 * <br></be><br>All constants here are non-static to make it mockable for tests.
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 19-10-2017
 */
@Singleton
public class Config {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    public Config() {
        if (INTERVAL_TRACKING_FAST < 1000)
            throw MException.get(EProdException.TRACKING_TOO_FAST, TAG);
    }


    // SERVER ADDRESS
    // ........................................................................
//    public final String SERVER_IP_WEB = "31.179.162.230";
    public final String SERVER_IP_WEB = "smartloc.truckphone.pl";
    public final String SERVER_IP_EMULATOR = "10.0.2.2";
    public final String SERVER_IP_LAN_LR = "192.168.0.18";
    public final String SERVER_IP_LAN_OFFICE = "192.168.2.254";

    //    public final String SERVER_URL = "https://" + Config.SERVER_IP_WEB + "/php/msg_phone/phone_http.php";
    public final String SERVER_URL = "https://***/php/msg_phone/phone_http.php";

    public final String SERVER_PHONE = "123456789";


    public final long ONE_SECOND = 1000;
    public final long ONE_MINUTE = ONE_SECOND * 60;
    public final long ONE_HOUR = ONE_MINUTE * 60;
    public final long ONE_DAY = ONE_HOUR * 24;


    // TASK RUNNER
    // ........................................................................
    // DO NOT MAKE FINAL - until TestUtils.updateFinalField() starts working properly - or it will be impossible to mock for tests
    // TODO 9: remove INTERVAL_MARGIN here and in tests - it has been excluded from app logic
    public /*static final*/ long INTERVAL_MARGIN = ONE_SECOND / 5;                       // milliseconds
    public /*static final*/ long DELAY_INSTANT_RUN_ONCE = ONE_SECOND;     // runs once all TaskRunner's timeNextRun-expired tasks
//    public final double TASK_INTERVAL_MAX_EXTENSION = 0.10; //1.10;

    // MAIN_TASK_RUNNER INTERVALS
    // ........................................................................
    public /*final*/ long INTERVAL_FAILED_TASK_COMMON = ONE_MINUTE;
    public /*final*/ long INTERVAL_CHECK_REQUIREMENTS_NORMAL = ONE_MINUTE;
    public /*final*/ long INTERVAL_CHECK_REQUIREMENTS_FAST = ONE_SECOND / 2;
    public /*final*/ long INTERVAL_SLOW_DOWN_CHECK_REQS = ONE_MINUTE * 2;

    public /*final*/ long INTERVAL_CHECK_SERVER = ONE_MINUTE;
    public /*final*/ long INTERVAL_CHECK_TRACKING = ONE_MINUTE;
    public /*final*/ long INTERVAL_AUTHENTICATION = ONE_SECOND * 5;

    public /*final*/ long INTERVAL_TRY_SEND_NOW = ONE_MINUTE;
    public /*final*/ long INTERVAL_TRY_START_TRACKING = ONE_MINUTE;
    public /*final*/ long INTERVAL_AUTOSTART_TRACKING = ONE_MINUTE;
    public /*final*/ long INTERVAL_TRY_SEND_ROUTE_VIA_NETWORK = ONE_HOUR * 6;
    public /*final*/ long INTERVAL_CHECK_OLD_PACKETS = ONE_HOUR;
    public /*final*/ long INTERVAL_SEND_OLD_PACKETS_NOW = ONE_MINUTE * 10;

    public /*final*/ long INTERVAL_REMINDER = ONE_HOUR;
    public /*final*/ long INTERVAL_DELETE_OLD_MSGS = ONE_HOUR;

    // TODO 9: properly define 19:00 hrs time for TIME_DEL_OLD_MSGS
    //public final LocalDateTime TIME_DEL_OLD_MSGS		= 19:00 hrs;


    // ORDERS
    // ........................................................................
    public final long ORDER_TRACKING_LOADING_ADVANCE = ONE_DAY;


    // TRACKING
    // ........................................................................
    public /*final*/ long MIN_INTERVAL_LOCATION_MANAGER = ONE_SECOND;           // e.g. geofencing
    public /*final*/ long INTERVAL_TRACKING_FAST = ONE_MINUTE;                  // e.g. geofencing
    public /*final*/ long INTERVAL_TRACKING_SLOW = ONE_MINUTE * 15;             // default - location save
    public /*final*/ long INTERVAL_RELEASE_PACKETS_WITH_LOCATION = ONE_SECOND;

    public /*final*/ long INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION = ONE_SECOND * 5;
    public /*final*/ long TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION = ONE_MINUTE;

    /** To try several times for the location to reach desired accuracy - it is adjusted
     * with each consecutive location read by the phone */
    public final int N_REPS_ADJUST_LOC_ACCURACY = 5;

    public /*final*/ long TIMEOUT_SLOW_DOWN_TRACKING = ONE_MINUTE;

    //    public /*final*/ long TIMEOUT_RELEASE_LOCATION_PACKETS_ON_TIMEOUT = N_REPS_ADJUST_LOC_ACCURACY * INTERVAL_RELEASE_PACKETS_WITH_LOCATION; // see comment in MainLoop where we create task RELEASE_LOCATION_PACKETS_ON_TIMEOUT
    /** We want {@link MainLoop} task <tt>MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT</tt> to always
     * wait for {@link LocTracker} to try N_REPS_ADJUST_LOC_ACCURACY times to get good location for
     * waiting packets. Since {@link TaskRunner} can shorten interval of its tasks when its current
     * when its current <tt>interval</tt> is longer we use limited reps task instead of simple
     * timeout here. See code comment in <tt>MainLoop.createTasks()</tt> where task
     * MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT is added to <tt>MainLoop.tasks</tt>.
     * The task will run twice as fast as <tt>LocTracker</tt> trying to get new location for the
     * packets and run its last rep just after <tt>LocTracker</tt> finished trying. */
    public /*final*/ long INTERVAL_RELEASE_LOCATION_PACKETS_ON_TIMEOUT = INTERVAL_RELEASE_PACKETS_WITH_LOCATION / 2; // see comment in MainLoop where we create task RELEASE_LOCATION_PACKETS_ON_TIMEOUT
    public /*final*/ int N_REPS_RELEASE_LOCATION_PACKETS_ON_TIMEOUT = N_REPS_ADJUST_LOC_ACCURACY * 2 + 1;

    public /*final*/ long MAX_AGE_LAST_LOC = ONE_MINUTE * 5;
    public /*final*/ int MIN_DISTANCE_CHANGE_M = 10;
    public /*final*/ float MIN_LOCATION_ACCURACY = 40f;


    /**
     * Częstotliwość wywoływania Main.triggerUpdateOfEverything()
     * Ta metoda wywołuje update() na wszystkich obiektach cyklicznie wykonujących jakieś
     * procedury - żądanie hasła, odczyt pozycji, wysłanie pakietów, itd.
     */
    public final int UPDATE_INTERVAL_MS = 100;

    /**
     * Czas między kolejnymi próbami wysłania wiadomości (w milisekundach)
     */
    // TODO 9: usunąć lub przestawić po testach na wersję produkcyjną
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
    // TODO test-cleanup: przestawić po testach na wersję produkcyjną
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

    public final long SERVER_LOST_LONG_MS = 2 * ONE_HOUR;
}
