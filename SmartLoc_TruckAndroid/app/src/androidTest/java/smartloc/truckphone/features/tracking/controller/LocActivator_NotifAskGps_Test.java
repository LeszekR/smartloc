package smartloc.truckphone.features.tracking.controller;

import org.junit.Test;

import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocActivator;

public class LocActivator_NotifAskGps_Test extends InstrTestBase_LocActivator {


    @Test
    public void a00_setApplicationState_Test() {
        withSimple(true, true, true, true);
        withSimple(true, true, true, false);
        withSimple(true, true, false, true);
        withSimple(true, true, false, false);

        withSimple(true, false, true, true);
        withSimple(true, false, true, false);
        withSimple(true, false, false, true);
        withSimple(true, false, false, false);

        withSimple(false, true, true, true);
        withSimple(false, true, true, false);
        withSimple(false, true, false, true);
        withSimple(false, true, false, false);

        withSimple(false, false, true, true);
        withSimple(false, false, true, false);
        withSimple(false, false, false, true);
        withSimple(false, false, false, false);
    }

    @Test
    public void b01_gpsOn_trackingOn_locatingAvailable_appVisible() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );


        // WHEN
        // ...........................................................
        clickNotifAskGps();

        // ... here click the dialogs / buttons as they show


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskGps_CancelledTimes(0)
                        .notifSwitchToGps_ShownTimes(0)
                        .notifSwitchToGps_CancelledTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_General_ShownTimes(0)
                        .googleGpsOn_GeneralIfTracking_ShownTimes(0)
                        .googleGpsOn_FixOther_ShownTimes(0)
                        .googleGpsOn_LaterExceptTracking_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        .askFixTrackingGeneral_ShownTimes(0)
                        .askFixTrackingDuringOrder_ShownTimes(0)
                        .askFixTrackingFixOtherProblems_ShownTimes(0)
                        .askFixTrackingLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        .mainLoopTrackAutoActivation_EnabledTimes(0)
                        .mainLoopTrackAutoActivation_DisabledTimes(0)
                        .build(),
                AssertLocActivator.builder()
                        .hasSavedTrackingAutoActivation(false)
                        .build(),
                AssertSchedulerPositioned.builder()
                        .eventReport_TRACKING_ON_ScheduledTimes(0)
                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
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
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void b02_gpsOff_trackingOn_locatingAvailable_appVisible() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );


        // WHEN
        // ...........................................................
        clickNotifAskGps();

        // ... here click the dialogs / buttons as they show
        clickGoogleGpsOn_TurnOn();

        // TU PRZERWAŁEM - test fails - probably due to async call to GoogleGpsOnDialog.onGpsRequestResult()
        //  where notification ask-google should be cancelled but this is asserted before here

        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifSwitchToGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifSwitchToGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_General_ShownTimes(1)
                        .googleGpsOn_GeneralIfTracking_ShownTimes(0)
                        .googleGpsOn_FixOther_ShownTimes(0)
                        .googleGpsOn_LaterExceptTracking_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        .askFixTrackingGeneral_ShownTimes(0)
                        .askFixTrackingDuringOrder_ShownTimes(0)
                        .askFixTrackingFixOtherProblems_ShownTimes(0)
                        .askFixTrackingLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(1)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        .mainLoopTrackAutoActivation_EnabledTimes(0)
                        .mainLoopTrackAutoActivation_DisabledTimes(0)
                        .build(),
                AssertLocActivator.builder()
                        .hasSavedTrackingAutoActivation(false)
                        .build(),
                AssertSchedulerPositioned.builder()
                        .eventReport_TRACKING_ON_ScheduledTimes(1)
                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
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
                        .eventTrackingOn_ScheduledTimes(1)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }
}
