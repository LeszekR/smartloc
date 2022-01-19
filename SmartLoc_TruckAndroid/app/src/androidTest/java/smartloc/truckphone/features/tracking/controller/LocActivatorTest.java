package smartloc.truckphone.features.tracking.controller;

import org.junit.Test;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.EInstrTestException;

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

    /**
     * ENABLE TRACKING NOW
     */
    @Test
    public void la01_trackingOff_gpsOff_locatingUnavailable__when_clickButtonTracking_now__trackingIsEnabled_notRunning_showsBothFixDialogs() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


}