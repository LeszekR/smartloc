package smartloc.truckphone.features.tracking.controller;

import org.junit.Test;

import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocActivator;

import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertGoogleGpsNoShow;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingButtonColorOk;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingStartNoShow;

public class LocActivator_Test extends InstrTestBase_LocActivator {


    @Test
    public void a00_setApplicationState_Test() {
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

    @Test
    public void b01_notificationClick_Test() {
        //  WITH everything on
        with(true, true, true, true);

        // WHEN
        notifAskGpsClick();

        // THEN UI - UI elements influenced
        // - Google dialog turn-on-GPS
        // - dialog fix-tracking-problems
        // - UI tracking button color (GREEN, YELLOW, RED)
        // - notification show-cancel
        assertGoogleGpsNoShow();
        assertTrackingStartNoShow();
        assertTrackingButtonColorOk();
        assertNotifAskGpsCancelledTimes(0);

        // THEN APP_STATE - app state elements influenced
        // - start / stop saving positions in LocStorage
        // - scheduleSendWithLocation / sendNowNoLocation EventReport packet
        // - save tracking-activation time in LocStorage
        // - MainLoop tracking-auto-activation on / off
        // - MainLoop tracking-auto-activation on time


        // THEN HTTP - resulting http actions
        // - EventReport TRACKING_ON
        // - EventReport TRACKING_OFF
    }
}
