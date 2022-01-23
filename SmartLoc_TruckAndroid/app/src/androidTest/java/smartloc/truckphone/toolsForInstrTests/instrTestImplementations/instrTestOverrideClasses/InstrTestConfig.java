package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import smartloc.truckphone.globals.configuration.Config;

public class InstrTestConfig extends Config {

    // Do NOT go below 200 ms - timer granularity is not small enough and estimated time
    // of new TimerTask() is not precise enough, and Timer, TimerTask creation, runAllTasks() - all
    // take too big part of shorter UNIT - tests may fail not because code is bad but because withSimple
    // such short UNIT time margins get mixed.
    private static final long UNIT_1 = 200;

    public static final long UNIT_2 = UNIT_1 * 2;
    public static final long UNIT_3 = UNIT_1 * 3;
    public static final long UNIT_4 = UNIT_1 * 4;
    public static final long UNIT_5 = UNIT_1 * 5;

    public InstrTestConfig() {
        INTERVAL_MARGIN = UNIT_1 / 4  ;
        INTERVAL_FAILED_TASK_COMMON = UNIT_1;
        DELAY_INSTANT_RUN_ONCE = UNIT_1 / 4;

        INTERVAL_RELEASE_PACKETS_WITH_LOCATION = UNIT_1;
        INTERVAL_TRACKING_FAST = UNIT_2;
        INTERVAL_TRACKING_SLOW = UNIT_4;

        MIN_INTERVAL_LOCATION_MANAGER = UNIT_1;
        TIMEOUT_SLOW_DOWN_TRACKING = UNIT_2 * 10 * 1000;  // THIS MUST BE IN SECONDS!
        TIMEOUT_RELEASE_LOCATION_PACKETS_WAITING_ACCURACY = N_REPS_ADJUST_LOC_ACCURACY * INTERVAL_RELEASE_PACKETS_WITH_LOCATION;

        INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION = UNIT_3;
        TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION = INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION * 4;

        MAX_AGE_LAST_LOC = INTERVAL_TRACKING_SLOW + UNIT_1;
        MIN_DISTANCE_CHANGE_M = 0;
    }
}
