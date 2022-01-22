package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.content.Intent;
import android.graphics.Bitmap;

import org.jetbrains.annotations.NotNull;
import org.junit.Before;

import java.sql.Date;

import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.main.view.ActvMain;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.AUTOSTART_TRACKING;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.checkEspresso_NotShowing_ByTextId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_Problem;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_TextId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_ViewId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.checkEspresso_NotShowing_ByText;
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
    // - Google dialog turn-on-GPS
    // - dialog fix-tracking-problems
    // - UI tracking button color (GREEN, YELLOW, RED)
    // - notification show-cancel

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
    private int nScheduleWithLocation, nReleasePacketsNow;
    private int nSaveTrackingAutoActivation_Time;
    private int nMainLoopTrackAutoActivation_Enable, nMainLoopTrackAutoActivation_Disable;
    private int nScheduleMessage, nScheduleMessageReceived, nScheduleMessageViewed;
    private int nSchedulePositionReport, nScheduleEventReport, nScheduleEventReportId;

    @Override
    @Before
    public void setUp() {
        super.setUp();
        nLocTrackerStart = nLocTrackerStop = 0;
        nScheduleWithLocation = nReleasePacketsNow = 0;
        nSaveTrackingAutoActivation_Time = 0;
        nMainLoopTrackAutoActivation_Enable = nMainLoopTrackAutoActivation_Disable = 0;
        nScheduleMessage = nScheduleMessageReceived = nScheduleMessageViewed = 0;
        nSchedulePositionReport = nScheduleEventReport = nScheduleEventReportId = 0;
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
    protected void clickButtonTracking() {
        clickEspresso_ViewId(R.id.button_tracking);
    }

    protected void clickEnableTrackingNow() {
        clickEspresso_TextId(R.string.dialog_tracking_start_button_start_now);
    }

    protected void clickEnableTrackingLater() {
        clickEspresso_TextId(R.string.dialog_tracking_start_button_start_delayed);
    }

    protected void clickEnableTrackingCancel() {
        clickEspresso_TextId(R.string.dialog_button_cancel);
    }

    protected void clickDisableTrackingStop() {
        clickEspresso_TextId(R.string.dialog_tracking_stop_button_stop);
    }

    protected void clickDisableTrackingStopCancel() {
        clickEspresso_TextId(R.string.dialog_tracking_stop_button_dont_stop);
    }

    protected void mainLoopTrackingActivate() {
        mainLoopSpy.autoStartTracking();
    }

    protected void remindersFixProblem(@NotNull EProblem problem) {
        clickEspresso_Problem(problem);
    }

    protected void notifAskTrackingClick() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_turn_on_tracking), R.id.action_turn_on_tracking);
        ((BaseActivity) visibilityChecker.getActivity()).onNewIntent(intent);
    }

    protected void notifAskGpsClick() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_turn_on_gps), R.id.action_turn_on_gps);
        ((BaseActivity) visibilityChecker.getActivity()).onNewIntent(intent);
    }

    protected void assertNotifAskGpsCancelledTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).cancelAskGps();
    }

    protected void assertNotifAskTrackingCancelledTimes(int nTimes) {
        verify(notificationsSpy, times(nTimes)).cancelAskGps();
    }


    /**
     * THEN UI - UI elements changes assertions
     */
    // =============================================================================================
    protected void assertGoogleGpsOnDialog_Shows() {
        viewWithText("thanks", "THANKS").check(isShowing());
    }

    protected void assertGoogleGpsOnDialog_NotShows() {
        checkEspresso_NotShowing_ByText("thanks", "THANKS");
    }

    // Dialog start-tracking
    // ...........................................................
    protected void assertLocTrackerStartDialog_Shows() {
        viewWithTextId(R.string.dialog_tracking_start_button_start_delayed).check(isShowing());
    }

    protected void assertLocTrackerStartDialog_NotShows() {
        checkEspresso_NotShowing_ByTextId(R.string.dialog_tracking_start_button_start_delayed);
    }

    // Dialog stop-tracking
    // ...........................................................
    protected void assertLocTrackerStopDialog_Shows() {
        viewWithTextId(R.string.dialog_tracking_stop_message).check(isShowing());
    }

    protected void assertLocTrackerStopDialog_NotShows() {
        checkEspresso_NotShowing_ByTextId(R.string.dialog_tracking_stop_message);
    }

    // - dialog fix-tracking-problems

    
    // - UI tracking button color (GREEN, YELLOW, RED)
    // - notification show-cancel


    /**
     * THEN BACKEND - backend calls assertions
     */
    // =============================================================================================
    protected void assertStateChanges(
            int locTrackerStart, int locTrackerStop,
            int saveTrackingAutoActivation_Time,
            int mainLoopTrackAutoActivation_Enable, int mainLoopTrackAutoActivation_Disable,
            int releasePacketsNow,
            int scheduleMessage, int scheduleMessageReceived, int scheduleMessageViewed,
            int schedulePositionReport, int scheduleEventReport, int scheduleEventReportId) {


        // - start / stop saving positions in LocStorage
        // ...........................................................
        nLocTrackerStart += locTrackerStart;
        verify(locTrackerSpy, times(nLocTrackerStart)).startTaskLoop(nullable(ProblemArr.class));

        nLocTrackerStop += locTrackerStop;
        verify(locTrackerSpy, times(nLocTrackerStop)).stop();


        // - scheduleSendWithLocation / sendNowNoLocation EventReport packet
        // ...........................................................
        nReleasePacketsNow += releasePacketsNow;
        verify(locTrackerSpy, times(nReleasePacketsNow)).releaseWaitingPacketsNow();

        nScheduleMessage += scheduleMessage;
        verify(schedulerPositionedSpy, times(nScheduleMessage)).scheduleMessage(anyString(), nullable(Bitmap.class), anyInt());

        nScheduleMessageReceived += scheduleMessageReceived;
        verify(schedulerPositionedSpy, times(nScheduleMessageReceived)).scheduleConfirmMessageReceived(anyInt());

        nScheduleMessageViewed += scheduleMessageViewed;
        verify(schedulerPositionedSpy, times(nScheduleMessageViewed)).scheduleConfirmMessageViewed(anyInt());

        nSchedulePositionReport += schedulePositionReport;
        verify(schedulerPositionedSpy, times(nSchedulePositionReport)).scheduleCurrentPositionReport();

        nScheduleEventReport += scheduleEventReport;
        verify(schedulerPositionedSpy, times(nScheduleEventReport)).scheduleEventReport(any(EEventReport.class));

        nScheduleEventReportId += scheduleEventReportId;
        verify(schedulerPositionedSpy, times(nScheduleEventReportId)).scheduleEventReportId(any(EEventReport.class), anyInt());


        // - save tracking-activation time in LocStorage
        // ...........................................................
        nSaveTrackingAutoActivation_Time += saveTrackingAutoActivation_Time;
        verify(locStorage, times(nSaveTrackingAutoActivation_Time)).setTrackingAutoActivateDate(any(Date.class));


        // - MainLoop tracking-auto-activation on / off
        // ...........................................................
        nMainLoopTrackAutoActivation_Enable += mainLoopTrackAutoActivation_Enable;
        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Enable)).enableTaskSingleRun(AUTOSTART_TRACKING, anyBoolean(), anyBoolean());

        nMainLoopTrackAutoActivation_Disable += mainLoopTrackAutoActivation_Disable;
        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Disable)).disableTask(AUTOSTART_TRACKING);


        // - MainLoop tracking-auto-activation on time
        // ...........................................................

    }


    /**  THEN HTTP - HTTP calls assertions */
    // =============================================================================================
    // METHOD_THEN_HTTP - resulting http actions
    // - EventReport TRACKING_ON
    // - EventReport TRACKING_OFF

}