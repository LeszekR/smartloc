package smartloc.truckphone.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.os.RemoteException;
import android.view.View;
import android.widget.NumberPicker;

import org.hamcrest.Matcher;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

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
import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.Main;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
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


/**
 * This class contains utility methods that are used by different tests (Espresso and UiAutomator)
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-02-22
 */
public class InstrTestUtils {

    public static final String PACKAGE_NAME = "smartloc.truckphone";
    public static final String APP_NAME = "SmartLoc";
    public static final int LAUNCH_TIMEOUT = 2000;
    public static final String PREFERENCES_NAME = "smartloc.truckphone";


    public static void mainThread(@NotNull Runnable runnable) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(runnable);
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

        // Iterate over above collection to find element with TextView containing text SmartLoc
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
     * @throws UiObjectNotFoundException
     * @throws RemoteException
     * @author Dominik Kreński
     * @since 2019-02-22
     */
    public static void returnToApplicationFromRecent(UiDevice device) {
        try {
            device.pressRecentApps();
            device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), LAUNCH_TIMEOUT);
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
            throw new UiObjectNotFoundException("Cannot find state_list_button_main with given resource id");

        return button;
    }

    public static int waitTime() {
        return (Util.isEmulator() ? 3 : 1) * LAUNCH_TIMEOUT;
    }

    public static ViewInteraction viewWithId(int viewId) {
//        onView(withId(viewId)).check(matches(isDisplayed()));
        return onView(withId(viewId));
    }

    public static ViewInteraction viewWithText(String message) {
//        onView(withText(message)).check(matches(isDisplayed()));
        return onView(withText(message));
//        ViewInteraction viewInteraction = null;
//        try {
//            viewInteraction = onView(withText(message));
//        } catch (Exception e) {
//            throw MException.get(EInstrTestException.VIEW_NOT_FOUND, message + "\n" + e.toString() + "InstrumentedTEST");
//        }
//        return viewInteraction;
    }

    public static ViewInteraction viewWithTextId(int stringId) {
//        onView(withText(stringId)).check(matches(isDisplayed()));
        return onView(withText(stringId));
    }

    public static ViewInteraction viewWithProblem(EProblem problem) {
        return viewWithText(problem.problemListTxt);
    }

    @NotNull
    public static ViewAssertion isShowing() {
        return matches(isDisplayed());
    }

    @NotNull
    public static ViewAssertion isNotShowing() {
        return matches(not(isDisplayed()));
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

    public static void adbExec(@NotNull String... commands) {
        try {
            StringBuilder sb = new StringBuilder();

            for (String command : commands)
                sb.append(command).append(" ");

            Runtime.getRuntime().exec(sb.toString());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void adbExec(@NotNull String command) throws IOException {
        adbExec(new String[]{command});
    }

    public static void killAppProcess() {
        amKillProcess(PACKAGE_NAME);
    }

    public static void amKillProcess(String process) {
        ActivityManager am = (ActivityManager) Main.getMainContext().getSystemService(Context.ACTIVITY_SERVICE);
        final List<ActivityManager.RunningAppProcessInfo> runningProcesses = am.getRunningAppProcesses();

        for (ActivityManager.RunningAppProcessInfo runningProcess : runningProcesses) {
            if (runningProcess.processName.equals(process))
                android.os.Process.sendSignal(runningProcess.pid, android.os.Process.SIGNAL_KILL);
        }
    }

    public static void killApp() throws IOException {
        // approach 1.
        killAppProcess();

        // approach 2.
//        permissionRevoke(Manifest.permission.ACCESS_FINE_LOCATION);
//        permissionGrant(Manifest.permission.ACCESS_FINE_LOCATION);

        // approach 3.
//        try {
//            int pid = android.os.Process.myPid();
//            pid = android.os.Process.myPid();
//            MyLog.d(TAG, "KILLING SmartLoc");
////            InstrTestUtils.adbExec("kill", String.valueOf(pid));
//            android.os.Process.killProcess(pid);
////            InstrTestUtils.adbExec("am", "force-stop", PACKAGE_NAME);
////        Runtime.getRuntime().exec(new String[] {"am", "force-stop", PACKAGE_NAME});
//        } catch (Exception e) {
//            MyLog.d(TAG, "SmartLoc is DEAD");
//        }
    }
}
