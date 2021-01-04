package smartloc.globals.components.taskRunner.testImplementation;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

import smartloc.globals.configuration.Config;

public class FakeConfig extends Config {

    // source:  https://stackoverflow.com/questions/11498585/how-to-suspend-a-java-thread-for-a-small-period-of-time-like-100-nanoseconds
    // The granularity of sleeps is generally bound by the thread scheduler's interrupt period.
    // In Linux, this interrupt period is generally 1ms in recent kernels.
    // In Windows, the scheduler's interrupt period is normally around 10 or 15 milliseconds
    // Here experimentally established minimum: 50 ms
    private final long UNIT = 50;

    public final long UNIT_1_INTERVAL = UNIT * 1;
    public final long UNIT_2_INTERVAL = UNIT * 2;
    public final long UNIT_3_INTERVAL = UNIT * 3;
    public final long UNIT_4_INTERVAL = UNIT * 4;

    public FakeConfig() {
        setFinalLong("INTERVAL_MARGIN", UNIT);
        setFinalLong("INTERVAL_INSTANT_RUN_ONCE", UNIT * 2);
    }

    private void setFinalLong(@NotNull String fieldName, long value) {
        try {
            final Field field = Config.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.setLong(this, value);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }
}
