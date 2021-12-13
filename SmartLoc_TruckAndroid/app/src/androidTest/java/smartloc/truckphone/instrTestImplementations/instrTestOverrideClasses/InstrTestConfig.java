package smartloc.truckphone.instrTestImplementations.instrTestOverrideClasses;

import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.unitTestTools.InstrTestUtils;

public class InstrTestConfig extends Config {

    // Do NOT go below 200 ms - timer granularity is not small enough and estimated time
    // of new TimerTask() is not precise enough, and Timer, TimerTask creation, runAllTasks() - all take
    // too big part of shorter UNIT - tests may fail not because code is bad but because with
    // such short UNIT time margins get mixed.
    private static final long UNIT = 200;

    public static final long UNIT_1 = UNIT;
    public static final long UNIT_2 = UNIT * 2;
    public static final long UNIT_3 = UNIT * 3;
    public static final long UNIT_4 = UNIT * 4;
    public static final long UNIT_5 = UNIT * 5;

//    public final long INTERVAL_MARGIN = UNIT / 2;                       // milliseconds

//    public static Config getFakeConfig() {
//        Config config = new Config();
//        InstrTestUtils.updateFinalField(config, "INTERVAL_MARGIN", UNIT_1);
//        return config;
//    }

    public InstrTestConfig() {
        fakeConfigPrep();
        assert INTERVAL_MARGIN == UNIT / 8;
        assert INTERVAL_BASE == UNIT;
        assert DELAY_INSTANT_RUN_ONCE == UNIT / 4;

//        assert INTERVAL_TRACKING_IMMEDIATE == UNIT;
//        assert INTERVAL_TRACKING_FAST == UNIT_2;
//        assert INTERVAL_TRACKING_SLOW == UNIT_5;

        //        INTERVAL_MARGIN = UNIT;
//        DELAY_INSTANT_RUN_ONCE = UNIT * 2;
//        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_MARGIN", UNIT);
//        InstrTestUtils.updateFinalField(this, 1, "DELAY_INSTANT_RUN_ONCE", UNIT * 2);
//
//        final String tx = "FakeConfig constructor INTERVAL_MARGIN: " + INTERVAL_MARGIN;
//        System.out.println(tx);
//        assert INTERVAL_MARGIN == UNIT;
    }

    public void fakeConfigPrep() {
        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_BASE", UNIT);
        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_MARGIN", UNIT / 8);
        InstrTestUtils.updateFinalField(this, 1, "DELAY_INSTANT_RUN_ONCE", UNIT / 4);

        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_TRACKING_IMMEDIATE", UNIT);
        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_TRACKING_FAST", UNIT_2);
        InstrTestUtils.updateFinalField(this, 1, "INTERVAL_TRACKING_SLOW", UNIT_5);

//        InstrTestUtils.updateFinalField(this, 1, "TASK_INTERVAL_MAX_EXTENSION", 0.3);
//        Whitebox.setInternalState(this, "INTERVAL_MARGIN", UNIT);
//        Whitebox.setInternalState(this, "DELAY_INSTANT_RUN_ONCE", UNIT);
    }
}
