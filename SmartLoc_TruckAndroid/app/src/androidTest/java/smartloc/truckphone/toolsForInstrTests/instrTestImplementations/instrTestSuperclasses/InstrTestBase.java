package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.app.NotificationManager;
import android.service.notification.StatusBarNotification;
import android.view.View;
import android.widget.NumberPicker;

import org.hamcrest.Matcher;
import org.jetbrains.annotations.NotNull;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;

import java.util.Objects;

import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.ViewAssertion;
import androidx.test.espresso.ViewInteraction;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.rule.GrantPermissionRule;
import smartloc.truckphone.R;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.dagger.AppGraph;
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
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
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
import static org.mockito.Mockito.reset;
import static smartloc.truckphone.globals.utils.UtilStatic.minVersion_M;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.disableAnimationsOnEmulator;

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


    /** SET APP STATE */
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
    public static void clickEspresso_TextId(int textId) {
//        viewWithTextId(textId).check(isShowing());
        viewWithTextId(textId).perform(click());
    }

    public static void clickEspresso_Text(@NotNull String... texts) {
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
     * DIALOG GOOGLE GPS START
     */
    // =============================================================================================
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
    // =============================================================================================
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
    // =============================================================================================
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

    public static ViewInteraction viewWithTextId(int textId) {
        return onView(withText(textId));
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
        boolean success = false;
        for (int id : textIds) {
            final ViewInteraction viewInteraction = viewWithTextId(id);
            try {
                viewInteraction.check(isShowing());
                viewInteraction.perform(click());
                checkEspresso_NotShowing_ByTextId(id);
                success = true;
                break;
            } catch (Exception e) {
                // no op
            }
        }
        assertTrue(success);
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

    public boolean isNotifShowing(Integer notifId) {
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

    protected void appKill() {
        mainLoopSpy.stop();
        instrTestLocationManagerSpy.testCrash();
        // we simulate app kill here - after it is recreated both LocReceivers will have their
        // isRunning = false, we simulate this here by legally stopping them
        locReceiverSpy.stopLoop();
    }
}
