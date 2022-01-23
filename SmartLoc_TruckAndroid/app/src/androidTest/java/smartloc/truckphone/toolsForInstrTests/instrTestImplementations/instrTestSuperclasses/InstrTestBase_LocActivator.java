package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.content.Intent;

import org.jetbrains.annotations.NotNull;

import java.sql.Date;

import lombok.Builder;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.view.ActvMain;

import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_TRACKING_ON_BUT_HAS_PROBLEMS;
import static smartloc.truckphone.info.infoForServer.EEventReport.TRACKING_OFF;
import static smartloc.truckphone.info.infoForServer.EEventReport.TRACKING_ON;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.AUTOSTART_TRACKING;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justBlockAndWait;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingButtonColorAlarm;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingButtonColorOk;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingButtonColorWarning;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.checkEspresso_NotShowing_ByText;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.checkEspresso_NotShowing_ByTextId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_Problem;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_Text;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_TextId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_ViewId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.isShowing;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithTextId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithText_checkedIsShowing;

public class InstrTestBase_LocActivator extends InstrTestBase {

    // DO IT IN ESPRESSO - but then you must
    // - mock gps-on / off
    // - only test calls to Notifications - never actual notifications shown / cancelled / clicked
    // (Otherwise you must run it on UiAutomator. The tests will be faster. AppState gps on / off
    // and Notifications are tested separately in full.)

    // METHOD_WITH - variables
    // - tracking on / off
    // - GPS on / off
    // - locating available / notAvailable
    // - app visible / notVisible

    // METHOD_WHEN - Actions
    // - click button "Tracking" -> enable now
    // - click button "Tracking" -> enable later
    // - click button "Tracking" -> disable and start later
    // - MainLoop tracking-auto-activation
    // - Reminders / DialogFragProblems_EnableTracking fix tracking off
    // - Notifications turn tracking on
    // - Notifications turn GPS on

    // METHOD_THEN_UI - UI elements influenced
    // - notification show-cancel
    // - Google dialog turn-on-GPS
    // - dialog fix-tracking-problems
    // - UI tracking button color (GREEN, YELLOW, RED)

    // METHOD_THEN_APPSTATE - app state elements influenced
    // - start / stop saving positions in LocStorage
    // - scheduleSendWithLocation / sendNowNoLocation EventReport packet
    // - save tracking-activation time in LocStorage
    // - MainLoop tracking-auto-activation on / off
    // - MainLoop tracking-auto-activation on time

    // METHOD_THEN_HTTP - resulting http actions
    // - EventReport TRACKING_ON
    // - EventReport TRACKING_OFF

    private int nLocTrackerStart, nLocTrackerStop;
    private int nMainLoopTrackAutoActivation_Enable, nMainLoopTrackAutoActivation_Disable;
    private int nScheduleEventReport_TRACKING_ON, nScheduleEventReport_TRACKING_OFF;


    /**
     * WITH method
     */
    // =============================================================================================
    @Builder
    public static class WithState {
        @Builder.Default public final Boolean trackingOn = null;
        @Builder.Default public final Boolean gpsOn = null;
        @Builder.Default public final Boolean locAvailableOtherwise = null;
        @Builder.Default public final Boolean appVisible = null;

        public void verifyMe() {
            assert trackingOn != null;
            assert gpsOn != null;
            assert locAvailableOtherwise != null;
            assert appVisible != null;
        }
    }

    protected void withSimple(boolean gpsOn, boolean trackingOn, boolean locAvailableOtherwise, boolean appVisible) {
        with(WithState.builder()
                .gpsOn(gpsOn)
                .trackingOn(trackingOn)
                .locAvailableOtherwise(locAvailableOtherwise)
                .appVisible(appVisible)
                .build()
        );
    }

    protected void with(@NotNull WithState withState) {
        withState.verifyMe();

        mainLoopSpy.stop();
        locTrackerSpy.stop();

        appStateSpy.killProblemsAllExceptLeaveReal(EProblem.TRACKING_OFF);

        // TRACKING
        locStorage.setTrackingEnabled(withState.trackingOn);
        assertEquals(withState.trackingOn, appStateSpy.isTrackingOn());

        // GPS
        if (!withState.gpsOn) appStateSpy.makeProblem(EProblem.GPS_OFF);

        // OTHER PROBLEMS OF LOCATING
        if (!withState.locAvailableOtherwise)
            appStateSpy.prepProblemsLeaveOthers(makeProblemArr(EProblem.PERMISSION_LOC_OFF));

        // APP VISIBILITY
        if (!withState.appVisible) doReturn(false).when(appStateSpy).isAppVisible();


        infoSpy.trackingAskUpdateStatusNoDialog(null);


        // CHECK EVERYTHING IS SET PROPERLY
        assertEquals(withState.trackingOn, appStateSpy.isTrackingOn());
        assertEquals(!withState.trackingOn, appStateSpy.hasProblem(EProblem.TRACKING_OFF));
        // .....................................................................
        assertEquals(withState.gpsOn, appStateSpy.isGpsOn());
        assertEquals(!withState.gpsOn, appStateSpy.hasProblem(EProblem.GPS_OFF));
        // .....................................................................
        boolean locatingPossibleStill;
        final ProblemArr trackProblems = appStateSpy.checkForTrackingNow();
        if (trackProblems == null)
            locatingPossibleStill = true;
        else {
            ProblemArr exceptProblems = makeProblemArr();
            if (!withState.trackingOn) exceptProblems.add(EProblem.TRACKING_OFF);
            if (!withState.gpsOn) exceptProblems.add(EProblem.GPS_OFF);
            locatingPossibleStill = trackProblems.size() == exceptProblems.size()
                    && trackProblems.containsAll(exceptProblems);
        }
        assertEquals(withState.locAvailableOtherwise, locatingPossibleStill);
        assertEquals(!withState.locAvailableOtherwise, appStateSpy.hasProblem(EProblem.PERMISSION_LOC_OFF));
        // .....................................................................
        assertEquals(withState.appVisible, appStateSpy.isAppVisible());


        // .....................................................................
        mainLoopSpy.startTaskLoop(null);
        locTrackerSpy.startTaskLoop(null);

        // wait for loops start before resetting them
        final int delayInstant = (int) config.DELAY_INSTANT_RUN_ONCE;
        justBlockAndWait(delayInstant * 2, delayInstant);

        reset(mainLoopSpy, locTrackerSpy, notificationsSpy, dialogsSpy, googleGpsOnDialogSpy);

        nLocTrackerStart = nLocTrackerStop = 0;
        nMainLoopTrackAutoActivation_Enable = nMainLoopTrackAutoActivation_Disable = 0;
        nScheduleEventReport_TRACKING_ON = nScheduleEventReport_TRACKING_OFF = 0;

    }


    /**
     * WHEN methods - actions
     */
    // =============================================================================================
    protected void clickNotifAskGps() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_turn_on_gps), R.id.action_turn_on_gps);
        ((BaseActivity) visibilityChecker.getActivity()).onNewIntent(intent);
        viewWithId(R.id.activity_main).check(isShowing());
    }

    protected void clickNotifAskSwitchToGps() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_switch_to_gps), R.id.action_switch_to_gps);
        ((BaseActivity) visibilityChecker.getActivity()).onNewIntent(intent);
        viewWithId(R.id.activity_main).check(isShowing());
    }

    protected void clickNotifAskTracking() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_turn_on_tracking), R.id.action_turn_on_tracking);
        ((BaseActivity) visibilityChecker.getActivity()).onNewIntent(intent);
        viewWithId(R.id.activity_main).check(isShowing());
    }


    // Toggle tracking button
    protected void clickButtonTrackingToggle() {
        viewWithId(R.id.activity_main).check(isShowing());
        clickEspresso_ViewId(R.id.button_tracking);
    }


    // GoogleGpsOn dialog
    protected void clickGoogleGpsOn_TurnOn() {
        clickEspresso_Text("Ok", "OK");
    }

    protected void clickGoogleGpsOn_Cancel() {
        assertGoogleGpsOnDialog_Showing();
        clickEspresso_Text("Thanks", "THANKS");
    }


    // Tracking start dialog
    protected void clickDialogTrackingStart_Now() {
        assertTrackingStartDialog_Showing();
        clickEspresso_TextId(R.string.dialog_tracking_start_button_start_now);
        assertTrackingStartDialog_NotShowing();
    }

    protected void clickDialogTrackingStart_Later() {
        assertTrackingStartDialog_Showing();
        clickEspresso_TextId(R.string.dialog_tracking_start_button_start_delayed);
        assertTrackingStartDialog_NotShowing();
    }

    protected void clickDialogTrackingStart_Cancel() {
        assertTrackingStartDialog_Showing();
        clickEspresso_TextId(R.string.dialog_button_cancel);
        assertTrackingStartDialog_NotShowing();
    }


    // Tracking stop dialog
    protected void clickDialogTrackingStop_Stop() {
        assertTrackingStopDialog_Showing();
        clickEspresso_TextId(R.string.dialog_tracking_stop_button_stop);
        assertTrackingStopDialog_NotShowing();
    }

    protected void clickDialogTrackingStop_Cancel() {
        assertTrackingStopDialog_Showing();
        clickEspresso_TextId(R.string.dialog_tracking_stop_button_dont_stop);
        assertTrackingStopDialog_NotShowing();
    }

    protected void clickFixProblem(@NotNull EProblem problem) {
        viewWithId(R.id.dialog_problem_multi_fix).check(isShowing());
        clickEspresso_Problem(problem);
    }

    protected void mainLoopActivateTracking() {
        locStorage.setTrackingAutoActivateDate(new Date(0, 0, 0));
        mainLoopSpy.enableTaskSingleRun(AUTOSTART_TRACKING, true, true);
    }


    /**
     * THEN UI - UI elements changes assertions
     */
    // =============================================================================================
    protected void assertUiCalls(
            @NotNull AssertNotifications assertNotifications,
            @NotNull AssertDialogs assertDialogs) {

        assertNotifications.verifyMe();
        assertDialogs.verifyMe();

        // NOTIFICATIONS
        verify(notificationsSpy, times(assertNotifications.notifAskGps_ShownTimes)).showAskGps();
        verify(notificationsSpy, times(assertNotifications.notifAskGps_CancelledTimes)).cancelAskGps();

        verify(notificationsSpy, times(assertNotifications.notifSwitchToGps_ShownTimes)).showAskSwitchToGps();
        verify(notificationsSpy, times(assertNotifications.notifSwitchToGps_CancelledTimes)).cancelAskSwitchToGps();

        verify(notificationsSpy, times(assertNotifications.notifAskTracking_ShownTimes)).showAskTracking();
        verify(notificationsSpy, times(assertNotifications.notifAskTracking_CancelledTimes)).cancelAskTracking();


        // DIALOGS
        verify(googleGpsOnDialogSpy, times(assertDialogs.googleGpsOn_GeneralIfTracking_ShownTimes)).googleAskGpsOn(
                eq(R.string.dialog_enable_tracking_general), anyInt(), eq(DIALOG_IF_TRACKING_ON_BUT_HAS_PROBLEMS));
        verify(googleGpsOnDialogSpy, times(assertDialogs.googleGpsOn_General_ShownTimes)).googleAskGpsOn(
                eq(R.string.dialog_enable_tracking_general), anyInt(), eq(DIALOG_IF_HAS_PROBLEMS));
        verify(googleGpsOnDialogSpy, times(assertDialogs.googleGpsOn_FixOther_ShownTimes)).googleAskGpsOn(
                eq(R.string.dialog_enable_tracking_fix_other_problems), anyInt(), eq(DIALOG_IF_HAS_PROBLEMS));
        verify(googleGpsOnDialogSpy, times(assertDialogs.googleGpsOn_LaterExceptTracking_ShownTimes)).googleAskGpsOn(
                eq(R.string.dialog_enable_tracking_later), anyInt(), eq(DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF));

        verify(dialogsSpy, times(assertDialogs.askFixTrackingGeneral_ShownTimes))
                .askEnableTracking(anyBoolean(), eq(R.string.dialog_enable_tracking_general), anyInt());
        verify(dialogsSpy, times(assertDialogs.askFixTrackingDuringOrder_ShownTimes))
                .askEnableTracking(anyBoolean(), eq(R.string.dialog_enable_tracking_during_order), anyInt());
        verify(dialogsSpy, times(assertDialogs.askFixTrackingFixOtherProblems_ShownTimes))
                .askEnableTracking(anyBoolean(), eq(R.string.dialog_enable_tracking_fix_other_problems), anyInt());
        verify(dialogsSpy, times(assertDialogs.askFixTrackingLater_ShownTimes))
                .askEnableTracking(anyBoolean(), eq(R.string.dialog_enable_tracking_later), anyInt());

        verify(dialogsSpy, times(assertDialogs.locTrackerStart_ShownTimes)).dlgLocTrackerStart();
        verify(dialogsSpy, times(assertDialogs.locTrackerStop_ShownTimes)).dlgLocTrackerStop();
        verify(dialogsSpy, times(assertDialogs.reminders_ShownTimes)).askReminders();
    }

    
    // NOTIFICATIONS
    @Builder
    public static class AssertNotifications {
        @Builder.Default final Integer notifAskGps_ShownTimes = null;
        @Builder.Default final Integer notifAskGps_CancelledTimes = null;
        @Builder.Default final Integer notifAskTracking_ShownTimes = null;
        @Builder.Default final Integer notifAskTracking_CancelledTimes = null;
        @Builder.Default final Integer notifSwitchToGps_ShownTimes = null;
        @Builder.Default final Integer notifSwitchToGps_CancelledTimes = null;

        public void verifyMe() {
            assert notifAskGps_ShownTimes != null;
            assert notifAskGps_CancelledTimes != null;
            assert notifAskTracking_ShownTimes != null;
            assert notifAskTracking_CancelledTimes != null;
            assert notifSwitchToGps_ShownTimes != null;
            assert notifSwitchToGps_CancelledTimes != null;
        }
    }

    protected void assertNotifAskGps_ShownTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).showAskGps();
    }

    protected void assertNotifAskTracking_ShownTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).showAskGps();
    }

    protected void assertNotifSwitchToGps_ShownTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).showAskSwitchToGps();
    }


    protected void assertNotifAskGps_CancelledTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).cancelAskGps();
    }

    protected void assertNotifAskTracking_CancelledTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).cancelAskGps();
    }

    protected void assertNotifSwitchToGps_CancelledTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).cancelAskSwitchToGps();
    }


    // DIALOGS
    @Builder
    public static class AssertDialogs {
        @Builder.Default final Integer googleGpsOn_General_ShownTimes = null;
        @Builder.Default final Integer googleGpsOn_GeneralIfTracking_ShownTimes = null;
        @Builder.Default final Integer googleGpsOn_FixOther_ShownTimes = null;
        @Builder.Default final Integer googleGpsOn_LaterExceptTracking_ShownTimes = null;
        @Builder.Default final Integer locTrackerStart_ShownTimes = null;
        @Builder.Default final Integer locTrackerStop_ShownTimes = null;
        @Builder.Default final Integer askFixTrackingGeneral_ShownTimes = null;
        @Builder.Default final Integer askFixTrackingDuringOrder_ShownTimes = null;
        @Builder.Default final Integer askFixTrackingLater_ShownTimes = null;
        @Builder.Default final Integer askFixTrackingFixOtherProblems_ShownTimes = null;
        @Builder.Default final Integer reminders_ShownTimes = null;

        public void verifyMe() {
            assert googleGpsOn_General_ShownTimes != null;
            assert googleGpsOn_GeneralIfTracking_ShownTimes != null;
            assert googleGpsOn_FixOther_ShownTimes != null;
            assert googleGpsOn_LaterExceptTracking_ShownTimes != null;
            assert locTrackerStart_ShownTimes != null;
            assert locTrackerStop_ShownTimes != null;
            assert askFixTrackingGeneral_ShownTimes != null;
            assert askFixTrackingDuringOrder_ShownTimes != null;
            assert askFixTrackingLater_ShownTimes != null;
            assert askFixTrackingFixOtherProblems_ShownTimes != null;
            assert reminders_ShownTimes != null;
        }
    }


    // Dialog Google Gps on
    protected void assertGoogleGpsOnDialog_Showing() {
        viewWithText_checkedIsShowing("thanks", "THANKS");
    }

    protected void assertGoogleGpsOnDialog_NotShowing() {
        checkEspresso_NotShowing_ByText("thanks", "THANKS");
    }


    // Dialog start-tracking
    protected void assertTrackingStartDialog_Showing() {
        viewWithId(R.id.dialog_tracking_start).check(isShowing());
    }

    protected void assertTrackingStartDialog_NotShowing() {
        viewWithId(R.id.dialog_tracking_start).check(doesNotExist());
    }


    // Dialog stop-tracking
    protected void assertTrackingStopDialog_Showing() {
        viewWithId(R.id.dialog_tracking_stop).check(isShowing());
    }

    protected void assertTrackingStopDialog_NotShowing() {
        viewWithId(R.id.dialog_tracking_stop).check(doesNotExist());
    }


    // Dialog fix-tracking-problems
    protected void assertAskFixTracking_General_Showing() {
        viewWithId(R.id.dialog_problem_multi_fix).check(isShowing());
        viewWithTextId(R.string.dialog_enable_tracking_general).check(isShowing());
    }

    protected void assertAskFixTracking_DuringOrder_Showing() {
        viewWithId(R.id.dialog_problem_multi_fix).check(isShowing());
        viewWithTextId(R.string.dialog_enable_tracking_during_order).check(isShowing());
    }

    protected void assertAskFixTracking_Later_Showing() {
        viewWithId(R.id.dialog_problem_multi_fix).check(isShowing());
        viewWithTextId(R.string.dialog_enable_tracking_later).check(isShowing());
    }

    protected void assertAskFixTracking_FixOtherProblems_Showing() {
        viewWithId(R.id.dialog_problem_multi_fix).check(isShowing());
        viewWithTextId(R.string.dialog_enable_tracking_fix_other_problems).check(isShowing());
    }

    protected void assertAskFixTracking_NotShowing() {
        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_general);
        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_during_order);
        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_later);
        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_fix_other_problems);
    }


    // Reminders
    protected void assertReminders_Showing() {
        viewWithTextId(R.string.dialog_reminders_with_problems).check(isShowing());
    }

    protected void assertReminders_NotShowing() {
        checkEspresso_NotShowing_ByTextId(R.string.dialog_reminders_with_problems);
    }


    // - UI tracking button color (GREEN, YELLOW, RED)
    // ...........................................................
    // methods ready in InstrTestUtils
    // - assertTrackingButtonColorOk
    // - assertTrackingButtonColorWarning
    // - assertTrackingButtonColorAlarm


    /**
     * THEN BACKEND - backend calls assertions
     */
    // =============================================================================================
    protected void assertBackendCalls(
            @NotNull AssertLocTracker assertLocTracker,
            @NotNull AssertMainLoop assertMainLoop,
            @NotNull AssertLocActivator assertLocActivator,
            @NotNull AssertSchedulerPositioned assertSchedulerPositioned) {

        assertLocTracker.verifyMe();
        assertMainLoop.verifyMe();
        assertLocActivator.verifyMe();
        assertSchedulerPositioned.verifyMe();

        // - start / stop saving positions in LocStorage
        // ...........................................................
        nLocTrackerStart += assertLocTracker.locTracker_StartedTimes;
        verify(locTrackerSpy, times(nLocTrackerStart)).startTaskLoop(nullable(ProblemArr.class));

        nLocTrackerStop += assertLocTracker.locTracker_StoppedTimes;
        verify(locTrackerSpy, times(nLocTrackerStop)).stop();


        // - scheduleSendWithLocation / sendNowNoLocation EventReport packet
        // ...........................................................
        nScheduleEventReport_TRACKING_ON += assertSchedulerPositioned.eventReport_TRACKING_ON_ScheduledTimes;
        verify(schedulerPositionedSpy, times(nScheduleEventReport_TRACKING_ON)).scheduleEventReport(TRACKING_ON);

        nScheduleEventReport_TRACKING_OFF += assertSchedulerPositioned.eventReport_TRACKING_OFF_ScheduledTimes;
        verify(schedulerPositionedSpy, times(nScheduleEventReport_TRACKING_OFF)).scheduleEventReport(TRACKING_OFF);


        // - save tracking-activation time in LocStorage
        // ...........................................................
        assertEquals(assertLocActivator.hasSavedTrackingAutoActivation, locStorage.getTrackingAutoActivateDate() > 0);


        // - MainLoop tracking-auto-activation on / off
        // ...........................................................
        nMainLoopTrackAutoActivation_Enable += assertMainLoop.mainLoopTrackAutoActivation_EnabledTimes;
        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Enable)).enableTaskSingleRun(eq(AUTOSTART_TRACKING), anyBoolean(), anyBoolean());

        nMainLoopTrackAutoActivation_Disable += assertMainLoop.mainLoopTrackAutoActivation_DisabledTimes;
        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Disable)).disableTask(AUTOSTART_TRACKING);
    }

    @Builder
    public static class AssertLocTracker {
        @Builder.Default public final Integer locTracker_StartedTimes = null;
        @Builder.Default public final Integer locTracker_StoppedTimes = null;

        public void verifyMe() {
            assert locTracker_StartedTimes != null;
            assert locTracker_StoppedTimes != null;
        }
    }

    @Builder
    public static class AssertLocActivator {
        @Builder.Default public final Boolean hasSavedTrackingAutoActivation = null;

        public void verifyMe() {
            assert hasSavedTrackingAutoActivation != null;
        }
    }

    @Builder
    public static class AssertMainLoop {
        @Builder.Default public final Integer mainLoopTrackAutoActivation_EnabledTimes = null;
        @Builder.Default public final Integer mainLoopTrackAutoActivation_DisabledTimes = null;

        public void verifyMe() {
            assert mainLoopTrackAutoActivation_EnabledTimes != null;
            assert mainLoopTrackAutoActivation_DisabledTimes != null;
        }
    }

    @Builder
    public static class AssertSchedulerPositioned {
        public final Integer eventReport_TRACKING_ON_ScheduledTimes;
        public final Integer eventReport_TRACKING_OFF_ScheduledTimes;

        public void verifyMe() {
            assertNotNull(eventReport_TRACKING_ON_ScheduledTimes);
            assertNotNull(eventReport_TRACKING_OFF_ScheduledTimes);
        }
    }


    /**
     * THEN FINAL APPLICATION STATE - left after the actions
     */
    // =============================================================================================
    @Builder
    public static class AssertFinalAppState {
        @Builder.Default public final Boolean isGpsOn = null;
        @Builder.Default public final Boolean isTrackingOn = null;
        @Builder.Default public final Boolean isProblemsTrackingFixed = null;
        @Builder.Default public final Boolean isLocTrackerRunning = null;
        @Builder.Default public final EColorTrackingButton colorToggleTrackingButton = null;
        @Builder.Default public final Boolean isSetAutoStartLocActivator = null;
        @Builder.Default public final Integer eventTrackingOn_ScheduledTimes = null;
        @Builder.Default public final Integer eventTrackingOff_ScheduledTimes = null;

        public void verifyMe() {
            assert isGpsOn != null;
            assert isGpsOn != null;
            assert isTrackingOn != null;
            assert isProblemsTrackingFixed != null;
            assert isLocTrackerRunning != null;
            assert colorToggleTrackingButton != null;
            assert isSetAutoStartLocActivator != null;
            assert eventTrackingOn_ScheduledTimes != null;
            assert eventTrackingOff_ScheduledTimes != null;
        }
    }

    protected void assertFinalApplicationState(@NotNull AssertFinalAppState assertFinalAppState) {
        assertFinalAppState.verifyMe();

        assertEquals(assertFinalAppState.isGpsOn, appStateSpy.isGpsOn());
        assertEquals(assertFinalAppState.isTrackingOn, appStateSpy.isTrackingOn());
        assertEquals(assertFinalAppState.isProblemsTrackingFixed, appStateSpy.checkForTrackingNow() == null);
        assertEquals(assertFinalAppState.isLocTrackerRunning, locReceiverSpy.isRunning());

        switch (assertFinalAppState.colorToggleTrackingButton) {
            case GREEN:
                assertTrackingButtonColorOk();
                break;
            case YELLOW:
                assertTrackingButtonColorWarning();
                break;
            case RED:
                assertTrackingButtonColorAlarm();
                break;
        }

        assertEquals(locStorage.getTrackingAutoActivateDate() > 0, assertFinalAppState.isSetAutoStartLocActivator);

        assertEquals(assertFinalAppState.eventTrackingOn_ScheduledTimes.intValue(), nEventsScheduled(TRACKING_ON));
        assertEquals(assertFinalAppState.eventTrackingOff_ScheduledTimes.intValue(), nEventsScheduled(TRACKING_OFF));
    }

    protected enum EColorTrackingButton {GREEN, YELLOW, RED}
}