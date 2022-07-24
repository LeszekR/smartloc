package smartloc.truckphone.toolsForInstrTests.instrTestUtils;

import android.app.ActivityManager;
import android.app.UiAutomation;
import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.SystemClock;

import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import androidx.annotation.Nullable;
import androidx.test.platform.app.InstrumentationRegistry;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.utils.UtilStatic;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestConfig;

import static smartloc.truckphone.globals.utils.UtilStatic.minVersion_JELLY_BEAN;


/**
 * This class contains utility methods that are used by different tests (Espresso and UiAutomator)
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-02-22
 */
public class InstrTestUtils {

    private static final String TAG = "InstrTestUtils";

    public static final String PACKAGE_NAME = "smartloc.truckphone";
    public static final String APP_NAME = "SmartLoc";
    public static final int LAUNCH_TIMEOUT_MS = 2000;


    public static void disableAnimationsOnEmulator() {
        //source:
        // https://developer.android.com/training/testing/espresso/setup
        // To avoid flakiness, we highly recommend that you turn off system animations on the virtual
        // or physical devices used for testing. On your device, under Settings > Developer options,
        // disable the following 3 settings:
        // - Window animation scale
        // - Transition animation scale
        // - Animator duration scale

        final UiAutomation uiAutomation = InstrumentationRegistry.getInstrumentation().getUiAutomation();
        uiAutomation.executeShellCommand("settings put global $WINDOW_ANIMATION_SCALE 0");
        uiAutomation.executeShellCommand("settings put global $TRANSITION_ANIMATION_SCALE 0");
        uiAutomation.executeShellCommand("settings put global $ANIMATOR_DURATION_SCALE 0");

        uiAutomation.executeShellCommand("settings put global window_animation_scale 0");
        uiAutomation.executeShellCommand("settings put global transition_animation_scale 0");
        uiAutomation.executeShellCommand("settings put global animator_duration_scale 0");
    }

    public static void mainThread(@NotNull Runnable runnable) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(runnable);
    }

//    private static int waitTimeoutDynamic;
//    private static int waitTimeoutTotal;
//    private static int waitTimeoutAttempts = 0;
//
//    /**
//     * Dynamically adjusts UiAutomator wait timeout to current machine and config speed
//     */
//    public static void setWaitTimeoutDynamic(int newTimeout) {
//        waitTimeoutAttempts++;
//        waitTimeoutTotal += newTimeout;
//        waitTimeoutDynamic =  waitTimeoutTotal / waitTimeoutAttempts;
//        MyLog.d(TAG, ":::waitTime-SET::: attempt=" + waitTimeoutAttempts + ", total=" + waitTimeoutTotal + ", dynamic=" + waitTimeoutDynamic + " ms");
//    }

    public static int waitTimeMs() {
            double multi;
            int version = Build.VERSION.SDK_INT;
            if (version <= 24)
                multi = 3;
            else if (version < 30)
                multi = 2;
            else if (version == 30)
                multi = 2;
            else
                multi = 2;
        return (int) ((UtilStatic.isEmulator() ? multi : 1) * LAUNCH_TIMEOUT_MS);
    }

    public static ProblemArr makeProblemArr(@Nullable EProblem... problems) {
        ProblemArr problemArr = new ProblemArr();
        if (problems != null)
            problemArr.addAll(Arrays.asList(problems));
        return problemArr;
    }

    @NotNull
    public static Location makeLocationGps(double lat, double lon, long time, @Nullable Float accuracy) {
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
    public static String locationToString(@Nullable Location location) {
        if (location == null)
            return "NULL LOCATION";

        String locString = location.getLatitude() + "-" + location.getLongitude() + " " + location.getTime();
        if (location.hasAccuracy())
            locString += " " + location.getAccuracy();
        return locString;
    }

    @NotNull
    public static String locationCoordsToString(@Nullable Location location) {
        if (location == null)
            return "NULL LOCATION";

        String locString = location.getLatitude() + "-" + location.getLongitude();
        if (location.hasAccuracy())
            locString += " " + location.getAccuracy();
        return locString;
    }


    /**
     * GET RESOURCES
     */
    // =============================================================================================
    public enum ProblemTextType {DIALOG, PROBLEM_LIST, NOTIF}

    @NotNull
    private static String getProblemText(@NotNull EProblem problem, @NotNull ProblemTextType problemTextType) {
        switch (problemTextType) {
            case DIALOG:
                return stringRes(problem.dialogTxt);
            case PROBLEM_LIST:
                return stringRes(problem.problemListTxt);
            case NOTIF:
                return stringRes(problem.notifTxt);
        }
        return null;
    }

    @NotNull
    private static String stringRes(int dialogTxt) {
        return Main.getMainContext().getString(dialogTxt);
//        return Main.getMainContext().getString(Objects.requireNonNull(dialogTxt));
    }


    /**
     * ADB EXEC
     */
    // =============================================================================================
    public static void runAdbCommands(@NotNull String command, @Nullable String deviceId) {
        String commandString;
        if (deviceId != null)
            commandString = String.format("%s", "adb -s " + deviceId + " shell " + command);
        else
            commandString = String.format("%s", "adb shell " + command);

        ProcessBuilder pb = new ProcessBuilder(commandString);
        Process pc = null;
        try {
            pc = pb.start();
        } catch (IOException e) {
            System.out.println("******* FAILED ADB command: " + command);
            e.printStackTrace();
        }
        try {
            if (pc != null)
                pc.waitFor();
        } catch (InterruptedException e) {
            System.out.println("******* TIMEOUT ON ADB command: " + command);
            e.printStackTrace();
        }
        System.out.println("******* SUCCESS ADB command: " + command);
    }

    public static void adbExec(@NotNull String... commands) {
        StringBuilder sb = new StringBuilder();
        try {

            for (String command : commands)
                sb.append(command).append(" ");

            Runtime.getRuntime().exec(sb.toString());
            System.out.println("******* SUCCESS ADB command: " + sb.toString());

        } catch (IOException e) {
            System.out.println("******* FAILED ADB command: " + sb.toString());
            e.printStackTrace();
        }
    }

    public static void adbExec(@NotNull String command) {
        adbExec(new String[]{command});
    }

    public static void adbEnablePhoneGps() {
//        runAdbCommands("pm grant " + PACKAGE_NAME + " " + Manifest.permission.READ_SMS, null);
//        runAdbCommands("settings put secure location_providers_allowed +gps,network", null);
        adbExec("settings put secure location_providers_allowed +gps,network");
    }

    public static void adbPermissionGrant(@NotNull String permission) {
        adbExec("pm", "grant", PACKAGE_NAME, permission);
    }

    public static void adbPermissionRevoke(@NotNull String permission) {
        adbExec("pm", "revoke", PACKAGE_NAME, permission);
    }

    public static void adbGrantPermissions(@NotNull String... permissions) {
        for (String permission : permissions)
            adbPermissionGrant(permission);
    }


    /**
     * KILL THE APP FOR TESTS
     */
    // =============================================================================================
    public static void adbKillApp() {
        // approach 1.
        // this does not work - checked from terminal, app persists
//        killProcessWithActivityManager(PACKAGE_NAME);

        // approach 2.
//        adbPermissionRevoke(Manifest.permission.ACCESS_FINE_LOCATION);
//        adbPermissionGrant(Manifest.permission.ACCESS_FINE_LOCATION);

        // approach 3.
        killProcessWithADB(PACKAGE_NAME);

        WaitingThread waitingThread = new WaitingThread(0, waitTimeMs() * 3) {
            @Override
            public boolean task() {
                return !isAppRunning(PACKAGE_NAME);
            }
        };
        waitingThread.start();
        waitingThread.threadJoin();

        if (isAppRunning(PACKAGE_NAME))
            throw MException.get(EInstrTestException.FAILED_TO_KILL_APP, PACKAGE_NAME, TAG);
    }

    public static void killProcessWithADB(@NotNull String packageName) {
        try {
            int pid = android.os.Process.myPid();

            // ver 1. - works, app gets killed (both here and from terminal)
            InstrTestUtils.adbExec("kill", String.valueOf(pid));

            // ver 2. - works, app gets killed
//            android.os.Process.killProcess(pid);

            // ver 3. - DOES NOT WORK, app persists (even though works from terminal)
//            adbExec("am", "force-stop", packageName);

        } catch (Exception e) {
            MyLog.d(TAG, "Is SmartLoc DEAD?");
        }
    }

    public static void killProcessWithActivityManager(@NotNull String process) {
        // approach 1.
        ActivityManager am = (ActivityManager) Main.getMainContext().getSystemService(Context.ACTIVITY_SERVICE);
        am.killBackgroundProcesses(process);

        // approach 2.
//        ActivityManager am = (ActivityManager) Main.getMainContext().getSystemService(Context.ACTIVITY_SERVICE);
//        final List<ActivityManager.RunningAppProcessInfo> runningProcesses = am.getRunningAppProcesses();
//        for (ActivityManager.RunningAppProcessInfo runningProcess : runningProcesses)
//            if (runningProcess.processName.equals(process))
//                android.os.Process.sendSignal(runningProcess.pid, android.os.Process.SIGNAL_KILL);
    }

    public static boolean isAppRunning(@NotNull String packageName) {
        return !adbGetString("ps " + packageName)
                .replaceAll("[a-zA-Z]", "")
                .isEmpty();

//        ActivityManager am = (ActivityManager) Main.getMainContext().getSystemService(Context.ACTIVITY_SERVICE);
//        final List<ActivityManager.RunningAppProcessInfo> runningProcesses = am.getRunningAppProcesses();
//
//        for (ActivityManager.RunningAppProcessInfo runningProcess : runningProcesses)
//            if (runningProcess.processName.equals(packageName))
//                return true;
//
//        return false;
    }

    public static String adbGetString(@NotNull String command) {
        try {
            Process process = Runtime.getRuntime().exec(command);

            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            StringBuilder log = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null)
                log.append(line).append("\n");

            return log.toString();
        } catch (IOException e) {
            e.printStackTrace();
        }
        throw MException.get(EInstrTestException.FAILED_ADB_GETSTRING_COMMAND, command, TAG);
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

//    public static void mockTimeEpoch(String dateTime) {
//        PowerMockito.mockStatic(System.class);
//        Instant instant = Clock.fixed(Instant.parse(dateTime), ZoneId.of("UTC")).instant();
//        when(System.currentTimeMillis()).thenReturn(instant.toEpochMilli());
////        when(SystemClock.elapsedRealtime()).thenReturn(instant.toEpochMilli());
//    }
//
//    public static void mockMillis(long millis) {
////        PowerMockito.mockStatic(Instant.class);
////        final Instant instant = Instant.ofEpochMilli(millis);
////        when(Instant.now().toEpochMilli()).thenReturn(instant.toEpochMilli());
//////        doReturn(instant.toEpochMilli()).when(Instant.now().toEpochMilli());
//
//        PowerMockito.mockStatic(System.class);
//        final Instant instant = Instant.ofEpochMilli(millis);
//        when(System.currentTimeMillis()).thenReturn(instant.toEpochMilli());
////        when(SystemClock.elapsedRealtime()).thenReturn(instant.toEpochMilli());
////        doReturn(instant.toEpochMilli()).when(timeNowMillis());
//    }

    /**
     * PREPARE TASK_RUNNER TASKS
     */
    // =============================================================================================
    public static void prepTask(@NotNull InstrTestConfig fConfig, boolean active, @org.jetbrains.annotations.Nullable Integer nReps, long timeNextRun, LoopTask task) {
        prepTaskWithInterval(fConfig, active, nReps, timeNextRun, task.getInterval(), task);
    }

    public static void prepTaskWithInterval(@NotNull InstrTestConfig fConfig, boolean active, @org.jetbrains.annotations.Nullable Integer nReps, long timeNextRun, long interval, LoopTask task) {
        if (interval < fConfig.DELAY_INSTANT_RUN_ONCE)
            throw MException.get(EProdException.BAD_TASK_INTERVAL_TOO_SHORT, "(task: " + task.id + ", interval: " + interval + ", delayInstant: " + fConfig.DELAY_INSTANT_RUN_ONCE + ")", "InstrTestUtils_OLD");

        if (task.nextRunSetter != null && interval != task.successInterval)
            throw MException.get(EInstrTestException.BAD_TASK_INTERVAL_FOR_SUCCESS, "(task: " + task.id + ", interval: " + interval + ", successInterval: " + task.successInterval + ")", "InstrTestUtils_OLD");

        task.setActive(active);
        task.setNReps(nReps);
        task.setTimeNextRun(timeNextRun);
        task.setInterval(interval);
    }

    public static void prepTask(@NotNull InstrTestConfig fConfig, boolean active, long timeNextRun, LoopTask task) {
        prepTaskWithInterval(fConfig, active, timeNextRun, task.getInterval(), task);
    }

    public static void prepTaskWithInterval(@NotNull InstrTestConfig fConfig, boolean active, long timeNextRun, long interval, LoopTask task) {
        if (interval < fConfig.DELAY_INSTANT_RUN_ONCE)
            throw MException.get(EProdException.BAD_TASK_INTERVAL_TOO_SHORT, "(task: " + task.id + ", interval: " + interval + ", delayInstant: " + fConfig.DELAY_INSTANT_RUN_ONCE + ")", "InstrTestUtils_OLD");

        if (task.nextRunSetter != null && interval != task.successInterval)
            throw MException.get(EInstrTestException.BAD_TASK_INTERVAL_FOR_SUCCESS, "(task: " + task.id + ", interval: " + interval + ", successInterval: " + task.successInterval + ")", "InstrTestUtils_OLD");

        task.setActive(active);
        task.setTimeNextRun(timeNextRun);
        task.setInterval(interval);
    }

    public static void restoreTaskSuccessInterval(LoopTask task) {
        task.setInterval(task.successInterval);
    }


    /**
     * LOGGING
     */
    // =============================================================================================
    public static void printCaseSeparator(int caseNo) {
        System.out.println("\n\n\t== case " + caseNo + " ==============================\n");
    }
}
