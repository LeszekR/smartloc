package smartloc.truckphone.features.tracking.controller;

import android.content.Intent;

import org.jetbrains.annotations.NotNull;
import org.junit.Test;

import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.view.ActvMain;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_Problem;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_TextId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.clickEspresso_ViewId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;

public class LocActivatorTest extends InstrTestBase {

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

    // TU PRZERWAŁEM - make tests
    // TODO 0: create generic methods for each part, make tests by filling matrix with
    //  appropriate calls to generic methods setting, acting, checking state.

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

    // METHOD_THEN_HTTP - resulting http actions
    // - EventReport TRACKING_ON
    // - EventReport TRACKING_OFF

    @Test
    public void setApplicationState_Test() {
        with(true, true, true, true);
        with(true, true, true, false);
        with(true, true, false, true);
        with(true, true, false, false);

        with(true, false, true, true);
        with(true, false, true, false);
        with(true, false, false, true);
        with(true, false, false, false);

        with(false, true, true, true);
        with(false, true, true, false);
        with(false, true, false, true);
        with(false, true, false, false);

        with(false, false, true, true);
        with(false, false, true, false);
        with(false, false, false, true);
        with(false, false, false, false);
    }


    // =============================================================================================
    private void with(boolean trackingOn, boolean gpsOn, boolean locAvailableOtherwise, boolean appVisible) {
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


        // CHECK EVERYTHING IS SET PROPERLY
        assertEquals(trackingOn, appStateSpy.isTrackingOn());
        assertEquals(!trackingOn, appStateSpy.hasProblem(EProblem.TRACKING_OFF));
        // .....................................................................
        assertEquals(gpsOn, appStateSpy.isGpsOn());
        assertEquals(!gpsOn, appStateSpy.hasProblem(EProblem.GPS_OFF));
        // .....................................................................
        boolean locatingPossibleStill;
        final ProblemArr trackProblems = appStateSpy.checkForTracking();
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

    private void clickButtonTracking() {
        clickEspresso_ViewId(R.id.button_tracking);
    }

    private void clickEnableTrackingNow() {
        clickEspresso_TextId(R.string.dialog_tracking_start_button_start_now);
    }

    private void clickEnableTrackingLater() {
        clickEspresso_TextId(R.string.dialog_tracking_start_button_start_delayed);
    }

    private void clickEnableTrackingCancel() {
        clickEspresso_TextId(R.string.dialog_button_cancel);
    }

    private void clickDisableTrackingStop() {
        clickEspresso_TextId(R.string.dialog_tracking_stop_button_stop);
    }

    private void clickDisableTrackingStopCancel() {
        clickEspresso_TextId(R.string.dialog_tracking_stop_button_dont_stop);
    }

    private void mainLoopTrackingActivate() {
        mainLoopSpy.autoStartTracking();
    }

    private void remindersFixProblem(@NotNull EProblem problem) {
        clickEspresso_Problem(problem);
    }

    private void notifAskTrackingClick() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_turn_on_tracking), R.id.action_turn_on_tracking);
        ((BaseActivity)visibilityChecker.getActivity()).onNewIntent(intent);
    }

    private void notifAskGpsClick() {
        final Intent intent = new Intent(mainSpy, ActvMain.class);
        intent.putExtra(String.valueOf(R.id.action_turn_on_gps), R.id.action_turn_on_gps);
        ((BaseActivity)visibilityChecker.getActivity()).onNewIntent(intent);
    }
}