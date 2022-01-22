package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.content.Intent;

import org.jetbrains.annotations.NotNull;
import org.junit.Before;

import java.sql.Date;

import lombok.Builder;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.view.ActvMain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForServer.EEventReport.TRACKING_OFF;
import static smartloc.truckphone.info.infoForServer.EEventReport.TRACKING_ON;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.AUTOSTART_TRACKING;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingButtonColorAlarm;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingButtonColorOk;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingButtonColorWarning;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.checkEspresso_NotShowing_ByText;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.checkEspresso_NotShowing_ByTextId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_Problem;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_TextId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_ViewId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.isShowing;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithText;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithTextId;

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

    @Override
    @Before
    public void setUp() {
        super.setUp();

        mainLoopSpy.startTaskLoop(null);
        locTrackerSpy.startTaskLoop(null);

        reset(mainLoopSpy,locTrackerSpy);

        nLocTrackerStart = nLocTrackerStop = 0;
        nMainLoopTrackAutoActivation_Enable = nMainLoopTrackAutoActivation_Disable = 0;
        nScheduleEventReport_TRACKING_ON = nScheduleEventReport_TRACKING_OFF = 0;
    }


    /**
     * WITH method
     */
    // =============================================================================================
    protected void with(boolean trackingOn, boolean gpsOn, boolean locAvailableOtherwise, boolean appVisible) {
        appStateSpy.killProblemsAllExceptLeaveReal(EProblem.TRACKING_OFF);

        // TRACKING
        locStorage.setTrackingEnabled(trackingOn);
        assertEquals(trackingOn, appStateSpy.isTrackingOn());

        // GPS
        if (!gpsOn) appStateSpy.makeProblem(EProblem.GPS_OFF);

        // OTHER PROBLEMS OF LOCATING
        if (!locAvailableOtherwise)
            appStateSpy.prepProblemsLeaveOthers(makeProblemArr(EProblem.PERMISSION_LOC_OFF));

        // APP VISIBILITY
        if (!appVisible) doReturn(false).when(appStateSpy).isAppVisible();


        infoSpy.trackingAskUpdateStatusNoDialog(null);


        // CHECK EVERYTHING IS SET PROPERLY
        assertEquals(trackingOn, appStateSpy.isTrackingOn());
        assertEquals(!trackingOn, appStateSpy.hasProblem(EProblem.TRACKING_OFF));
        // .....................................................................
        assertEquals(gpsOn, appStateSpy.isGpsOn());
        assertEquals(!gpsOn, appStateSpy.hasProblem(EProblem.GPS_OFF));
        // .....................................................................
        boolean locatingPossibleStill;
        final ProblemArr trackProblems = appStateSpy.checkForTrackingNow();
        if (trackProblems == null)
            locatingPossibleStill = true;
        else {
            ProblemArr exceptProblems = makeProblemArr();
            if (!trackingOn) exceptProblems.add(EProblem.TRACKING_OFF);
            if (!gpsOn) exceptProblems.add(EProblem.GPS_OFF);
            locatingPossibleStill = trackProblems.size() == exceptProblems.size()
                    && trackProblems.containsAll(exceptProblems);
        }
        assertEquals(locAvailableOtherwise, locatingPossibleStill);
        assertEquals(!locAvailableOtherwise, appStateSpy.hasProblem(EProblem.PERMISSION_LOC_OFF));
        // .....................................................................
        assertEquals(appVisible, appStateSpy.isAppVisible());
    }


    /**
     * WHEN methods - actions
     */
    // =============================================================================================
    protected void clickNotifAskGps() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_turn_on_gps), R.id.action_turn_on_gps);
        ((BaseActivity) visibilityChecker.getActivity()).onNewIntent(intent);
    }

    protected void clickNotifAskSwitchToGps() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_switch_to_gps), R.id.action_switch_to_gps);
        ((BaseActivity) visibilityChecker.getActivity()).onNewIntent(intent);
    }

    protected void clickNotifAskTracking() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_turn_on_tracking), R.id.action_turn_on_tracking);
        ((BaseActivity) visibilityChecker.getActivity()).onNewIntent(intent);
    }

    protected void clickButtonTrackingToggle() {
        clickEspresso_ViewId(R.id.button_tracking);
    }

    protected void clickDialogTrackingStart_StartNow() {
        clickEspresso_TextId(R.string.dialog_tracking_start_button_start_now);
    }

    protected void clickDialogTrackingStart_StartLater() {
        clickEspresso_TextId(R.string.dialog_tracking_start_button_start_delayed);
    }

    protected void clickDialogTrackingStart_Cancel() {
        clickEspresso_TextId(R.string.dialog_button_cancel);
    }

    protected void clickDialogTrackingStop_Stop() {
        clickEspresso_TextId(R.string.dialog_tracking_stop_button_stop);
    }

    protected void clickDialogTrackingStop_Cancel() {
        clickEspresso_TextId(R.string.dialog_tracking_stop_button_dont_stop);
    }

    protected void clickFixProblem(@NotNull EProblem problem) {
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
        protected void assertUiChanges(
                @NotNull AssertNotifications assertNotifications,
                @NotNull AssertDialogs assertDialogs){

            assertNotifications.verifyMe();
            assertDialogs.verifyMe();

            // TU PRZERWAŁEM - finish this method and make first full test

        }

    // NOTIFICATIONS
    // ...........................................................
    @Builder
    public static class AssertNotifications {
        @Builder.Default final Integer assertNotifAskGps_ShownTimes = null;
        @Builder.Default final Integer assertNotifAskGps_CancelledTimes = null;
        @Builder.Default final Integer assertNotifAskTracking_ShownTimes = null;
        @Builder.Default final Integer assertNotifAskTracking_CancelledTimes = null;
        @Builder.Default final Integer assertNotifSwitchToGps_ShownTimes = null;
        @Builder.Default final Integer assertNotifSwitchToGps_CancelledTimes = null;

        public void verifyMe() {
            assert assertNotifAskGps_ShownTimes != null;
            assert assertNotifAskGps_CancelledTimes != null;
            assert assertNotifAskTracking_ShownTimes != null;
            assert assertNotifAskTracking_CancelledTimes != null;
            assert assertNotifSwitchToGps_ShownTimes != null;
            assert assertNotifSwitchToGps_CancelledTimes != null;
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


    // Dialog Google Gps on
    // ...........................................................
    @Builder
    public static class AssertDialogs {
        @Builder.Default final Integer nGoogleGpsOn = null;
        @Builder.Default final Integer nLocTrackerStart = null;
        @Builder.Default final Integer nLocTrackerStop = null;
        @Builder.Default final Integer nAskFixTrackingGeneral = null;
        @Builder.Default final Integer nAskFixTrackingDuringOrder = null;
        @Builder.Default final Integer nAskFixTrackingLater = null;
        @Builder.Default final Integer nAskFixTrackingFixOtherProblems = null;
 
        public void verifyMe() {
            assert nGoogleGpsOn != null;
            assert nLocTrackerStart != null;
            assert nLocTrackerStop != null;
            assert nAskFixTrackingGeneral != null;
            assert nAskFixTrackingDuringOrder != null;
            assert nAskFixTrackingLater != null;
            assert nAskFixTrackingFixOtherProblems != null;
        }
    }

    protected void assertGoogleGpsOnDialog_Showing() {
        viewWithText("thanks", "THANKS").check(isShowing());
    }

    protected void assertGoogleGpsOnDialog_NotShowing() {
        checkEspresso_NotShowing_ByText("thanks", "THANKS");
    }


    // Dialog start-tracking
    // ...........................................................
    protected void assertLocTrackerStartDialog_Showing() {
        viewWithTextId(R.string.dialog_tracking_start_button_start_delayed).check(isShowing());
    }

    protected void assertLocTrackerStartDialog_NotShowing() {
        checkEspresso_NotShowing_ByTextId(R.string.dialog_tracking_start_button_start_delayed);
    }


    // Dialog stop-tracking
    // ...........................................................
    protected void assertLocTrackerStopDialog_Showing() {
        viewWithTextId(R.string.dialog_tracking_stop_message).check(isShowing());
    }

    protected void assertLocTrackerStopDialog_NotShowing() {
        checkEspresso_NotShowing_ByTextId(R.string.dialog_tracking_stop_message);
    }


    // Dialog fix-tracking-problems
    // ...........................................................
    protected void assertAskFixTracking_General_Showing() {
        viewWithTextId(R.string.dialog_enable_tracking_general).check(isShowing());
    }

    protected void assertAskFixTracking_DuringOrder_Showing() {
        viewWithTextId(R.string.dialog_enable_tracking_during_order).check(isShowing());
    }

    protected void assertAskFixTracking_Later_Showing() {
        viewWithTextId(R.string.dialog_enable_tracking_later).check(isShowing());
    }

    protected void assertAskFixTracking_FixOtherProblems_Showing() {
        viewWithTextId(R.string.dialog_enable_tracking_fix_other_problems).check(isShowing());
    }

    protected void assertAskFixTracking_NotShowing() {
        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_general);
        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_during_order);
        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_later);
        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_fix_other_problems);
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
    protected void assertStateChanges(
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
        nLocTrackerStart += assertLocTracker.locTrackerStart;
        verify(locTrackerSpy, times(nLocTrackerStart)).startTaskLoop(nullable(ProblemArr.class));

        nLocTrackerStop += assertLocTracker.locTrackerStop;
        verify(locTrackerSpy, times(nLocTrackerStop)).stop();


        // - scheduleSendWithLocation / sendNowNoLocation EventReport packet
        // ...........................................................
        nScheduleEventReport_TRACKING_ON += assertSchedulerPositioned.scheduleEventReport_TRACKING_ON;
        verify(schedulerPositionedSpy, times(nScheduleEventReport_TRACKING_ON)).scheduleEventReport(TRACKING_ON);

        nScheduleEventReport_TRACKING_OFF += assertSchedulerPositioned.scheduleEventReport_TRACKING_OFF;
        verify(schedulerPositionedSpy, times(nScheduleEventReport_TRACKING_OFF)).scheduleEventReport(TRACKING_OFF);


        // - save tracking-activation time in LocStorage
        // ...........................................................
        assertEquals(assertLocActivator.hasSavedTrackingAutoActivation, locStorage.getTrackingAutoActivateDate() > 0);


        // - MainLoop tracking-auto-activation on / off
        // ...........................................................
        nMainLoopTrackAutoActivation_Enable += assertMainLoop.mainLoopTrackAutoActivation_Enable;
        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Enable)).enableTaskSingleRun(eq(AUTOSTART_TRACKING), anyBoolean(), anyBoolean());

        nMainLoopTrackAutoActivation_Disable += assertMainLoop.mainLoopTrackAutoActivation_Disable;
        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Disable)).disableTask(AUTOSTART_TRACKING);
    }

    @Builder
    public static class AssertLocTracker {
        @Builder.Default public final Integer locTrackerStart = null;
        @Builder.Default public final Integer locTrackerStop = null;

        public void verifyMe() {
            assert locTrackerStart != null;;
            assert locTrackerStop != null;;
        }
    }

    @Builder
    public static class AssertLocActivator {
        @Builder.Default public final Boolean hasSavedTrackingAutoActivation = null;

        public void verifyMe() {
            assert hasSavedTrackingAutoActivation != null;;
        }
    }

    @Builder
    public static class AssertMainLoop {
        @Builder.Default public final Integer mainLoopTrackAutoActivation_Enable = null;
        @Builder.Default public final Integer mainLoopTrackAutoActivation_Disable = null;

        public void verifyMe() {
            assert mainLoopTrackAutoActivation_Enable != null;;
            assert mainLoopTrackAutoActivation_Disable != null;;
        }
    }

    @Builder
    public static class AssertSchedulerPositioned {
        public final Integer scheduleEventReport_TRACKING_ON;
        public final Integer scheduleEventReport_TRACKING_OFF;

        public void verifyMe() {
            assertNotNull(scheduleEventReport_TRACKING_ON);
            assertNotNull(scheduleEventReport_TRACKING_OFF);
        }
    }

    /**
     * THEN FINAL APPLICATION STATE - left after the actions
     */
    // =============================================================================================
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

        assertEquals(assertFinalAppState.nEventTrackingOnScheduled.intValue(), nEventsScheduled(TRACKING_ON));
        assertEquals(assertFinalAppState.nEventTrackingOffScheduled.intValue(), nEventsScheduled(TRACKING_OFF));
    }

    protected enum EColorTrackingButton {GREEN, YELLOW, RED}

    @Builder
    public static class AssertFinalAppState {
        @Builder.Default public final Boolean isGpsOn = null;
        @Builder.Default public final Boolean isTrackingOn = null;
        @Builder.Default public final Boolean isProblemsTrackingFixed = null;
        @Builder.Default public final Boolean isLocTrackerRunning = null;
        @Builder.Default public final EColorTrackingButton colorToggleTrackingButton = null;
        @Builder.Default public final Boolean isSetAutoStartLocActivator = null;
        @Builder.Default public final Integer nEventTrackingOnScheduled = null;
        @Builder.Default public final Integer nEventTrackingOffScheduled = null;

        public void verifyMe() {
            assert isGpsOn != null;
            assert isGpsOn != null;
            assert isTrackingOn != null;
            assert isProblemsTrackingFixed != null;
            assert isLocTrackerRunning != null;
            assert colorToggleTrackingButton != null;
            assert isSetAutoStartLocActivator != null;
            assert nEventTrackingOnScheduled != null;
            assert nEventTrackingOffScheduled != null;
        }
    }
}