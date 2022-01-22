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
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.main.view.ActvMain;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.AUTOSTART_TRACKING;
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

    // TU PRZERWAŁEM - make tests
    // TODO 0: create generic methods for each part, make tests by filling matrix with
    //  appropriate calls to generic methods setting, acting, checking state.

    // METHOD_THEN_HTTP - resulting http actions
    // - EventReport TRACKING_ON
    // - EventReport TRACKING_OFF

    private int nLocTrackerStart, nLocTrackerStop;
    private int nSaveTrackingAutoActivation_Time;
    private int nMainLoopTrackAutoActivation_Enable, nMainLoopTrackAutoActivation_Disable;
    private int nScheduleEventReport_TRACKING_ON, nScheduleEventReport_TRACKING_OFF;

    @Override
    @Before
    public void setUp() {
        super.setUp();
        nLocTrackerStart = nLocTrackerStop = 0;
        nSaveTrackingAutoActivation_Time = 0;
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
    // NOTIFICATIONS
    // ...........................................................
    protected void assertNotifAskGps_CancelledTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).cancelAskGps();
    }

    protected void assertNotifAskTracking_CancelledTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).cancelAskGps();
    }


    protected void assertNotifSwitchToGps_CancelledTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).cancelAskSwitchToGps();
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


    // Dialog Google Gps on
    // ...........................................................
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

    // ...........................................................
//    protected void assertAskFixTracking_General_NotShowing() {
//        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_general);
//    }
//
//    protected void assertAskFixTracking_DuringOrder_NotShowing() {
//        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_during_order);
//    }
//
//    protected void assertAskFixTracking_Later_NotShowing() {
//        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_later);
//    }
//
//    protected void assertAskFixTracking_FixOtherProblems_NotShowing() {
//        checkEspresso_NotShowing_ByTextId(R.string.dialog_enable_tracking_fix_other_problems);
//    }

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

//    protected void assertToggleTrackingButton_Green() {
//        viewWithTextId(R.string.button_main_tracking_enable).check(matches(withTextColor(R.color.background_button_main_ok)));
//    }
//
//    protected void assertToggleTrackingButton_Yellow() {
//        viewWithTextId(R.string.button_main_tracking_enable).check(matches(withTextColor(R.color.background_button_main_warning)));
//    }
//
//    protected void assertToggleTrackingButton_Red() {
//        viewWithTextId(R.string.button_main_tracking_enable).check(matches(withTextColor(R.color.background_button_main_alarm)));
//    }


    /**
     * THEN BACKEND - backend calls assertions
     */
    // =============================================================================================
    protected void assertStateChanges(
            @NotNull AssertLocTracker assertLocTracker,
            @NotNull AssertMainLoop assertMainLoop, @NotNull AssertLocActivator assertLocActivator,
            @NotNull AssertSchedulerPositioned assertSchedulerPositioned) {


        // - start / stop saving positions in LocStorage
        // ...........................................................
        nLocTrackerStart += assertLocTracker.locTrackerStart;
        verify(locTrackerSpy, times(nLocTrackerStart)).startTaskLoop(nullable(ProblemArr.class));

        nLocTrackerStop += assertLocTracker.locTrackerStop;
        verify(locTrackerSpy, times(nLocTrackerStop)).stop();


        // - scheduleSendWithLocation / sendNowNoLocation EventReport packet
        // ...........................................................
        nScheduleEventReport_TRACKING_ON += assertSchedulerPositioned.scheduleEventReport_TRACKING_ON;
        verify(schedulerPositionedSpy, times(nScheduleEventReport_TRACKING_ON)).scheduleEventReport(EEventReport.TRACKING_ON);

        nScheduleEventReport_TRACKING_OFF += assertSchedulerPositioned.scheduleEventReport_TRACKING_OFF;
        verify(schedulerPositionedSpy, times(nScheduleEventReport_TRACKING_OFF)).scheduleEventReport(EEventReport.TRACKING_OFF);

//        nReleasePacketsNow += assertSchedulerPositioned.releasePacketsNow;
//        verify(locTrackerSpy, times(nReleasePacketsNow)).releaseWaitingPacketsNow();
//
//        nScheduleMessage += assertSchedulerPositioned.scheduleMessage;
//        verify(schedulerPositionedSpy, times(nScheduleMessage)).scheduleMessage(anyString(), nullable(Bitmap.class), anyInt());
//
//        nScheduleMessageReceived += assertSchedulerPositioned.scheduleMessageReceived;
//        verify(schedulerPositionedSpy, times(nScheduleMessageReceived)).scheduleConfirmMessageReceived(anyInt());
//
//        nScheduleMessageViewed += assertSchedulerPositioned.scheduleMessageViewed;
//        verify(schedulerPositionedSpy, times(nScheduleMessageViewed)).scheduleConfirmMessageViewed(anyInt());
//
//        nSchedulePositionReport += assertSchedulerPositioned.schedulePositionReport;
//        verify(schedulerPositionedSpy, times(nSchedulePositionReport)).scheduleCurrentPositionReport();
//
//        nScheduleEventReport += assertSchedulerPositioned.scheduleEventReport;
//        verify(schedulerPositionedSpy, times(nScheduleEventReport)).scheduleEventReport(any(EEventReport.class));
//
//        nScheduleEventReportId += assertSchedulerPositioned.scheduleEventReportId;
//        verify(schedulerPositionedSpy, times(nScheduleEventReportId)).scheduleEventReportId(any(EEventReport.class), anyInt());


        // - save tracking-activation time in LocStorage
        // ...........................................................
        nSaveTrackingAutoActivation_Time += assertLocActivator.saveTrackingAutoActivation_Time;
        verify(locStorage, times(nSaveTrackingAutoActivation_Time)).setTrackingAutoActivateDate(any(Date.class));


        // - MainLoop tracking-auto-activation on / off
        // ...........................................................
        nMainLoopTrackAutoActivation_Enable += assertMainLoop.mainLoopTrackAutoActivation_Enable;
        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Enable)).enableTaskSingleRun(AUTOSTART_TRACKING, anyBoolean(), anyBoolean());

        nMainLoopTrackAutoActivation_Disable += assertMainLoop.mainLoopTrackAutoActivation_Disable;
        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Disable)).disableTask(AUTOSTART_TRACKING);
    }

    @Builder
    public static class AssertLocTracker {
        public final int locTrackerStart;
        public final int locTrackerStop;
    }

    @Builder
    public static class AssertLocActivator {
        public final long saveTrackingAutoActivation_Time;
    }

    @Builder
    public static class AssertMainLoop {
        public final int mainLoopTrackAutoActivation_Enable;
        public final int mainLoopTrackAutoActivation_Disable;
    }

    @Builder
    public static class AssertSchedulerPositioned {
        public final int scheduleEventReport_TRACKING_ON;
        public final int scheduleEventReport_TRACKING_OFF;
    }
}