package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import smartloc.truckphone.globals.configuration.Config;

public class InstrTestConfig extends Config {

    // Do NOT go below 200 ms - timer granularity is not small enough and estimated time
    // of new TimerTask() is not precise enough, and Timer, TimerTask creation, runAllTasks() - all take
    // too big part of shorter UNIT - tests may fail not because code is bad but because with
    // such short UNIT time margins get mixed.

    // TU PRZERWAŁEM - possibly UNIT/intervals - too long for LocationManager, who only can
    // send new location every secone
//    private static final long UNIT = 4100;
    private static final long UNIT = 200;

    public static final long UNIT_1 = UNIT;
    public static final long UNIT_2 = UNIT * 2;
    public static final long UNIT_3 = UNIT * 3;
    public static final long UNIT_4 = UNIT * 4;
    public static final long UNIT_5 = UNIT * 5;

    public InstrTestConfig() {
//        fakeConfigPrep();
//        assert INTERVAL_BASE == UNIT;
//        assert INTERVAL_MARGIN == UNIT / 8;
//        assert DELAY_INSTANT_RUN_ONCE == UNIT / 4;

        INTERVAL_BASE = UNIT;
        INTERVAL_MARGIN = UNIT / 8;
        DELAY_INSTANT_RUN_ONCE = UNIT / 4;

        INTERVAL_TRACKING_IMMEDIATE = UNIT;
        INTERVAL_TRACKING_FAST = UNIT_2;
        INTERVAL_TRACKING_SLOW = UNIT_4;

        INTERVAL_SLOW_DOWN_TRACKING = UNIT_5 * 2;
        INTERVAL_TIMEOUT_WAIT_FOR_LOCATION = UNIT_5 * 2;
        MAX_AGE_LAST_LOC = UNIT_5 * 2;

        MIN_DISTANCE_CHANGE_M = 0;
    }

//    public void fakeConfigPrep() {
//        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_BASE", UNIT);
//        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_MARGIN", UNIT / 8);
//        InstrTestUtils.updateFinalField(this, 1, "DELAY_INSTANT_RUN_ONCE", UNIT / 4);
//
//        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_TRACKING_IMMEDIATE", UNIT);
//        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_TRACKING_FAST", UNIT_2);
//        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_TRACKING_SLOW", UNIT_5);
//
////        InstrTestUtils.updateFinalField(this, 1, "TASK_INTERVAL_MAX_EXTENSION", 0.3);
////        Whitebox.setInternalState(this, "INTERVAL_MARGIN", UNIT);
////        Whitebox.setInternalState(this, "DELAY_INSTANT_RUN_ONCE", UNIT);
//    }
}
