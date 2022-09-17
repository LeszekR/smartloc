package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.RemoteException;
import android.service.notification.StatusBarNotification;
import android.telephony.TelephonyManager;
import android.view.KeyEvent;
import android.view.View;
import android.widget.NumberPicker;

import org.hamcrest.Matcher;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Objects;

import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.ViewAssertion;
import androidx.test.espresso.ViewInteraction;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.filters.SdkSuppress;
import androidx.test.rule.GrantPermissionRule;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.BySelector;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiScrollable;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.R;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.utils.EPhoneSettings;
import smartloc.truckphone.globals.utils.ExitDoor;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.VisibilityChecker;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingLock;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestAppState;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestConfig;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestDialogs;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocationManager;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMain;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoopEngine;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestProblemFixer;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.ColorMatcherBackground;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;

import static androidx.core.content.ContextCompat.getSystemService;
import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.reset;
import static smartloc.truckphone.globals.utils.UtilStatic.isEmulator;
import static smartloc.truckphone.globals.utils.UtilStatic.isSdkVersionExactly;
import static smartloc.truckphone.globals.utils.UtilStatic.isSdkVersionMax;
import static smartloc.truckphone.globals.utils.UtilStatic.isSdkVersionMin;
import static smartloc.truckphone.globals.utils.UtilStatic.minVersion_M;
import static smartloc.truckphone.main.controller.requirements.EProblem.GPS_OFF;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PACKAGE_NAME;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.disableAnimationsOnEmulator;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTimeMs;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState.ON;

@SdkSuppress(minSdkVersion = 18)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class InstrTestBase {

    protected final String TAG = getClass().getSimpleName();

    // real objects
    protected LocStorage locStorage;
    protected MainStorage mainStorage;
    protected Notifications notifications;
    protected Reminders reminders;
    protected ReqsStorage reqsStorage;
    protected VisibilityChecker visibilityChecker;
    protected Util util;

    // spies
    protected AppGraph appGraph;
    protected InstrTestConfig config;
    protected InstrTestMain main;
    protected ExitDoor exitDoorSpy;
    protected InstrTestAppState appStateSpy;
    protected UtilsTime utilsTimeSpy;
    protected InstrTestProblemFixer problemFixerSpy;
    protected InstrTestDialogs dialogsSpy;
    protected GoogleGpsOnDialog googleGpsOnDialogSpy;
    protected Info infoSpy;
    protected Notifications notificationsSpy;
    protected EventReport eventReportSpy;
    protected LocActivator locActivatorSpy;
    protected InstrTestLocationManager locationManager;
    protected InstrTestLocTracker locTrackerSpy;
    protected InstrTestMainLoopEngine mainLoopEngineSpy;
    protected InstrTestMainLoop mainLoopSpy;
    protected Reminders remindersSpy;
    protected SchedulerMailbox schedulerMailboxSpy;
    protected SchedulerPositioned schedulerPositionedSpy;
    protected SchedulerPositionedWaitingRoom waitingRoomSpy;
    protected LocReceiver locReceiverSpy;
    protected LocReceiverNet locReceiverNetSpy;
    protected LocReceiverGps locReceiverGpsSpy;

    // MOCKS
    protected ILocationManagerWrapper locationManagerSpy;
    protected InstrTestLocationManager instrTestLocationManagerSpy;

    // UiAutomator
    protected UiDevice device;

    protected WaitingThread waitingThread;

    // waiting tools
    protected WaitingThread waitingThread_A, waitingThread_B, waitingThread_C, waitingThread_D, waitingThread_E;
    protected int timeoutMs_A, timeoutMs_B, timeoutMs_C, timeoutMs_D, timeoutMs_E, waitInterval;

    // arg captors
    protected ArgumentCaptor<Integer> acInt = ArgumentCaptor.forClass(Integer.class);

    @Rule
    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Permissions.TEST_PERMISSIONS_ALL);


    @Before
    public void setUp() {
        disableAnimationsOnEmulator();

        InstrTestUtils.adbGrantPermissions(Permissions.TEST_PERMISSIONS_ALL);

        // real objects
        appGraph = ((InstrTestMain) Main.getMainContext()).appGraph;
        mainStorage = appGraph.mainStorage();
        reqsStorage = appGraph.reqsStorage();
        locStorage = appGraph.locStorage();
        visibilityChecker = appGraph.visibilityChecker();
        notifications = appGraph.notifications();
        reminders = appGraph.reminders();
        util = appGraph.util();
        util = appGraph.util();

        // Mocks, Spies
        appGraph = ((InstrTestMain) Main.getMainContext()).appGraph;
        appStateSpy = (InstrTestAppState) appGraph.appState();
        config = (InstrTestConfig) appGraph.config();
        dialogsSpy = (InstrTestDialogs) appGraph.dialogs();
        dialogsSpy = (InstrTestDialogs) appGraph.dialogs();
        eventReportSpy = appGraph.eventReport();
        googleGpsOnDialogSpy = appGraph.googleGpsOnDialog();
        infoSpy = appGraph.info();
        locActivatorSpy = appGraph.locActivator();
        locationManager = ((InstrTestLocationManager) appGraph.locationManager());
        locReceiverGpsSpy = appGraph.locReceiverGps();
        locReceiverNetSpy = appGraph.locReceiverNet();
        locReceiverSpy = appGraph.locReceiver();
        locTrackerSpy = (InstrTestLocTracker) appGraph.locTracker();
        mainLoopEngineSpy = (InstrTestMainLoopEngine) appGraph.mainLoopEngine();
        mainLoopSpy = (InstrTestMainLoop) appGraph.mainLoop();
        main = (InstrTestMain) appGraph.main();
        exitDoorSpy =  appGraph.exitDoor();
        notificationsSpy = appGraph.notifications();
        problemFixerSpy = (InstrTestProblemFixer) appGraph.problemFixer();
        remindersSpy = appGraph.reminders();
        schedulerMailboxSpy = appGraph.schedulerMailbox();
        schedulerPositionedSpy = appGraph.schedulerPositioned();
        utilsTimeSpy = appGraph.utilsTime();
        waitingRoomSpy = appGraph.schedulerPositionWaitingRoom();

        locationManagerSpy = appGraph.locationManager();
        instrTestLocationManagerSpy = InstrTestLocationManager.getSpyInstance();

        // Initialize clean app
        mainLoopSpy.stop();
        mainLoopSpy.doNothingExceptInTasks();
        locTrackerSpy.stop();
        clearStorage();

        // stop MainLoop from showing remindersDialog dialog at loop start
        mainLoopSpy.getTask(EMainTask.MAINLOOP_REMINDERS).setTimeNextRun(Integer.MAX_VALUE);

        cancelAllNotifications();

        reset(/*mainSpy,*/ /*appStateSpy,*/ problemFixerSpy, eventReportSpy, locActivatorSpy,
                dialogsSpy, notificationsSpy, locTrackerSpy, mainLoopSpy, remindersSpy);

        // this must be done AFTER appStateSpy reset
        appStateSpy.killProblemsAll();

        appGraph.debugSettings().doDebugInit();


        WaitingLock.activate();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(getInstrumentation());
    }

    @After
    public void tearDown() {
        mainLoopSpy.stop();
        locTrackerSpy.stop();

        // Next test app class constructors will receive clean storage - without old ones:
        // - dialogs,
        // - remindersDialog,
        // - nextRunTimes,
        // etc
        clearStorage();

        // If exception was thrown by Espresso then here we may still have running WaitingThread
        WaitingUtils.killThread(waitingThread);
        WaitingLock.deactivate();
        device.pressHome();
    }

    private void clearStorage() {
        mainStorage.getSharedPreferences().edit().clear();
        reqsStorage.getSharedPreferences().edit().clear();
        locStorage.getSharedPreferences().edit().clear();
    }

    protected String stringRes(int stringId) {
        return main.getString(stringId);
    }


    /**
     * SET APP STATE
     */
    // =============================================================================================
    protected void cancelAllNotifications() {
        notifications.cancelAskReminders();
        notifications.cancelAskGps();
//        notifications.cancelAskSwitchToGps();
        notifications.cancelAskTracking();
        notifications.cancelNewMessage();
        notifications.cancelNewOrder();
    }


    /**
     * CLICK VIEW
     */
    // =============================================================================================
    protected void espressoClick_TextId(int textId) {
        viewWaitWithTextId(textId).perform(click());
    }

    protected void espressoClick_ButtonTracking() {
        viewWithId(R.id.button_tracking).perform(click());
    }


    /**
     * MAIN ACTIVITY TRACKING BUTTON
     */
    // =============================================================================================
    protected void espressoAssertTrackingButtonColorOk() {
        espressoAssertTrackingButtonColor(R.color.background_button_main_ok);
    }

    protected void espressoAssertTrackingButtonColorWarning() {
        espressoAssertTrackingButtonColor(R.color.background_button_main_warning);
    }

    protected void espressoAssertTrackingButtonColorAlarm() {
        espressoAssertTrackingButtonColor(R.color.background_button_main_alarm);
    }

    protected void espressoAssertTrackingButtonColor(int colorId) {
        viewWithId(R.id.button_tracking)
                .check(matches(ColorMatcherBackground.matchesBackgroundColor(colorId)));
    }


    /**
     * VIEW INTERACTIONS
     */
    // =============================================================================================

    /**
     * WARNING: This <tt>ViewAction</tt> does NOT fire value change listeners
     * <br>source:
     * https://stackoverflow.com/questions/24074495/automating-number-picker-in-android-using-espresso
     * <br><br>
     * If you need value-change listeners to fire use alternative explained here:
     * <br>https://spin.atomicobject.com/2017/10/10/android-numberpicker-espresso/
     */
    protected ViewAction setNumberPickerValue(final int num) {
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

    protected ViewInteraction viewWithId(int viewId) {
        return onView(withId(viewId));
    }

    protected ViewInteraction viewWithText_checkedIsShowing(@NotNull String... textOptions) {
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

    protected ViewInteraction viewWaitWithTextId(int textId) {
        uiWaitAssertVisible(uiByTextId(textId));
        return viewWithTextId(textId);
//        for (int i = 0; i < 20; i++){
//            try{
//                if (i > 0)
//                    threadSleep(100);
//                return onView(withText(textId));
//            } catch (Exception e){
//                // no op
//            }
//        }
//        throw MException.get(EInstrTestException.ESPRESSO_VIEW_NOT_FOUND, "InstrTestBase-STATIC");
    }

    protected void assertNotExistsWithTextId(int textId) {
        viewWithTextId(textId).check(doesNotExist());
    }

    protected void assertNotExistsWithText(@NotNull String text) {
        viewWithText(text).check(doesNotExist());
    }

    protected ViewInteraction viewWaitWithProblem(@NotNull EProblem problem) {
        return viewWaitWithTextId(Objects.requireNonNull(problem.problemListTxt));
    }

    protected ViewInteraction viewWithProblem(@NotNull EProblem problem) {
        return viewWithTextId(Objects.requireNonNull(problem.problemListTxt));
    }

    @NotNull
    protected ViewInteraction viewWithTextId(int textId) {
        return onView(withText(textId));  // .inRoot(isDialog());
    }

    @NotNull
    protected ViewInteraction viewWithText(@NotNull String text) {
        return onView(withText(text));  // .inRoot(isDialog());
    }

    @NotNull
    protected ViewAssertion isShowing() {
        return matches(isDisplayed());
    }

    @NotNull
    protected ViewAssertion isNotShowing() {
        return matches(not(isDisplayed()));
    }

    /**
     * Make sure it works !
     */
    protected void espressoCheck_NotShowing_ByTextId(int textId) {
        ViewInteraction viewInteraction = viewWithTextId(textId);
        try {
            viewInteraction.check(doesNotExist());
        } catch (Exception e) {
            viewInteraction.check(isNotShowing());
        }
    }

    protected void espressoWaitClick_checkNotShowing_ByTextIds(int... textIds) {
        assert textIds.length > 0;
        boolean success = false;
        for (int id : textIds) {
            final ViewInteraction viewInteraction = viewWaitWithTextId(id);
            try {
                viewInteraction
                        .check(isShowing())
                        .perform(click());
                espressoCheck_NotShowing_ByTextId(id);
                success = true;
                break;
            } catch (Exception e) {
                // no op
            }
        }
        assertTrue(success);
    }

    protected void selectSpinnerInDialog(int spinnerId, String selectText, boolean hideKeyboard) {
        viewWithId(spinnerId).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(selectText)))
                .inRoot(isPlatformPopup())
                .perform(click());
        onView(withId(spinnerId)).check(matches(withSpinnerText(containsString(selectText))));

        // hide keyboard - on small screens will obstruct the button and test will fail
        if (hideKeyboard)
            device.pressBack();
    }

    @NotNull
    protected ViewInteraction espressoWriteTextInView(int viewId,
                                                      @NotNull String text,
                                                      boolean closeKeyboard,
                                                      @NotNull ViewAction... viewActions) {
        ViewInteraction view = viewWithId(viewId);

        for (ViewAction viewAction : viewActions)
            view.perform(viewAction);

        view.perform(typeText(text));

        // hide keyboard - on small screens will obstruct the button and test will fail
        if (closeKeyboard)
            device.pressBack();

        return view;
    }

    protected boolean isNotifShowing(Integer notifId) {
        assert notifId != null;

        @NotNull Main main = Main.getMainContext();
        assert main != null;

        // TODO 9: INFO: solve isNotifShowing for lower build versions
        if (!minVersion_M())
            return true;

        NotificationManager notificationManager = getSystemService(main, NotificationManager.class);
        StatusBarNotification[] notifications = notificationManager.getActiveNotifications();
        for (StatusBarNotification notification : notifications)
            if (notification.getId() == notifId)
                return true;

        return false;
    }

    protected void appKill() {
        mainLoopSpy.stop();
        instrTestLocationManagerSpy.testCrash();
        // we simulate app kill here - after it is recreated both LocReceivers will have their
        // isRunning = false, we simulate this here by legally stopping them
        locReceiverSpy.stopLoop();
    }

    // UiAutomator

    /**
     * LAUNCH, HIDE, RESTORE THE APP
     */
    // =============================================================================================
    protected void uiLaunchApp() {
//        final String launcherPackage = device.getLauncherPackageName();

        Intent intent = Objects
                .requireNonNull(main.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME))
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

        main.startActivity(intent);

        uiWaitAssertAppVisible();
    }

    protected boolean uiWaitIsAppVisible() {
        long timeStart = System.currentTimeMillis();
        waitingThread_A = WaitingUtils.justStartWaitingWithTask(
                3,  // it's only to try several times - the real timeout goes on in device.wait()
                1,  // it's only to try several times - the real timeout goes on in device.wait()
                () -> deviceWaitForVisible(By.pkg(PACKAGE_NAME).depth(0)));
        WaitingUtils.joinWaitingThread(waitingThread_A);

        final Boolean success = deviceWaitForVisible(By.pkg(PACKAGE_NAME).depth(0));

        long timeEnd = System.currentTimeMillis();
        MyLog.d(TAG, ":::waitTime::: " + (timeEnd - timeStart) + " ms");

        return success;
    }

    protected void uiGoToBackground_AndBackToTop() {
        device.pressHome();
        uiReturnToApplicationFromRecent();
        deviceWaitForVisible(By.res(PACKAGE_NAME));
    }

    protected void uiReturnToApplicationFromRecent() {
        try {
            device.pressRecentApps();
            device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), waitTimeMs() / 2);

            if (Build.VERSION.SDK_INT <= 28) {
//                Point point = device.getDisplaySizeDp();
//                device.click(point.x, point.y);
                int mWidth = main.getResources().getDisplayMetrics().widthPixels;
                int mHeight = main.getResources().getDisplayMetrics().heightPixels;
                device.click(mWidth / 2, mHeight / 2);
            } else {
                device.pressKeyCode(KeyEvent.KEYCODE_APP_SWITCH);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }


    /**
     * SET THE PHONE
     */
    // =============================================================================================
    protected void uiGoBackToApp(boolean waitForAppVisible) {
        uiLaunchApp();
//        for (int i = 0; i < nPressBack; i++)
//            device.pressBack();
//        if (uiWaitAssertVisibleTextsContained("Improve location"))
//            device.pressBack();
        if (waitForAppVisible)
            uiWaitAssertAppVisible();
    }

    protected void realToggleGps(boolean on) {
        ((InstrTestLocationManager) locationManagerSpy).useRealLocationManager(main);
        appStateSpy.realCheckProblems(GPS_OFF);

        if (on) {
            uiGpsSwitch(ON);
            assertTrue(appStateSpy.isGpsOn());
        } else {
            uiGpsSwitch(SwitchState.OFF);
            assertFalse(appStateSpy.isGpsOn());
        }
    }

    private void waitForOsSetGps(boolean gpsActive) {
        int interval = 100;
        int n = waitTimeMs() / interval;
        for (int i = 0; i < n; i++)
            if (appStateSpy.isGpsOn() == gpsActive)
                break;
            else
                WaitingUtils.justBlockAndWait(interval, interval);
    }

    protected void uiGpsSwitch(@NotNull SwitchState switchState) {
        final boolean waitForAppVisible = appStateSpy.isAppVisible();

        // The additional dialogs are called before GoogleGpsDialog calls onGpsRequestResult() -
        // hence we cannot call them here
//        Runnable closeDialog = () -> {
//            if (isSdkVersionExactly(23)) {
//                // TODO 0: before test programmatically turn agree on improving location accuracy
//                final BySelector byText_LocationAccuracy = uiByTextContains("Improve location accuracy");
//                if (deviceWaitForVisible(byText_LocationAccuracy)) {
//                    uiWaitFindBy(uiByText("AGREE")).click();
//                    uiWaitAssertGone(byText_LocationAccuracy);
//                }
//            } else if (isSdkVersionExactly(25)) {
//                // TODO 0: before test programmatically turn on WiFi scanning
//                final BySelector byText_TurningOn = uiByTextContains("By turning on");
//                if (deviceWaitForVisible(byText_TurningOn)) {
//                    uiWaitFindBy(uiByText("CANCEL")).click();
//                    uiWaitAssertGone(byText_TurningOn);
//                }
//            }
//        };

        boolean isOn = ((LocationManager) main.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled(LocationManager.GPS_PROVIDER);
        if (isOn == switchState.equals(ON)) {
            return;
        }

        util.openPhoneSettings(EPhoneSettings.LOCATION);

        UiObject switchGPS = device.findObject(new UiSelector().className("android.widget.Switch"));

        try {
            switch (switchState) {
                case ON:
                    if (!switchGPS.isChecked())
                        switchGPS.click();
                    break;
                case OFF:
                    if (switchGPS.isChecked())
                        switchGPS.click();
            }
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
        }

//        closeDialog.run();
        uiGoBackToApp(waitForAppVisible);
        waitForOsSetGps(switchState.equals(ON));
    }

    protected void uiGsmDataSwitch(SwitchState switchState) {
        final boolean isVisible = appStateSpy.isAppVisible();

        TelephonyManager telephonyManager = ((TelephonyManager) main.getSystemService(Context.TELEPHONY_SERVICE));
        boolean isOn;
        if (Build.VERSION.SDK_INT < 26)
            isOn = (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                    && (telephonyManager.getDataState() != TelephonyManager.DATA_DISCONNECTED);
        else
            isOn = telephonyManager.isDataEnabled();

        if (isOn == switchState.equals(ON))
            return;

        util.openPhoneSettings(EPhoneSettings.MOBILE_DATA);

        if (isSdkVersionMin(28)) {
            uiWaitClick_byTextsContained(true, true, "Network & internet");
            uiWaitClick_byTextsContained(true, true, "obile network");
        } else if (isSdkVersionMin(26)) {
            uiWaitClick_byTextsContained(true, true, "ata usage");
            uiWaitClick_byTextsContained(true, true, "ata usage");
        } else {
            uiWaitClick_byTextsContained(true, true, "ata usage");
        }

        UiObject switchGSM = device.findObject(new UiSelector().className("android.widget.Switch"));

        try {
            switch (switchState) {
                case ON:
                    if (!switchGSM.isChecked())
                        switchGSM.click();
                    break;
                case OFF:
                    if (switchGSM.isChecked())
                        switchGSM.click();
                    break;
            }
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
            fail();
        }

//        if (!isSdkVersionExactly(28))  nie: 24,25,26,28,29,30
//        uiWaitClick_byTextsContained(false, false, "OK");

        uiGoBackToApp(isVisible);
    }

    protected void uiWifiSwitch(SwitchState switchState) {
        final boolean waitForAppVisible = appStateSpy.isAppVisible();

        boolean isOn = ((WifiManager) main.getSystemService(Context.WIFI_SERVICE)).isWifiEnabled();
        if (isOn == switchState.equals(ON))
            return;

        util.openPhoneSettings(EPhoneSettings.WIFI);

        deviceWaitForVisible(By.clazz("android.widget.Switch"));
        UiObject switchWIFI = device.findObject(new UiSelector().className("android.widget.Switch"));

        try {
            switch (switchState) {
                case ON:
                    if (!switchWIFI.isChecked())
                        switchWIFI.click();
                    break;
                case OFF:
                    if (switchWIFI.isChecked())
                        switchWIFI.click();
                    break;
            }
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
        }

        uiGoBackToApp(waitForAppVisible);
    }

    protected UiObject uiOpenPermissions() throws UiObjectNotFoundException {

        UiObject perm = device.findObject(new UiSelector()
                .resourceId("android:id/list")).getChild(new UiSelector().index(3));

        if (perm == null)
            throw new UiObjectNotFoundException("Application cannot be found in Recent Apps");

        return perm;
    }


    /**
     * WAIT FOR
     */
    // =============================================================================================
    protected Boolean deviceWaitForVisible(BySelector bySelector) {
        return device.wait(Until.hasObject(bySelector), waitTimeMs());
    }

    protected Boolean deviceWaitForGone(BySelector bySelector) {
        return device.wait(Until.gone(bySelector), waitTimeMs());
    }

    protected Boolean deviceWaitForGone(BySelector bySelector, int waitTimeMs) {
        return device.wait(Until.gone(bySelector), waitTimeMs);
    }

    protected void uiWaitAssertAppVisible() {
        assertTrue(uiWaitIsAppVisible());
    }

    protected void uiWaitAssertVisible(@NotNull BySelector bySelector) {
        assertTrue(deviceWaitForVisible(bySelector));
    }

    protected void uiWaitAssertGone(BySelector bySelector) {
        assertTrue(deviceWaitForGone(bySelector));
    }

    protected void uiWaitAssertGone(BySelector bySelector, int waitTimeMs) {
        assertTrue(deviceWaitForGone(bySelector, waitTimeMs));
    }

//    protected void uiWaitAssertVisibleTextsContained(@NotNull String... texts) {
//        boolean success = false;
//        for (String tx : texts) {
//            if (deviceWaitForVisible(uiByTextContains(tx)))
//                success = true;
//        }
//        assertTrue(success);
//    }
//
//    protected void uiWaitAssertVisibleTextIdsContained(int... textIds) {
//        boolean success = false;
//        for (int txId : textIds) {
//            if (deviceWaitForVisible(uiByTextContainsId(txId)))
//                success = true;
//        }
//        assertTrue(success);
//    }
//
//    protected void uiWaitAssertGoneByTextsContained(@NotNull String... texts) {
//        boolean success = false;
//        for (String tx : texts)
//            success |= deviceWaitForGone(uiByTextContains(tx)) != null;
//
//        assertTrue(success);
//    }


    /**
     * FIND UIOBJECTS
     */
    // =============================================================================================
    @Nullable
    protected UiObject2 uiWaitFindBy(BySelector bySelector) {
        assertTrue(deviceWaitForVisible(bySelector));
        return device.findObject(bySelector);
    }

    @Nullable
    protected List<UiObject2> uiWaitFindManyBy(BySelector bySelector) {
        assertTrue(deviceWaitForVisible(bySelector));
        return device.findObjects(bySelector);
    }

    @Nullable
    protected UiObject2 uiWaitFindByTextsContained(@NotNull String... buttonTexts) {
        for (String tx : buttonTexts)
            if (deviceWaitForVisible(uiByTextContains(tx)))
                return device.findObject(uiByTextContains(tx));
        fail();
        return null;
    }

    protected UiObject uiWaitFindButtonByResourceId(@NotNull String resourceId) throws UiObjectNotFoundException {
        UiObject button = device.findObject(new UiSelector()
                .resourceId(resourceId)
                .className("android.widget.Button"));

        if (button == null)
            throw new UiObjectNotFoundException("Cannot find state_list_button_main withSimple given resource id");

        return button;
    }


    /**
     * SELECTORS
     */
    // =============================================================================================
    protected BySelector uiByText(@NotNull String textStr) {
        return By.text(textStr);
    }

    protected BySelector uiByTextId(int textId) {
        return uiByText(stringRes(textId));
    }

    protected BySelector uiByTextContains(@NotNull String text) {
        return By.textContains(text);
    }

    protected BySelector uiByTextContainsId(int textId) {
        return uiByTextContains(stringRes(textId));
    }


    /**
     * CLICK SOMETHING
     */
    // =============================================================================================
    protected void uiWaitClick_textIdContains(int textId) {
        assertTrue(deviceWaitForVisible(uiByTextId(textId)));
        uiWaitFindBy(uiByTextContainsId(textId)).click();
    }

    protected void uiWaitClick_byTextsContained(boolean mustFindIt, boolean waitTillGone, @NotNull String... texts) {
        boolean hasIt = false;
        for (String tx : texts) {
            hasIt = deviceWaitForVisible(uiByTextContains(tx));
            if (hasIt) {
                uiWaitFindBy(uiByTextContains(tx)).click();
                if (waitTillGone)
                    device.waitForWindowUpdate(PACKAGE_NAME, waitTimeMs());
//                    uiWaitAssertGone(uiByTextContains(tx));
                break;
            }
        }
        if (mustFindIt)
            assertTrue(hasIt);
    }


    /**
     * NOTIFICATIONS
     */
    // =============================================================================================
    protected void uiWaitClick_Notification(int notifTextId) {
        openNotificationDrawer();
        assertTrue(uiWaitFindClickCheckGone_Notification(notifTextId));
    }

    protected void uiShowWaitClick_Notification(@NotNull Runnable showNotifRunnable,
                                                int notifTextId,
                                                @NotNull String resultText) {
        showNotifRunnable.run();
        uiWaitClick_Notification(notifTextId);

        uiWaitAssertVisible(uiByTextContains(resultText));
    }

    protected void uiShowWaitClick_Notification(@NotNull Runnable showNotifRunnable,
                                                int notifTextId,
                                                int resultTextId) {
        uiShowWaitClick_Notification(showNotifRunnable, notifTextId, stringRes(resultTextId));
    }

    protected void uiCheckShowCancelNotification(int notifTextId,
                                                 @NotNull Runnable showNotif,
                                                 @NotNull Runnable cancelNotif) {
        openNotificationDrawer();

        showNotif.run();
        assertTrue(deviceWaitForVisible(uiByTextId(notifTextId)));

        cancelNotif.run();
        uiWaitAssertGone(uiByTextContainsId(notifTextId));
    }

    protected void uiCheckTapNotifAndDialog(int notifTextId,
                                            @NotNull String buttonText,
                                            boolean closeDialog) {

        openNotificationDrawer();

        // we assume notifications are GROUPED
        // If notifications have been folded under "SmartLoc" title we need to unfold them.
        // Otherwise UiAutomator can find and click our text but it will not fire notification-click
        // event and the test will fail
        boolean found = false;
        if (isSdkVersionMin(24)) {
            ungroupNotifications();
            if (uiWaitFindClickCheckGone_Notification(notifTextId)) {
                // yes, they were, we check the result
                assertTrue(deviceWaitForVisible(uiByTextContains(buttonText)));
                found = true;
            }

            // no, notifications were NOT grouped, they ARE now, we UNGROUP them first this time
            if (!found)
                ungroupNotifications();
        }
        if (!found)
            assertTrue(uiWaitFindClickCheckGone_Notification(notifTextId));

        // the notification was clicked successfully - now we check the click result
        assertTrue(deviceWaitForVisible(uiByTextContains(buttonText)));

        if (closeDialog) {
            uiWaitAssertVisible(uiByTextContains(buttonText));
            uiWaitFindBy(uiByTextContains(buttonText)).click();
            uiWaitAssertGone(uiByTextContains(buttonText));
        }
    }

    private boolean uiWaitFindClickCheckGone_Notification(int notifTextId) {

        if (!deviceWaitForVisible(uiByTextId(notifTextId)))
            return false;

        // the notification is found - we click it
        try {
            if (isSdkVersionMax(26)) {
                UiObject2 notif = uiFindNotification_SDK_18_23(notifTextId);
                assertNotNull(notif);
                notif.click();
            } else {
                UiObject notif = uiFindNotification_SDK_24_up(notifTextId);
                assertNotNull(notif);
                notif.click();
            }
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
        }

        // check the notification brought proper text to front
        uiWaitAssertGone(uiByTextContainsId(notifTextId));

        return true;
    }

    protected void openNotificationDrawer() {
        device.openNotification();
        assertTrue(deviceWaitForVisible(By.pkg("com.android.systemui")));
        assertTrue(deviceWaitForVisible(By.res("com.android.systemui:id/notification_stack_scroller")));

        if (isSdkVersionMax(24)) {
            // for unknown reason UiAutomator fails to find objects in notification drawer unless
            // we open it again from home screen on emulator SDK 24
            device.pressBack();
            device.openNotification();
            assertTrue(deviceWaitForVisible(By.pkg("com.android.systemui")));
            assertTrue(deviceWaitForVisible(By.res("com.android.systemui:id/notification_stack_scroller")));
        }

        // leave time for OS to group/ungroup notifications on versions, where they get grouped
        // It seems that OS does it with some delay, so we must wait here for notification drawer
        // state to stabilize
        if (isSdkVersionMin(25))
            WaitingUtils.justBlockAndWait((int) (waitTimeMs() * 0.5), 300);
//            WaitingUtils.justBlockAndWait((int) (waitTimeMs() * 1.3), 300);
    }

    protected void ungroupNotifications() {
        if (isSdkVersionMax(24))
            return;

        final BySelector bySmartLoc = uiByText("SmartLoc");
        if (deviceWaitForVisible(bySmartLoc))
            uiWaitFindBy(bySmartLoc).click();
    }

    @Nullable
    protected UiObject uiFindNotification_SDK_24_up(int notifTextId) {
        /*
         * https://stackoverflow.com/questions/28444765/how-to-detect-headsup-notification-in-uiautomator
         * access Notification Center through resource id, package name, class name.
         * if you want to check resource id, package name or class name of the specific view
         * in the screen, run 'uiautomatorviewer' from command.
         */
        UiSelector notificationStackScrollerSelector = new UiSelector()
                .packageName("com.android.systemui")
                .resourceId("com.android.systemui:id/notification_stack_scroller");

        final UiSelector notificationSelector = new UiSelector()
                .className("android.widget.TextView");

        try {
//            UiObject notificationStackScrollerUiObject = device.findObject(notificationStackScrollerSelector);
//            assertTrue(notificationStackScrollerUiObject.exists());
//            notificationStackScrollerUiObject.getChild(notificationSelector.textContains(stringRes(notifTextId)));

            UiScrollable notificationStack = new UiScrollable(notificationStackScrollerSelector);
            assertTrue(notificationStack.waitForExists(waitTimeMs()));
//            notificationStack.scrollTextIntoView(stringRes(notifTextId));

            UiObject notif = notificationStack.getChildByText(notificationSelector, stringRes(notifTextId), true);
            return notif;

        } catch (UiObjectNotFoundException e) {
            return null;
        }
    }


    protected UiObject2 uiFindNotification_SDK_18_23(int notifTextId) {
//
//        UiSelector notificationStackScrollerSelector = new UiSelector()
//                .packageName("com.android.systemui")
//                .resourceId("com.android.systemui:id/notification_stack_scroller");
//
////        final UiSelector notificationSelector = new UiSelector()
////                .className("android.widget.TextView");
//
//        assertTrue(device.wait(Until.hasObject(By.res("com.android.systemui:id/notification_stack_scroller")), waitTimeMs()));
////        UiObject notificationStack = device.findObject(notificationStackScrollerSelector);
//        UiScrollable notificationScroll = new UiScrollable(notificationStackScrollerSelector);
//        try {
//            notificationScroll.scrollTextIntoView(stringRes(notifTextId));
//        } catch (UiObjectNotFoundException e) {
//            e.printStackTrace();
//        }

        //        assertTrue(notificationStack.exists());
//
//        try {
//            UiObject notif = notificationStack
//                    .getChild(notificationSelector.textContains(stringRes(notifTextId)));
//            assertNotNull(notif);
//            notif.click();
//            return;
//
//        } catch (UiObjectNotFoundException e) {
//            e.printStackTrace();
//        }

        return uiWaitFindBy(uiByTextContainsId(notifTextId));
//        UiObject2 notif = uiWaitFindByTextContainsId(notifTextId);
//        assertNotNull(notif);
//        return notif;
    }


    @NotNull
    protected String getGoogleGpsCancelText() {
        String cancelText;
        if (isSdkVersionExactly(27))
            cancelText = "CANCEL";
        else if (isSdkVersionExactly(23))
            cancelText = "NO THANKS";
        else
            cancelText = "THANKS";
        return cancelText;
    }

    protected boolean skipOnSdkVersionsUpTo(int version) {
        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        // This happens on emulators, to be checked whether will work properly on real device
        if (isSdkVersionMax(version) && isEmulator()) {
            MyLog.d(TAG, "Test skipped: UiAutomator never finds GoogleGpsDialog on SDK < " + version + 1);
            return true;
        }
        return false;
    }

    protected void setDialogStartTracking_delayedTime(int daysExpect, int hoursExpect, int minutesExpect) {
        viewWithId(R.id.dialog_tracking_spinner_days).perform(setNumberPickerValue(daysExpect));
        viewWithId(R.id.dialog_tracking_spinner_hours).perform(setNumberPickerValue(hoursExpect));
        viewWithId(R.id.dialog_tracking_spinner_minutes).perform(setNumberPickerValue(minutesExpect));
    }

    protected void uiWaitClickButtonCancel(@Nullable Integer dialogText) {
        if (dialogText != null)
            uiWaitAssertVisible(uiByTextId(dialogText));
        uiWaitClick_textIdContains(R.string.dialog_button_cancel);
    }

    protected void uiWaitClickButtonOk(@Nullable Integer dialogText) {
        if (dialogText != null)
            uiWaitAssertVisible(uiByTextId(dialogText));
        uiWaitClick_textIdContains(R.string.dialog_button_ok);
    }
}
