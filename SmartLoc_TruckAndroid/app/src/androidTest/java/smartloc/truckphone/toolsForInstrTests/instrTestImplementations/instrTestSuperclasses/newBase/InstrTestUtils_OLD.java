package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.newBase;

import android.app.ActivityManager;
import android.app.NotificationManager;
import android.app.UiAutomation;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.location.LocationManager;
import android.os.RemoteException;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.view.View;
import android.widget.NumberPicker;

import org.hamcrest.Matcher;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import androidx.annotation.Nullable;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.ViewAssertion;
import androidx.test.espresso.ViewInteraction;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.R;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestConfig;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.ColorMatcherBackground;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.EInstrTestException;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;

import static androidx.core.content.ContextCompat.getSystemService;
import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertTrue;
import static smartloc.truckphone.globals.utils.UtilStatic.minVersion_JELLY_BEAN;
import static smartloc.truckphone.globals.utils.UtilStatic.minVersion_M;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState.ON;


/**
 * This class contains utility methods that are used by different tests (Espresso and UiAutomator)
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-02-22
 */
public class InstrTestUtils_OLD {


    private static final String TAG = "InstrTestUtils_OLD";

    public static final String PACKAGE_NAME = "smartloc.truckphone";
    public static final String APP_NAME = "SmartLoc";
    public static final int LAUNCH_TIMEOUT = 2000;
    public static final String PREFERENCES_NAME = "smartloc.truckphone.storage.test";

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


    /**
     * CLICK VIEW
     */
    public static void clickEspresso_TextId(int textId) {
//        viewWithTextId(textId).check(isShowing());
        viewWithTextId(textId).perform(click());
    }

    public static void clickEspresso_Text(@NotNull String... texts) {
//        viewWithText_checkedIsShowing(text).check(isShowing());
        viewWithText_checkedIsShowing(texts).perform(click());
    }

    public static void clickEspresso_ViewId(int viewId) {
//        viewWithId(viewId).check(isShowing());
        viewWithId(viewId).perform(click());
    }

    public static void clickEspresso_Problem(@NotNull EProblem problem) {
//        viewWithProblem(problem).check(isShowing());
        viewWithProblem(problem).perform(click());
    }


    /**
     * WARNING: This <tt>ViewAction</tt> does NOT fire value change listeners
     * <br>source:
     * https://stackoverflow.com/questions/24074495/automating-number-picker-in-android-using-espresso
     * <br><br>
     * If you need value-change listeners to fire use alternative explained here:
     * <br>https://spin.atomicobject.com/2017/10/10/android-numberpicker-espresso/
     */
    public static ViewAction setNumber(final int num) {
        return new ViewAction() {
            @Override
            public void perform(UiController uiController, View view) {
                NumberPicker np = (NumberPicker) view;
                np.setValue(num);
            }

            @Override
            public String getDescription() {
                return "Set the passed number into the NumberPicker";
            }

            @Override
            public Matcher<View> getConstraints() {
                return ViewMatchers.isAssignableFrom(NumberPicker.class);
            }
        };
    }

    public static ProblemArr makeProblemArr(@Nullable EProblem... problems) {
        ProblemArr problemArr = new ProblemArr();
        if (problems != null)
            problemArr.addAll(Arrays.asList(problems));
        return problemArr;
    }

    /**
     * Method for finding application by its id in Recent Apps. Useful when simulating unexpected
     * situation that causes activity go into background.
     *
     * @param device  test device instance
     * @param appName id of the application that should be finded
     * @return element found in Recent Apps
     * @throws UiObjectNotFoundException
     * @author Dominik Kreński
     * @since 2019-02-22
     */
    public static UiObject2 findAppInRecentApps(UiDevice device, String appName) throws UiObjectNotFoundException {

        // Get all instances of android.widget.FrameLayout
        List<UiObject2> frameLayouts = device.findObjects(By.clazz("android.widget.FrameLayout"));

        // Select only elements that are clickable
        List<UiObject2> clickableLayouts = new LinkedList<>();

        for (UiObject2 object : frameLayouts) {
            if (object.isClickable())
                clickableLayouts.add(object);
        }

        UiObject2 app = null;

        // Iterate over above collection to find element withSimple TextView containing text SmartLoc
        for (UiObject2 object : clickableLayouts) {
            if (object.findObject(By.text(appName)) != null) {
                app = object;
                break;
            }
        }

        if (app == null)
            throw new UiObjectNotFoundException("SmartLoc application not found");

        return app;
    }

    /**
     * Method for opening Permissions activity
     *
     * @param device test device instance
     * @return App permissions activity
     * @throws UiObjectNotFoundException
     * @author Dominik Kreński
     * @since 2019-02-22
     */
    public static UiObject openPermissions(UiDevice device) throws UiObjectNotFoundException {

        UiObject perm = device.findObject(new UiSelector()
                .resourceId("android:id/list")).getChild(new UiSelector().index(3));

        if (perm == null)
            throw new UiObjectNotFoundException("Application cannot be found in Recent Apps");

        return perm;
    }


    /**
     * Method that allows returning to the application from Recent Apps
     *
     * @param device test device instance
     * @author Dominik Kreński
     * @since 2019-02-22
     */
    public static void returnToApplicationFromRecent(UiDevice device) {
        try {
            device.pressRecentApps();
            device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), waitTime());
            findAppInRecentApps(device, APP_NAME).click();
        } catch (RemoteException | UiObjectNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static UiObject findButtonByResourceId(UiDevice device, String resourceId) throws UiObjectNotFoundException {
        UiObject button = device.findObject(new UiSelector()
                .resourceId(resourceId)
                .className("android.widget.Button"));

        if (button == null)
            throw new UiObjectNotFoundException("Cannot find state_list_button_main withSimple given resource id");

        return button;
    }

    public static int waitTime() {
        return (Util.isEmulator() ? 4 : 1) * LAUNCH_TIMEOUT;
    }

    public static ViewInteraction viewWithId(int viewId) {
        return onView(withId(viewId));
    }

    public static ViewInteraction viewWithText_checkedIsShowing(@NotNull String... textOptions) {
        boolean found = false;
        ViewInteraction viewInteraction = null;
        for (String tx : textOptions) {
            try {
                viewInteraction = onView(withText(tx));
                viewInteraction.check(isShowing());
                found = true;
            } catch (Exception e) {
                // no op
            }
        }
        assertTrue(found);
        return viewInteraction;
    }

    public static boolean isNotifShowing(Integer notifId) {
        assert notifId != null;

        @NotNull Main main = Main.getMainContext();
        assert main != null;

        // TODO 9: INFO: solve isNotifShowing for lower build versions
        if (!minVersion_M())
            return true;

//        NotificationManagerCompat notificationManager = (NotificationManagerCompat) getSystemService(main, NotificationManagerCompat.class);
        NotificationManager notificationManager = (NotificationManager) getSystemService(main, NotificationManager.class);
        StatusBarNotification[] notifications = notificationManager.getActiveNotifications();
        for (StatusBarNotification notification : notifications)
            if (notification.getId() == notifId)
                return true;

        return false;
    }

    public static void enablePhoneGps() {
//        runAdbCommands("pm grant " + PACKAGE_NAME + " " + Manifest.permission.READ_SMS, null);
//        runAdbCommands("settings put secure location_providers_allowed +gps,network", null);
        adbExec("settings put secure location_providers_allowed +gps,network");
    }

    public static void permissionGrant(@NotNull String permission) {
        adbExec("pm", "grant", PACKAGE_NAME, permission);
    }

    protected static void permissionRevoke(@NotNull String permission) {
        adbExec("pm", "revoke", PACKAGE_NAME, permission);
    }

    public static void grantPermissions(@NotNull String... permissions) {
        for (String permission : permissions)
            permissionGrant(permission);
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
     * DIALOG GOOGLE GPS START
     */
    final static String[] GOOGLE_GPS_CANCEL_TEXTS = {"thanks", "THANKS"};
    final static String[] GOOGLE_GPS_OK_TEXTS = {"Ok", "OK"};

    public static void assertGoogleGpsShow() {
        viewWithText_checkedIsShowing(GOOGLE_GPS_CANCEL_TEXTS).check(isShowing());
    }

    public static void assertGoogleGpsNotShowing() {
        checkEspresso_NotShowing_ByText(GOOGLE_GPS_CANCEL_TEXTS);
    }

    public static void clickGoogleGpsCancel() {
        clickEspresso_checkNotShowing_ByTexts(GOOGLE_GPS_CANCEL_TEXTS);
    }

    public static void clickGoogleGpsOk() {
        clickEspresso_checkNotShowing_ByTexts(GOOGLE_GPS_OK_TEXTS);
    }

    public static void assertTrackingStartShow() {
        viewWithTextId(R.string.dialog_tracking_start_button_start_now).check(isShowing());
    }

    /**
     * DIALOG START TRACKING
     */
    public static void assertTrackingStartNotShowing() {
//        checkEspresso_NotShowing_ByTextId(R.string.dialog_tracking_start_button_start_now);
        viewWithId(R.id.dialog_tracking_start).check(doesNotExist());
    }

    public static void clickTrackingStartCancel() {
        clickEspresso_checkNotShowing_ByTextIds(R.string.dialog_button_cancel);
    }

    public static void clickTrackingStartNow() {
        clickEspresso_checkNotShowing_ByTextIds(R.string.dialog_tracking_start_button_start_now);
    }

    public static void clickTrackingStartDelayed() {
        clickEspresso_checkNotShowing_ByTextIds(R.string.dialog_tracking_start_button_start_delayed);
    }


    /**
     * MAIN ACTIVITY TRACKING BUTTON
     */
    public static void assertTrackingButtonColorOk() {
        assertTrackingButtonColor(R.color.background_button_main_ok);
    }

    public static void assertTrackingButtonColorWarning() {
        assertTrackingButtonColor(R.color.background_button_main_warning);
    }

    public static void assertTrackingButtonColorAlarm() {
        assertTrackingButtonColor(R.color.background_button_main_alarm);
    }

    private static void assertTrackingButtonColor(int colorId) {
        viewWithId(R.id.button_tracking)
                .check(matches(ColorMatcherBackground.matchesBackgroundColor(colorId)));
    }

    // TODO 0: move all UiAutomator utils to static class for all tests to see
    public static void gpsSwitch(@NotNull UiDevice device, @NotNull Main main, SwitchState switchState) {
        boolean isOn = ((LocationManager) main.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled(LocationManager.GPS_PROVIDER);
        if (isOn == switchState.equals(ON))
            return;

        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        main.startActivity(intent);

        UiObject switchGPS = device.findObject(new UiSelector().className("android.widget.Switch"));

        try {
            switch (switchState) {
                case ON:
                    if (switchGPS.getText().equals("OFF") || !switchGPS.isChecked())
                        switchGPS.click();
                    break;
                case OFF:
                    if (switchGPS.getText().equals("ON") || switchGPS.isChecked())
                        switchGPS.click();
            }
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
        }

        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
    }

    /**
     * VIEW FINDING
     */
    public enum ProblemTextType {DIALOG, PROBLEM_LIST, NOTIF}

    @NotNull
    private static String problemText(@NotNull EProblem problem, @NotNull ProblemTextType problemTextType) {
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

    public static ViewInteraction viewWithTextId(int stringId) {
        return onView(withText(stringId));
    }

    public static ViewInteraction viewWithProblem(@NotNull EProblem problem) {
        return viewWithTextId(Objects.requireNonNull(problem.problemListTxt));
    }

    @NotNull
    public static ViewAssertion isShowing() {
        return matches(isDisplayed());
    }

    @NotNull
    public static ViewAssertion isNotShowing() {
        return matches(not(isDisplayed()));
    }

    /**
     * Make sure it works !
     */
    public static void checkEspresso_NotShowing_ByText(@NotNull String... texts) {
        assert texts.length > 0;
        for (String text : texts) {
            final ViewInteraction viewInteraction = viewWithText_checkedIsShowing(text);
            try {
                viewInteraction.check(doesNotExist());
            } catch (Exception e) {
                viewInteraction.check(isNotShowing());
            }
        }
    }

    /**
     * Make sure it works !
     */
    public static void checkEspresso_NotShowing_ByTextId(int textId) {
        ViewInteraction viewInteraction = viewWithTextId(textId);
        try {
            viewInteraction.check(doesNotExist());
        } catch (Exception e) {
            viewInteraction.check(isNotShowing());
        }
    }

    /**
     * Make sure it works !
     */
    public static void checkEspresso_NotShowing_ById(int viewId) {
        ViewInteraction viewInteraction = viewWithId(viewId);
        try {
            viewInteraction.check(doesNotExist());
        } catch (Exception e) {
            viewInteraction.check(isNotShowing());
        }
    }

    public static void clickEspresso_checkNotShowing_ByTexts(@NotNull String... texts) {
        assert texts.length > 0;
        boolean found = false;
        for (String text : texts) {
            final ViewInteraction viewInteraction = viewWithText_checkedIsShowing(texts);
            try {
                viewInteraction.perform(click());
                checkEspresso_NotShowing_ByText(text);
                found = true;
            } catch (Exception e) {
                // no op
            }
        }
        assertTrue(found);
    }

    public static void clickEspresso_checkNotShowing_ByTextIds(int... textIds) {
        assert textIds.length > 0;
        boolean found = false;
        for (int id : textIds) {
            final ViewInteraction viewInteraction = viewWithTextId(id);
            try {
                viewInteraction.check(isShowing());
                viewInteraction.perform(click());
                checkEspresso_NotShowing_ByTextId(id);
                found = true;
                break;
            } catch (Exception e) {
                // no op
            }
        }
        assertTrue(found);
    }

    public static void selectSpinnerInDialog(int spinnerId, String selectText) {
        viewWithId(spinnerId).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(selectText)))
                .inRoot(isPlatformPopup())
                .perform(click());
        onView(withId(spinnerId)).check(matches(withSpinnerText(containsString(selectText))));
    }

    public static void selectSpinnerInActv(int spinnerId, String selectText) {
        viewWithId(spinnerId).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(selectText)))
                .perform(click());
        onView(withId(spinnerId)).check(matches(withSpinnerText(containsString(selectText))));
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


    /**
     * KILL THE APP FOR TESTS
     */
    // =============================================================================================
    public static void killApp() {
        // approach 1.
        // this does not work - checked from terminal, app persists
//        killProcessWithActivityManager(PACKAGE_NAME);

        // approach 2.
//        adbPermissionRevoke(Manifest.permission.ACCESS_FINE_LOCATION);
//        adbPermissionGrant(Manifest.permission.ACCESS_FINE_LOCATION);

        // approach 3.
        killProcessWithADB(PACKAGE_NAME);

        WaitingThread waitingThread = new WaitingThread(0, waitTime() * 3) {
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

    public static void printCaseSeparator(int caseNo) {
        System.out.println("\n\n\t== case " + caseNo + " ==============================\n");
    }

    // METHOD_THEN_UI - UI elements influenced
    // - Google dialog turn-on-GPS
    // - dialog fix-tracking-problems
    // - UI tracking button color (GREEN, YELLOW, RED)
    // - notification show-cancel
    private enum EDialogAction {IS_SHOWING, NOT_SHOWING, CLICK_OK, CLICK_CANCEL}
}
