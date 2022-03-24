package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import smartloc.truckphone.globals.configuration.Config;

public class InstrTestConfig extends Config {

    // Do NOT go below 600 ms - timer granularity is not small enough and estimated time
    // of new TimerTask() is not precise enough, and Timer, TimerTask creation, runAllTasks() - all
    // take too big part of shorter UNIT - tests may fail not because code is bad but because withSimple
    // such short UNIT time margins get mixed.
    // The smallest interval - 600 - in come tests will be still divided - hence it has to be big
    // enough for its part not to go below 200 ms
    private static final long UNIT_1 = 600;

    public static final long UNIT_2 = UNIT_1 * 2;
    public static final long UNIT_3 = UNIT_1 * 3;
    public static final long UNIT_4 = UNIT_1 * 4;
    public static final long UNIT_5 = UNIT_1 * 5;

    public InstrTestConfig() {
        INTERVAL_MARGIN = UNIT_1 / 4  ;
        INTERVAL_FAILED_TASK_COMMON = UNIT_1;
        DELAY_INSTANT_RUN_ONCE = UNIT_1 / 4;

        // ...........................................................
        INTERVAL_CHECK_REQUIREMENTS_NORMAL = UNIT_3;    // ONE_MINUTE
        INTERVAL_CHECK_REQUIREMENTS_FAST = UNIT_1 / 2;    // ONE_SECOND / 2
        INTERVAL_SLOW_DOWN_CHECK_REQS = UNIT_3 * 2;    // ONE_MINUTE * 2
        INTERVAL_CHECK_SERVER = UNIT_3;    // ONE_MINUTE
        INTERVAL_CHECK_TRACKING = UNIT_3;    // ONE_MINUTE
        INTERVAL_AUTHENTICATION = UNIT_1 * 5;    // ONE_SECOND * 5

        INTERVAL_TRY_SEND_NOW = UNIT_3;    // ONE_MINUTE
        INTERVAL_TRY_START_TRACKING = UNIT_3;    // ONE_MINUTE
        INTERVAL_AUTOSTART_TRACKING = UNIT_3;    // ONE_MINUTE
        INTERVAL_TRY_SEND_ROUTE_VIA_NETWORK = UNIT_5 * 4;    // ONE_HOUR * 6;
        INTERVAL_CHECK_OLD_PACKETS = UNIT_5;    //  ONE_HOUR;
        INTERVAL_SEND_OLD_PACKETS_NOW = UNIT_3 * 10;    // ONE_MINUTE * 10

        INTERVAL_REMINDER = UNIT_5;    //  ONE_HOUR;
        INTERVAL_DELETE_OLD_MSGS = UNIT_5;    //  ONE_HOUR;

        // ...........................................................
        INTERVAL_RELEASE_PACKETS_WITH_LOCATION = UNIT_1;
        INTERVAL_TRACKING_FAST = UNIT_2;
        INTERVAL_TRACKING_SLOW = UNIT_4;

        MIN_INTERVAL_LOCATION_MANAGER = UNIT_1;
        TIMEOUT_SLOW_DOWN_TRACKING = UNIT_2 * 10 * 1000;  // THIS MUST BE IN SECONDS!

//        // Added 0.5 to avoid racing conditions in tests and have it determined which will run
//        // sooner between:
//        // - LocTracker.releaseWaitingPacketsTaskCallback()
//        // - MainLoop.releaseLocationPacketsOnTimeout()
//        TIMEOUT_RELEASE_LOCATION_PACKETS_ON_TIMEOUT = (long) ((N_REPS_ADJUST_LOC_ACCURACY + 0.5) * INTERVAL_RELEASE_PACKETS_WITH_LOCATION);

        INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION = UNIT_3;
        TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION = INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION * 4;

        MAX_AGE_LAST_LOC = INTERVAL_TRACKING_SLOW + UNIT_1;
        MIN_DISTANCE_CHANGE_M = 0;
    }
}
