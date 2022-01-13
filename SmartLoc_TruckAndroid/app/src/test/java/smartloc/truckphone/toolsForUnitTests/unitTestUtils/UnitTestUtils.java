package smartloc.truckphone.toolsForUnitTests.unitTestUtils;

import android.app.Application;
import android.location.Location;
import android.location.LocationManager;
import android.os.SystemClock;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.powermock.api.mockito.PowerMockito;
import org.robolectric.Shadows;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Arrays;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;

import static org.mockito.Mockito.when;
import static smartloc.truckphone.globals.utils.UtilStatic.minVersion_JELLY_BEAN;
import static smartloc.truckphone.main.controller.requirements.Permissions.TEST_PERMISSIONS_ALL;
import static smartloc.truckphone.globals.utils.UtilStatic.isRobolectricTest;

public final class UnitTestUtils {


    @NotNull
    public static Location makeLocationGps(double lat, double lon, long time, @androidx.annotation.Nullable Float accuracy) {
        Location location = new Location(LocationManager.GPS_PROVIDER);
        location.setLatitude(lat);
        location.setLongitude(lon);
        location.setTime(time);
        if (accuracy != null)
            location.setAccuracy(accuracy);

//        location.setAltitude(0.0);
//        location.setSpeed(50.0f);
//        location.setBearing(0.0f);

        // https://stackoverflow.com/questions/29927799/settestproviderlocation-error-location-not-being-set-despite-all-parameters
        if (minVersion_JELLY_BEAN())
            location.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());

        return location;
    }

    @NotNull
    public static String locationToString(@androidx.annotation.Nullable Location location) {
        if (location == null)
            return "NULL LOCATION";

        String locString = location.getLatitude() + "-" + location.getLongitude() + " " + location.getTime();
        if (location.hasAccuracy())
            locString += " " + location.getAccuracy();
        return locString;
    }

    public static Location makeLocationGps(double lat, double lon, long time) {
        Location location = new Location(LocationManager.GPS_PROVIDER);
        location.setLatitude(lat);
        location.setLongitude(lon);
        location.setTime(time);
        location.setAccuracy(5.0f);
//        location.setAltitude(0.0);
//        location.setSpeed(50.0f);
//        location.setBearing(0.0f);

        // https://stackoverflow.com/questions/29927799/settestproviderlocation-error-location-not-being-set-despite-all-parameters
        if (minVersion_JELLY_BEAN())
            location.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());

        return location;
    }

    public static ProblemArr makeProblemArr(@androidx.annotation.Nullable EProblem... problems) {
        ProblemArr problemArr = new ProblemArr();
        if (problems != null)
            problemArr.addAll(Arrays.asList(problems));
        return problemArr;
    }

    /**
     * THIS DOES NOT WORK FOR FINAL FIELDS HERE - TESTED ON CONFIG - field.value remains unchanged
     * How to update final and static final fields
     * source:
     * <br><br>
     * sources:<br>http:*java-performance.info/updating-final-and-static-final-fields/
     * <br> https://stackoverflow.com/questions/30703149/mock-private-static-final-field-using-mockito-or-jmockit
     * <br><br>
     * (Should) change final field's value in object.
     *
     * @param object     Object whose <tt>final</tt> field is to be updated
     * @param superDepth how to set its value: <ul>
     *                   <li>if the field is defined directly in object: 0,
     *                   <li>if the field is defined in superclass - level of inheritance, where
     *                   1 means direct superclass, 2 means superclass of direct superclass, etc.
     *                   </ul>
     * @param fieldName  name of the field to be updated
     * @param value      new value for the field
     * @param <T>        class of object to be updated
     * @param <U>        class of field to be updated
     */
    public static <T, U> void updateFinalField(@NotNull T object, int superDepth, @NotNull String fieldName, U value) {
        try {
            final Field field = getSuperclass(object, superDepth).getDeclaredField(fieldName);
            field.setAccessible(true);
            if (!field.isAccessible())
                throw new RuntimeException(field.getName() + " => not accessible");

            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
            if (Modifier.isFinal(field.getModifiers()))
                throw new RuntimeException(field.getName() + " => still final");

            Object oldValue = null, newValue = null;
            if (value instanceof Long) {
                oldValue = field.getLong(object);
                field.setLong(object, (Long) value);
                newValue = field.getLong(object);
            } else if (value instanceof Double) {
                oldValue = field.getDouble(object);
                field.setDouble(object, (Double) value);
                newValue = field.getDouble(object);
            } else
                throw new RuntimeException("You must add case in updateFinalField() for value-type: " + value.getClass().getSimpleName());

            // TODO test-cleanup: remove after tests
            System.out.println(String.format(
                    "Class: %s, oldValue: %s, newValue: %s, field: %s",
                    object.getClass().getSimpleName(), oldValue.toString(), newValue.toString(), fieldName));

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (RuntimeException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static <T extends Class<?>, U> void updateStaticFinal(@NotNull T mClass, int superDepth, @NotNull String fieldName, U value) {
        try {
            final Field field = mClass.getDeclaredField(fieldName);
            field.setAccessible(true);
            if (!field.isAccessible())
                throw new RuntimeException(field.getName() + " => not accessible");

            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
            if (Modifier.isFinal(field.getModifiers()))
                throw new RuntimeException(field.getName() + " => still final");

            Object oldValue = null, newValue = null;
            if (value instanceof Long) {
                oldValue = field.getLong(mClass);
                field.set(null, value);
//                field.setLong(mClass, (Long) value);
                newValue = field.getLong(mClass);
            } else
                throw new RuntimeException("You must add case in updateFinalField() for value-type: " + value.getClass().getSimpleName());

            System.out.println(String.format(
                    "Class: %s, oldValue: %d, newValue: %d",
                    mClass.getClass().getSimpleName(), oldValue, newValue));

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (RuntimeException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static <T> Class<?> getSuperclass(@NotNull T object, int superDepth) {
        Class<?> c = object.getClass();
        for (int i = 0; i < superDepth; i++)
            c = c.getSuperclass();
        return c;
    }

    public static void mockTimeEpoch(String dateTime) {
        PowerMockito.mockStatic(System.class);
        Instant instant = Clock.fixed(Instant.parse(dateTime), ZoneId.of("UTC")).instant();
        when(System.currentTimeMillis()).thenReturn(instant.toEpochMilli());
//        when(SystemClock.elapsedRealtime()).thenReturn(instant.toEpochMilli());
    }

    public static void mockMillis(long millis) {
//        PowerMockito.mockStatic(Instant.class);
//        final Instant instant = Instant.ofEpochMilli(millis);
//        when(Instant.now().toEpochMilli()).thenReturn(instant.toEpochMilli());
////        doReturn(instant.toEpochMilli()).when(Instant.now().toEpochMilli());

        PowerMockito.mockStatic(System.class);
        final Instant instant = Instant.ofEpochMilli(millis);
        when(System.currentTimeMillis()).thenReturn(instant.toEpochMilli());
//        when(SystemClock.elapsedRealtime()).thenReturn(instant.toEpochMilli());
//        doReturn(instant.toEpochMilli()).when(timeNowMillis());
    }

    public static void prepTask(@NotNull UnitTestConfig fConfig, boolean active, @Nullable Integer nReps, long timeNextRun, LoopTask task) {
        prepTaskWithInterval(fConfig, active, nReps, timeNextRun, task.getInterval(), task);
    }

    public static void prepTaskWithInterval(@NotNull UnitTestConfig fConfig, boolean active, @Nullable Integer nReps, long timeNextRun, long interval, LoopTask task) {
        if (interval < fConfig.DELAY_INSTANT_RUN_ONCE)
            throw MException.get(EProdException.BAD_TASK_INTERVAL_TOO_SHORT, "(task: " + task.id + ", interval: " + interval + ", delayInstant: " + fConfig.DELAY_INSTANT_RUN_ONCE + ")", "UnitTestUtils");

        if (task.nextRunSetter != null && interval != task.successInterval)
            throw MException.get(EUnitTestException.BAD_TASK_INTERVAL_FOR_SUCCESS, "(task: " + task.id + ", interval: " + interval + ", successInterval: " + task.successInterval + ")", "UnitTestUtils");

        task.setActive(active);
        task.setNReps(nReps);
        task.setTimeNextRun(timeNextRun);
        task.setInterval(interval);
    }

    public static void prepTask(@NotNull UnitTestConfig fConfig, boolean active, long timeNextRun, LoopTask task) {
        prepTaskWithInterval(fConfig, active, timeNextRun, task.getInterval(), task);
    }

    public static void prepTaskWithInterval(@NotNull UnitTestConfig fConfig, boolean active, long timeNextRun, long interval, LoopTask task) {
        if (interval < fConfig.DELAY_INSTANT_RUN_ONCE)
            throw MException.get(EProdException.BAD_TASK_INTERVAL_TOO_SHORT, "(task: " + task.id + ", interval: " + interval + ", delayInstant: " + fConfig.DELAY_INSTANT_RUN_ONCE + ")", "UnitTestUtils");

        if (task.nextRunSetter != null && interval != task.successInterval)
            throw MException.get(EUnitTestException.BAD_TASK_INTERVAL_FOR_SUCCESS, "(task: " + task.id + ", interval: " + interval + ", successInterval: " + task.successInterval + ")", "UnitTestUtils");

        task.setActive(active);
        task.setTimeNextRun(timeNextRun);
        task.setInterval(interval);
    }

    public static void restoreTaskSuccessInterval(LoopTask task) {
        task.setInterval(task.successInterval);
    }

    public static void printCaseSeparator(int caseNo) {
        System.out.println("\n\n\t== case " + caseNo + " ==============================\n");
    }


    // PERMISSIONS
    // =============================================================================================
    public static void roboGrantPermissionsAll() {
        roboGrantPermissions(TEST_PERMISSIONS_ALL);
    }

    public static void roboDenyPermissionsAll() {
        roboDenyPermissions(TEST_PERMISSIONS_ALL);
    }

    public static void roboGrantPermissions(@NotNull String... permissionList) {
        roboTogglePermissions(true, permissionList);
    }

    public static void roboDenyPermissions(@NotNull String... permissionList) {
        roboTogglePermissions(false, permissionList);
    }

    private static void roboTogglePermissions(boolean grant, @NotNull String... permissionList) {
        final String testTAG = "Robolectric test";

        if (!isRobolectricTest())
            throw MException.get(EUnitTestException.REQUIRES_ROBOLECTRIC, testTAG);
        if (testTAG == null)
            throw MException.get(EUnitTestException.NULL_ARGUMENT, "testTag", testTAG);

        if (grant)
            Shadows.shadowOf((Application) ApplicationProvider.getApplicationContext()).grantPermissions(permissionList);
        else
            Shadows.shadowOf((Application) ApplicationProvider.getApplicationContext()).denyPermissions(permissionList);
    }
}
