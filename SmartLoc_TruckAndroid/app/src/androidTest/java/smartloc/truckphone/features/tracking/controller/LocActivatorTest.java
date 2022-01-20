package smartloc.truckphone.features.tracking.controller;

import org.junit.Test;

import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;

public class LocActivatorTest extends InstrTestBase {

    // TU PRZERWAŁEM - make tests
    // TODO 0: create generic methods for each part, make tests by filling matrix with
    //  appropriate calls to generic methods setting, acting, checking state.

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
        setApplicationState(true, true, true, true);
        setApplicationState(true, true, true, false);
        setApplicationState(true, true, false, true);
        setApplicationState(true, true, false, false);

        setApplicationState(true, false, true, true);
        setApplicationState(true, false, true, false);
        setApplicationState(true, false, false, true);
        setApplicationState(true, false, false, false);

        setApplicationState(false, true, true, true);
        setApplicationState(false, true, true, false);
        setApplicationState(false, true, false, true);
        setApplicationState(false, true, false, false);

        setApplicationState(false, false, true, true);
        setApplicationState(false, false, true, false);
        setApplicationState(false, false, false, true);
        setApplicationState(false, false, false, false);
    }


    // =============================================================================================
    private void setApplicationState(boolean trackingOn, boolean gpsOn, boolean locAvailableOtherwise, boolean appVisible) {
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
}