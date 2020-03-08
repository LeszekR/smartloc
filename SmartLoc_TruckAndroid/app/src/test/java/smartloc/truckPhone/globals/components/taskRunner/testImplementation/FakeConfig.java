package smartloc.truckPhone.globals.components.taskRunner.testImplementation;

import smartloc.truckPhone.globals.configuration.Config;

public class FakeConfig extends Config {
    
    private final long UNIT = 10;

    public final long UNIT_1_INTERVAL = UNIT * 1;
    public final long UNIT_2_INTERVAL = UNIT * 2;
    public final long UNIT_3_INTERVAL = UNIT * 3;
    public final long UNIT_4_INTERVAL = UNIT * 4;

    public final long INTERVAL_MARGIN = UNIT;
    public final long INTERVAL_INSTANT_RUN_ONCE = UNIT * 2;
}
