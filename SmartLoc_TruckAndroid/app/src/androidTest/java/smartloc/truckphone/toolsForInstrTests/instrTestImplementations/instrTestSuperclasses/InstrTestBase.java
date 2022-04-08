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
import androidx.test.uiautomator.SearchCondition;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiScrollable;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.R;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.utils.EPhoneSettings;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilStatic;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForServer.EEventReport;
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
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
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
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.reset;
import static smartloc.truckphone.globals.utils.UtilStatic.isSdkVersionExactly;
import static smartloc.truckphone.globals.utils.UtilStatic.isSdkVersionMax;
import static smartloc.truckphone.globals.utils.UtilStatic.isSdkVersionMin;
import static smartloc.truckphone.globals.utils.UtilStatic.minVersion_M;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PACKAGE_NAME;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.disableAnimationsOnEmulator;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTime;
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
    protected InstrTestMain mainSpy;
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
    protected Context context;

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
        mainSpy = (InstrTestMain) appGraph.main();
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
        mainStorage.getSharedPreferences().edit().clear();
        reqsStorage.getSharedPreferences().edit().clear();
        locStorage.getSharedPreferences().edit().clear();

        // stop MainLoop from showing reminders dialog at loop start
        mainLoopSpy.getTask(EMainTask.MAINLOOP_REMINDERS).setTimeNextRun(Integer.MAX_VALUE);

        cancelAllNotifications();

        reset(mainSpy, /*appStateSpy,*/ problemFixerSpy, eventReportSpy, locActivatorSpy,
                dialogsSpy, notificationsSpy, locTrackerSpy, mainLoopSpy, remindersSpy);
//        reset(mainSpy, mainLoopSpy, appStateSpy, problemFixerSpy, dialogsSpy, locTrackerSpy);

        // this must be done AFTER appStateSpy reset
        appStateSpy.killProblemsAll();

        appGraph.debugSettings().doDebugInit();

        // UiAutomator
        context = mainSpy;

        WaitingLock.activate();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(getInstrumentation());
    }

    @After
    public void tearDown() {
        // If exception was thrown by Espresso then here we may still have running WaitingThread
        WaitingUtils.killThread(waitingThread);
        WaitingLock.deactivate();
        device.pressHome();
    }

    public int nEventsScheduled(@NotNull EEventReport eEventReport) {
        int n = 0;
        for (PacketToServer packet : locStorage.getPacketsWaitingForPosition()) {
            final EPacketToServer ePacketToServer = packet.getEPacketToServer();
            if (ePacketToServer.getSymbol() == 'e')
                if (packet.getVars().get(0).equals(eEventReport.getSymbol()))
                    n++;
        }
        return n;
    }

    protected String stringRes(int stringId) {
        return mainSpy.getString(stringId);
    }


    /**
     * SET APP STATE
     */
    // =============================================================================================
    protected void cancelAllNotifications() {
        notifications.cancelAskReminders();
        notifications.cancelAskGps();
        notifications.cancelAskSwitchToGps();
        notifications.cancelAskTracking();
        notifications.cancelNewMessage();
        notifications.cancelNewOrder();
    }


    /**
     * CLICK VIEW
     */
    // =============================================================================================
    public void espressoClick_TextId(int textId) {
        viewWaitWithTextId(textId).perform(click());
    }


    /**
     * MAIN ACTIVITY TRACKING BUTTON
     */
    // =============================================================================================
    public void espressoAssertTrackingButtonColorOk() {
        espressoAssertTrackingButtonColor(R.color.background_button_main_ok);
    }

    public void espressoAssertTrackingButtonColorWarning() {
        espressoAssertTrackingButtonColor(R.color.background_button_main_warning);
    }

    public void espressoAssertTrackingButtonColorAlarm() {
        espressoAssertTrackingButtonColor(R.color.background_button_main_alarm);
    }

    private void espressoAssertTrackingButtonColor(int colorId) {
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
    public ViewAction setNumberPickerValue(final int num) {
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

    public ViewInteraction viewWithId(int viewId) {
        return onView(withId(viewId));
    }

    public ViewInteraction viewWithText_checkedIsShowing(@NotNull String... textOptions) {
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

    public ViewInteraction viewWaitWithTextId(int textId) {
        uiWaitForTextId(textId);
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

    public void assertNotExistsWithTextId(int textId) {
        viewWithTextId(textId).check(doesNotExist());
    }

    public void assertNotExistsWithText(@NotNull String text) {
        viewWithText(text).check(doesNotExist());
    }

    public ViewInteraction viewWaitWithProblem(@NotNull EProblem problem) {
        return viewWaitWithTextId(Objects.requireNonNull(problem.problemListTxt));
    }

    public ViewInteraction viewWithProblem(@NotNull EProblem problem) {
        return viewWithTextId(Objects.requireNonNull(problem.problemListTxt));
    }

    @NotNull
    private ViewInteraction viewWithTextId(int textId) {
        return onView(withText(textId));  // .inRoot(isDialog());
    }

    @NotNull
    private ViewInteraction viewWithText(@NotNull String text) {
        return onView(withText(text));  // .inRoot(isDialog());
    }

    @NotNull
    public ViewAssertion isShowing() {
        return matches(isDisplayed());
    }

    @NotNull
    public ViewAssertion isNotShowing() {
        return matches(not(isDisplayed()));
    }

    /**
     * Make sure it works !
     */
    public void espressoCheck_NotShowing_ByTextId(int textId) {
        ViewInteraction viewInteraction = viewWithTextId(textId);
        try {
            viewInteraction.check(doesNotExist());
        } catch (Exception e) {
            viewInteraction.check(isNotShowing());
        }
    }

    public void espressoClick_checkNotShowing_ByTextIds(int... textIds) {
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

    public void selectSpinnerInDialog(int spinnerId, String selectText) {
        viewWithId(spinnerId).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(selectText)))
                .inRoot(isPlatformPopup())
                .perform(click());
        onView(withId(spinnerId)).check(matches(withSpinnerText(containsString(selectText))));
    }

    public boolean isNotifShowing(Integer notifId) {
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
                .requireNonNull(context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME))
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

        context.startActivity(intent);

        uiWaitForApp();
    }

    protected boolean uiIsAppVisible() {
        waitingThread_A = WaitingUtils.justStartWaitingWithTask(
                3,  // it's only to try several times - the real timeout goes on in device.wait()
                1,  // it's only to try several times - the real timeout goes on in device.wait()
                () -> device.wait(
                        Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)),
                        waitTime()));
        WaitingUtils.joinWaitingThread(waitingThread_A);

        return device.wait(
                Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)),
                waitTime());
    }

    protected void uiGoToBackground_AndBackToTop() {
        device.pressHome();
        uiReturnToApplicationFromRecent();
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
    }

    public void uiReturnToApplicationFromRecent() {

        try {
            device.pressRecentApps();
            device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), waitTime());
            device.pressKeyCode(KeyEvent.KEYCODE_APP_SWITCH);

            // ALTERNATIVE SOLUTION
//            if (UtilStatic.minVersion_P()) {
//                Point point = device.getDisplaySizeDp();
//                device.click(point.x, point.y);
////            device.click(device.getDisplayWidth() / 2, device.getDisplayHeight() / 2);}
//
//            } else {
//                uiFindAppInRecentApps(device, APP_NAME).click();
//            }

        } catch (RemoteException e) {
//        } catch (RemoteException | UiObjectNotFoundException e) {
            e.printStackTrace();
        }
    }


    /**
     * SET THE PHONE
     */
    // =============================================================================================
    private void uiGoBackToApp(boolean waitForAppVisible) {
        uiLaunchApp();
//        for (int i = 0; i < nPressBack; i++)
//            device.pressBack();
//        if (uiWaitForTextsContained("Improve location"))
//            device.pressBack();
        if (waitForAppVisible)
            uiWaitForApp();
    }

    protected void realToggleGps(boolean on) {
        ((InstrTestLocationManager) locationManagerSpy).useRealLocationManager(mainSpy);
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
        int n = waitTime() / interval;
        for (int i = 0; i < n; i++)
            if (appStateSpy.isGpsOn() == gpsActive)
                break;
            else
                WaitingUtils.justBlockAndWait(interval, interval);
    }

    protected void uiGpsSwitch(@NotNull SwitchState switchState) {
        final boolean waitForAppVisible = appStateSpy.isAppVisible();

        boolean isOn = ((LocationManager) mainSpy.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled(LocationManager.GPS_PROVIDER);
        if (isOn == switchState.equals(ON))
            return;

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

        uiGoBackToApp(waitForAppVisible);
        waitForOsSetGps(switchState.equals(ON));
    }

    protected void uiGsmDataSwitch(SwitchState switchState) {
        final boolean isVisible = appStateSpy.isAppVisible();

        TelephonyManager telephonyManager = ((TelephonyManager) mainSpy.getSystemService(Context.TELEPHONY_SERVICE));
        boolean isOn;
        if (Build.VERSION.SDK_INT < 26)
            isOn = (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                    && (telephonyManager.getDataState() != TelephonyManager.DATA_DISCONNECTED);
        else
            isOn = telephonyManager.isDataEnabled();
        if (isOn == switchState.equals(ON))
            return;

        util.openPhoneSettings(EPhoneSettings.MOBILE_DATA);

        List<UiObject2> switchList;
        UiObject2 switchGSM;

        if (isSdkVersionMin(28)) {
            uiClick_byTextContains(true, true, "Network & internet");
            uiClick_byTextContains(true, true, "obile network");
        } else {
            uiClick_byTextContains(true, true, "ata usage");
        }

        switchList = device.findObjects(By.clazz("android.widget.Switch"));
        if (switchList.size() == 0)
            switchList = device.findObjects(By.res("com.android.settings:id/switchWidget"));
        switchGSM = switchList.get(0);

        switch (switchState) {
            case ON:
                if (!switchGSM.isChecked())
//                if (switchGSM.getText().equals("OFF") || !switchGSM.isChecked())
                    switchGSM.click();
                break;
            case OFF:
                if (switchGSM.isChecked())
//                if (switchGSM.getText().equals("ON") || switchGSM.isChecked())
                    switchGSM.click();
                break;
        }

//        if (!isSdkVersionExactly(28))
        uiClick_byTextContains(false, true, "OK");

        uiGoBackToApp(isVisible);
    }

    protected void uiWifiSwitch(SwitchState switchState) {
        final boolean waitForAppVisible = appStateSpy.isAppVisible();

        boolean isOn = ((WifiManager) mainSpy.getSystemService(Context.WIFI_SERVICE)).isWifiEnabled();
        if (isOn == switchState.equals(ON))
            return;

        util.openPhoneSettings(EPhoneSettings.WIFI);

        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), waitTime());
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

    public UiObject uiOpenPermissions() throws UiObjectNotFoundException {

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
    protected void uiWaitForApp() {
        assertTrue(uiIsAppVisible());
    }

    protected void uiWaitForText(@NotNull String text) {
        assertTrue(device.wait(Until.hasObject(uiSelectByText(text)), waitTime()));
    }

    protected void uiWaitForTextId(int textId) {
        assertTrue(device.wait(Until.hasObject(uiSelectByTextId(textId)), waitTime()));
    }

    protected void uiWaitForTextContains(@NotNull String text) {
        assertTrue(device.wait(uiSearchUntilHasByTextContains(text), waitTime()));
    }

    protected void uiWaitForTextContainsId(int textId) {
        assertTrue(device.wait(Until.hasObject(uiSelectByTextContainsId(textId)), waitTime()));
//        assertTrue(device.wait(Until.hasObject(By.textContains(stringRes(textId))), waitTime()));
    }

    private void uiWaitForTextsContained(@NotNull String... buttonTexts) {
        boolean success = false;
        for (String tx : buttonTexts) {
            if (device.wait(uiSearchUntilHasByTextContains(tx), waitTime()))
                success = true;
        }
        assertTrue(success);
    }

    private void uiWaitUntilGoneByTextContains(@NotNull String... buttonTexts) {
        boolean success = false;
        for (String tx : buttonTexts)
            success |= device.wait(uiSearchUntilGoneByTextContains(tx), waitTime()) != null;

        assertTrue(success);
    }


    /**
     * FIND UIOBJECTS
     */
    // =============================================================================================
    @Nullable
    private UiObject2 uiFindByTextsContained(@NotNull String... buttonTexts) {
        for (String tx : buttonTexts) {
            if (device.wait(uiSearchUntilHasByTextContains(tx), waitTime()))
                return device.findObject(uiSelectByTextContains(tx));
        }
        return null;
    }

    @Nullable
    private UiObject2 uiFindByTextContains(@NotNull String buttonText) {
        assertTrue(device.wait(uiSearchUntilHasByTextContains(buttonText), waitTime()));
        return device.findObject(uiSelectByTextContains(buttonText));
    }

    public UiObject uiFindButtonByResourceId(@NotNull String resourceId) throws UiObjectNotFoundException {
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
    protected BySelector uiSelectByText(@NotNull String textStr) {
        return By.text(textStr);
    }

    protected BySelector uiSelectByTextId(int textId) {
        return uiSelectByText(stringRes(textId));
    }

    protected BySelector uiSelectByTextContains(@NotNull String text) {
        return By.textContains(text);
    }

    protected BySelector uiSelectByTextContainsId(int textId) {
        return uiSelectByTextContains(stringRes(textId));
    }


    /**
     * SEARCH CONDITIONS
     */
    // =============================================================================================
    @NotNull
    protected SearchCondition<Boolean> uiSearchUntilHasByTextContains(@NotNull String text) {
        return Until.hasObject(uiSelectByTextContains(text));
    }

    @NotNull
    protected SearchCondition<Boolean> uiSearchUntilHasByTextContainsId(int textId) {
        return Until.hasObject(uiSelectByTextContainsId(textId));
    }

    @NotNull
    protected SearchCondition<Boolean> uiSearchUntilGoneByTextContains(@NotNull String text) {
        return Until.gone(uiSelectByTextContains(text));
    }

    @NotNull
    protected SearchCondition<Boolean> uiSearchUntilGoneByTextContainsId(int textId) {
        return Until.gone(uiSelectByTextContainsId(textId));
    }


    /**
     * CLICK SOMETHING
     */
    // =============================================================================================
    protected void uiClick_textIdContains(int textId) {
        assertTrue(device.wait(uiSearchUntilHasByTextContainsId(textId), waitTime()));
        device.findObject(uiSelectByTextContainsId(textId)).click();
    }

    protected boolean uiClick_byTextContains(boolean mustFindIt, boolean waitTillGone, @NotNull String... texts) {
        UiObject2 object = uiFindByTextsContained(texts);
        boolean hasIt = object != null;
        if (mustFindIt)
            assertTrue(hasIt);
        if (hasIt)
            object.click();
        if (waitTillGone)
            uiWaitUntilGoneByTextContains(texts);
        return hasIt;
    }


    /**
     * NOTIFICATIONS
     */
    // =============================================================================================
    protected void uiCheckTapNotification(@NotNull Runnable showNotifRunnable,
                                          int notifTextId,
                                          int resultTextId) {
        uiCheckTapNotification(showNotifRunnable, notifTextId, stringRes(resultTextId));
    }

    protected void uiCheckTapNotification(@NotNull Runnable showNotifRunnable,
                                          int notifTextId,
                                          @NotNull String... resultTexts) {
        showNotifRunnable.run();
        uiClickNotification(notifTextId);

        uiWaitForTextsContained(resultTexts);
    }

    protected void uiCheckShowCancelNotification(int notifTextId,
                                                 @NotNull Runnable showNotif,
                                                 @NotNull Runnable cancelNotif) {
        openNotificationDrawer();

        showNotif.run();
        assertTrue(device.wait(uiSearchUntilHasByTextContainsId(notifTextId), waitTime()));

        cancelNotif.run();
        assertTrue(device.wait(uiSearchUntilGoneByTextContainsId(notifTextId), waitTime()));
    }

    protected void uiClickNotification(int notifTextId) {
        assertTrue(uiClickNotificationWithGroupOption(notifTextId, false));
    }

    protected void uiCheckTapNotifAndDialog(int notifTextId,
                                            @NotNull String buttonText,
                                            boolean closeDialog) {

        // we assume notifications are GROUPED
        if (uiClickNotificationWithGroupOption(notifTextId, true)) {
            // yes, they were, we check the result
            assertTrue(device.wait(uiSearchUntilHasByTextContains(buttonText), waitTime()));
            return;
        }

        // no, notifications were NOT grouped, they ARE now, we UNGROUP them first this time
        assertTrue(uiClickNotificationWithGroupOption(notifTextId, true));

        // the notification was clicked successfully - now we check the click result
        assertTrue(device.wait(uiSearchUntilHasByTextContains(buttonText), waitTime()));

        if (closeDialog) {
            uiFindByTextContains(buttonText).click();
            uiWaitUntilGoneByTextContains(buttonText);
        }
    }

    private boolean uiClickNotificationWithGroupOption(int notifTextId, boolean ungroupMulti) {
        openNotificationDrawer();

        if (ungroupMulti) {
            // If notifications have been folded under "SmartLoc" title we need to unfold them.
            // Otherwise UiAutomator can find and click our text but it will not fire notification-click
            // event and the test will fail
            ungroupNotifications();
        }
        // NEVER remove this line - UiAutomator and emulators are not stable then, can fail finding the object
        if (!device.wait(Until.hasObject(uiSelectByTextContainsId(notifTextId)), waitTime()))
            // the notification was not found
            return false;

        // the notification is found - we click it
        if (isSdkVersionMax(27))
            uiClickNotification_SDK_18_27(notifTextId);
        else
            uiClickNotification_SDK_28_max(notifTextId);

        // check the notification brought proper text to front
        assertTrue(device.wait(uiSearchUntilGoneByTextContainsId(notifTextId), waitTime()));

        return true;
    }

    protected void ungroupNotifications() {
        UiObject2 groupedNotifications = device.findObject(By.text("SmartLoc"));
        if (null != groupedNotifications)
            groupedNotifications.click();
    }

    private void openNotificationDrawer() {
        device.openNotification();
        assertTrue(device.wait(Until.hasObject(By.pkg("com.android.systemui")), waitTime()));
        assertTrue(device.wait(Until.hasObject(By.res("com.android.systemui:id/notification_stack_scroller")), waitTime()));

        if (isSdkVersionExactly(24)) {
            // for unknown reason UiAutomator fails to find objects in notification drawer unless
            // we open it again from home screen on emulator, SDK 24
            device.pressHome();
            device.openNotification();
            assertTrue(device.wait(Until.hasObject(By.pkg("com.android.systemui")), waitTime()));
            assertTrue(device.wait(Until.hasObject(By.res("com.android.systemui:id/notification_stack_scroller")), waitTime()));
        }
    }

    protected void uiClickNotification_SDK_28_max(int notifTextId) {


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
            assertTrue(notificationStack.exists());
            UiObject notif = notificationStack.getChildByText(notificationSelector, stringRes(notifTextId), true);
            assertNotNull(notif);
            notif.click();

        } catch (UiObjectNotFoundException e) {
            throw MException.get(EInstrTestException.VIEW_NOT_FOUND, TAG);
        }
    }


    protected void uiClickNotification_SDK_18_27(int notifTextId) {

//        UiSelector notificationStackScrollerSelector = new UiSelector()
//                .packageName("com.android.systemui")
//                .resourceId("com.android.systemui:id/notification_stack_scroller");
//
//        final UiSelector notificationSelector = new UiSelector()
//                .className("android.widget.TextView");
//
//        assertTrue(device.wait(Until.hasObject(By.res("com.android.systemui:id/notification_stack_scroller")), waitTime()));
//        UiObject notificationStack = device.findObject(notificationStackScrollerSelector);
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

        UiObject2 notif = device.findObject(uiSelectByTextContainsId(notifTextId));
        assertNotNull(notif);
        notif.click();
    }


    @NotNull
    protected String getGoogleGpsCancelText() {
        String cancelText;
        if (UtilStatic.isSdkVersionMin(28))
            cancelText = "THANKS";
        else
            cancelText = "CANCEL";
        return cancelText;
    }
}
