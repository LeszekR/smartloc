package smartloc.globals.components.taskRunner.testImplementation;

import smartloc.globals.configuration.Config;

public class FakeConfig extends Config {

    private static final long UNIT = 10;

    public static final long UNIT_1 = UNIT * 1;
    public static final long UNIT_2 = UNIT * 2;
    public static final long UNIT_3 = UNIT * 3;
    public static final long UNIT_4 = UNIT * 4;

//    public static Config getFakeConfig() {
//        Config config = new Config();
//        TestUtils.setFinalLong(config, "INTERVAL_MARGIN", UNIT_1);
//        return config;
//    }

    public FakeConfig() {
        INTERVAL_MARGIN = UNIT;
        INTERVAL_INSTANT_RUN_ONCE = UNIT * 2;
//        TestUtils.setFinalLong(this, "INTERVAL_MARGIN", UNIT);
//        TestUtils.setFinalLong(this, "INTERVAL_INSTANT_RUN_ONCE", UNIT * 2);
    }
}
