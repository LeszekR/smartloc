package smartloc.globals.components.taskRunner.testImplementation;

import smartloc.globals.configuration.Config;
import smartloc.unitTestTools.TestUtils;

public class FakeConfig extends Config {

    private static final long UNIT = 50;

    public static final long UNIT_1 = UNIT * 1;
    public static final long UNIT_2 = UNIT * 2;
    public static final long UNIT_3 = UNIT * 3;
    public static final long UNIT_4 = UNIT * 4;

    public final long INTERVAL_MARGIN = UNIT;                       // milliseconds

//    public static Config getFakeConfig() {
//        Config config = new Config();
//        TestUtils.updateFinalField(config, "INTERVAL_MARGIN", UNIT_1);
//        return config;
//    }

    public FakeConfig() {
        fakeConfigPrep();
        assert INTERVAL_MARGIN == FakeConfig.UNIT_1;
//        INTERVAL_MARGIN = UNIT;
//        DELAY_INSTANT_RUN_ONCE = UNIT * 2;
//        TestUtils.updateFinalField(this, 1, "INTERVAL_MARGIN", UNIT);
//        TestUtils.updateFinalField(this, 1, "DELAY_INSTANT_RUN_ONCE", UNIT * 2);
//
//        final String tx = "FakeConfig constructor INTERVAL_MARGIN: " + INTERVAL_MARGIN;
//        System.out.println(tx);
//        assert INTERVAL_MARGIN == UNIT;
    }

    public void fakeConfigPrep() {
        TestUtils.updateFinalField(this, 1, "INTERVAL_MARGIN", UNIT);
        TestUtils.updateFinalField(this, 1, "DELAY_INSTANT_RUN_ONCE", UNIT * 2);
//        Whitebox.setInternalState(this, "INTERVAL_MARGIN", UNIT);
//        Whitebox.setInternalState(this, "DELAY_INSTANT_RUN_ONCE", UNIT);
    }
}
