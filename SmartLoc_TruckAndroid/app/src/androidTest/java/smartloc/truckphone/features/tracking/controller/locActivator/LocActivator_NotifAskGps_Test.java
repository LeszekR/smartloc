package smartloc.truckphone.features.tracking.controller.locActivator;

import org.junit.Test;

import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_Functional;

import static org.mockito.Mockito.reset;

public class LocActivator_NotifAskGps_Test extends InstrTestBase_Functional {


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


    /**
     * APP VISIBLE - GPS ON
     */
    // =============================================================================================
    @Test
    public void n01_appVisible_gpsOn_trackingOn_locationAvailable() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );

        // - app running,
        // - notification ask GPS showing
        startAppLoops(false, true);
        notificationsSpy.showAskGps();
        reset(notificationsSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskGps_CancelledTimes(1)
                        .notifSwitchToGps_ShownTimes(0)
                        .notifSwitchToGps_CancelledTimes(1)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskTracking_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_General_ShownTimes(0)
                        .googleGpsOn_TrackingOnButHasProblems_ShownTimes(0)
                        .googleGpsOn_FixOther_ShownTimes(0)
                        .googleGpsOn_LaterExceptTracking_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixTrackingGeneral_ShownTimes(0)
                        .dialog_AskFixTrackingDuringOrder_ShownTimes(0)
                        .dialog_AskFixTrackingFixOtherProblems_ShownTimes(0)
                        .dialog_AskFixTrackingLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

            assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(1)  // LocTracker will not restart if the engine is running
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

//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n02_appVisible_gpsOn_trackingOn_locationUnavailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n03_appVisible_gpsOn_trackingOff_locationAvailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n04_appVisible_gpsOn_trackingOff_locationUnavailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }


    /**
     * APP VISIBLE - GPS OFF
     */
    // =============================================================================================
    @Test
    public void n05_appVisible_gpsOff_trackingOn_locationAvailable() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );
        notificationsSpy.showAskGps();
        reset(notificationsSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGpsOn_TurnGpsOn();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifSwitchToGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifSwitchToGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_General_ShownTimes(1)
                        .googleGpsOn_TrackingOnButHasProblems_ShownTimes(0)
                        .googleGpsOn_FixOther_ShownTimes(0)
                        .googleGpsOn_LaterExceptTracking_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixTrackingGeneral_ShownTimes(0)
                        .dialog_AskFixTrackingDuringOrder_ShownTimes(0)
                        .dialog_AskFixTrackingFixOtherProblems_ShownTimes(0)
                        .dialog_AskFixTrackingLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(1)    // we do NOT test MainLoop tryStartStopTracking here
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
                        .isLocTrackerRunning(true)    // we do NOT test MainLoop tryStartStopTracking here
                        .isProblemsTrackingFixed(true)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.GREEN)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n06_appVisible_gpsOff_trackingOn_locationUnavailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n07_appVisible_gpsOff_trackingOff_locationAvailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n08_appVisible_gpsOff_trackingOff_locationUnavailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }

    /**
     * APP NOT VISIBLE - GPS ON
     */
    // =============================================================================================
    @Test
    public void n09_appNotVisible_gpsOn_trackingOn_locationAvailable() {

        // Scenario:
        // - locating is now available
        // - but the user turned GPS off some time ago making MainLoop stop LocTracker
        // - MainLoop having discovered GPS off has also shown GPS_OFF notification
        // - just now the user turned GPS back on
        // - but MainLoop still did not run its next loop yet so the notification still persists
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );
        notificationsSpy.showAskGps();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifSwitchToGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifSwitchToGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_General_ShownTimes(0)
                        .googleGpsOn_TrackingOnButHasProblems_ShownTimes(0)
                        .googleGpsOn_FixOther_ShownTimes(0)
                        .googleGpsOn_LaterExceptTracking_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixTrackingGeneral_ShownTimes(0)
                        .dialog_AskFixTrackingDuringOrder_ShownTimes(0)
                        .dialog_AskFixTrackingFixOtherProblems_ShownTimes(0)
                        .dialog_AskFixTrackingLater_ShownTimes(0)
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

//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n10_appNotVisible_gpsOn_trackingOn_locationUnavailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n11_appNotVisible_gpsOn_trackingOff_locationAvailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n12_appNotVisible_gpsOn_trackingOff_locationUnavailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//
//    /**
//     * APP NOT VISIBLE - GPS OFF
//     */
//    // =============================================================================================
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n13_appNotVisible_gpsOff_trackingOn_locationAvailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n14_appNotVisible_gpsOff_trackingOn_locationUnavailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n15_appNotVisible_gpsOff_trackingOff_locationAvailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Test
//    @Ignore("implement part of planned tests here")
//    public void n16_appNotVisible_gpsOff_trackingOff_locationUnavailable() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
}
