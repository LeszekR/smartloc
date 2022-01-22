package smartloc.truckphone.features.tracking.controller;

import org.junit.Test;

import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocActivator;

import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertGoogleGpsNotShowing;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingButtonColorOk;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.assertTrackingStartNotShowing;

public class LocActivator_NotifAskGps_Test extends InstrTestBase_LocActivator {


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
    public void b01_gpsOn_trackingOn_locatingAvailable_appVisible() {
        //  WITH everything on
        with(true, true, true, true);

        // WHEN
        clickNotifAskGps();

        // THEN UI - UI elements influenced
        // - Google dialog turn-on-GPS
        // - dialog fix-tracking-problems
        // - UI tracking button color (GREEN, YELLOW, RED)
        // - notification show-cancel
        assertGoogleGpsNotShowing();
        assertTrackingStartNotShowing();
        assertTrackingButtonColorOk();
        assertNotifAskGps_CancelledTimes(0);
        assertNotifSwitchToGps_CancelledTimes(0);
        assertAskFixTracking_NotShowing();

        assertUiChanges(
                AssertNotifications.builder()
                        .assertNotifAskGps_ShownTimes(0)
                        .assertNotifAskGps_CancelledTimes(0)
                        .assertNotifSwitchToGps_ShownTimes(0)
                        .assertNotifSwitchToGps_CancelledTimes(0)
                        .assertNotifAskTracking_ShownTimes(0)
                        .assertNotifAskTracking_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .nGoogleGpsOn(0)
                        .nLocTrackerStart(0)
                        .nLocTrackerStop(0)
                        .nAskFixTrackingDuringOrder(0)
                        .nAskFixTrackingFixOtherProblems(0)
                        .nAskFixTrackingGeneral(0)
                        .nAskFixTrackingLater(0)
                        .build()
        );

        // THEN APP_STATE - app state elements influenced
        // - start / stop saving positions in LocStorage
        // - scheduleSendWithLocation / sendNowNoLocation EventReport packet
        // - save tracking-activation time in LocStorage
        // - MainLoop tracking-auto-activation on / off
        // - MainLoop tracking-auto-activation on time
        assertStateChanges(
                AssertLocTracker.builder()
                        .locTrackerStart(0)
                        .locTrackerStop(0)
                        .build(),
                AssertMainLoop.builder()
                        .mainLoopTrackAutoActivation_Enable(0)
                        .mainLoopTrackAutoActivation_Disable(0)
                        .build(),
                AssertLocActivator.builder()
                        .hasSavedTrackingAutoActivation(false)
                        .build(),
                AssertSchedulerPositioned.builder()
                        .scheduleEventReport_TRACKING_ON(0)
                        .scheduleEventReport_TRACKING_OFF(0)
                        .build()
        );

        assertFinalApplicationState(
                AssertFinalAppState.builder()
                        .isGpsOn(true)
                        .isTrackingOn(true)
                        .isLocTrackerRunning(true)
                        .isProblemsTrackingFixed(true)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.GREEN)
                        .nEventTrackingOnScheduled(0)
                        .nEventTrackingOffScheduled(0)
                        .build()
        );
    }
}
