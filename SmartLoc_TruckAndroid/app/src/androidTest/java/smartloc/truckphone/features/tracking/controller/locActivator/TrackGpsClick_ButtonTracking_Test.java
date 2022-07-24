package smartloc.truckphone.features.tracking.controller.locActivator;

import org.junit.Test;

import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_Functional;

public class TrackGpsClick_ButtonTracking_Test extends InstrTestBase_Functional {


    /**
     * APP VISIBLE - GPS ON
     */
    // =============================================================================================
    @Test
    public void n01_appVisible_gpsOn_trackingOn_locationAvailable_TrackingButtonClick_DisableNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Disable_Now();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(2)
                        // .notifSwitchToGps_CancelledTimes(2)
                        .notifAskTracking_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)  // LocTracker will not restart if the engine is running
                        .locTracker_StoppedTimes(1)
                        .build(),
                AssertMainLoop.builder()
                        .mainLoopTrackAutoActivation_EnabledTimes(1)
                        .mainLoopTrackAutoActivation_DisabledTimes(0)
                        .build(),
                AssertLocActivator.builder()
                        .hasSavedTrackingAutoActivation(true)
                        .build(),
                AssertSchedulerPositioned.builder()
                        .eventReport_TRACKING_ON_ScheduledTimes(0)
                        .eventReport_TRACKING_OFF_ScheduledTimes(1)
                        .build()
        );

        assertFinalApplicationState(
                AssertFinalAppState.builder()
                        .isGpsOn(true)
                        .isTrackingOn(false)
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(true)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(1)
                        .build()
        );
    }

    @Test
    public void n01_appVisible_gpsOn_trackingOn_locationAvailable_TrackingButtonClick_DisableCancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Disable_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)  // LocTracker will not restart if the engine is running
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
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_OK)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void n02_appVisible_gpsOn_trackingOn_locationUnavailable_TrackingButtonClick_DisableNow() {

        // Scenario:
        // - obvious from test name


        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable_StopNow();
        uiWaitClickButtonCancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(2)
                        // .notifSwitchToGps_CancelledTimes(2)
                        .notifAskTracking_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(1)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)  // LocTracker will not restart if the engine is running
                        .locTracker_StoppedTimes(1)
                        .build(),
                AssertMainLoop.builder()
                        .mainLoopTrackAutoActivation_EnabledTimes(1)
                        .mainLoopTrackAutoActivation_DisabledTimes(0)
                        .build(),
                AssertLocActivator.builder()
                        .hasSavedTrackingAutoActivation(true)
                        .build(),
                AssertSchedulerPositioned.builder()
                        .eventReport_TRACKING_ON_ScheduledTimes(0)
                        .eventReport_TRACKING_OFF_ScheduledTimes(1)
                        .build()
        );

        assertFinalApplicationState(
                AssertFinalAppState.builder()
                        .isGpsOn(true)
                        .isTrackingOn(false)
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(true)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(1)
                        .build()
        );
    }

    @Test
    public void n02_appVisible_gpsOn_trackingOn_locationUnavailable_TrackingButtonClick_DisableCancel() {

        // Scenario:
        // - obvious from test name


        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable_Cancel();
        uiWaitClickButtonCancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        // .notifSwitchToGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)  // LocTracker will not restart if the engine is running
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
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_WARNING)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void n03_appVisible_gpsOn_trackingOff_locationAvailable_TrackingButtonClick_Cancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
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
                        .isTrackingOn(false)
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void n03_appVisible_gpsOn_trackingOff_locationAvailable_TrackingButtonClick_EnableNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable_Now();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(2)
                        // .notifSwitchToGps_CancelledTimes(2)
                        .notifAskTracking_CancelledTimes(2)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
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
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_OK)
                        .eventTrackingOn_ScheduledTimes(1)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void n04_appVisible_gpsOn_trackingOff_locationUnavailable_TrackingButtonClick_Cancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, false);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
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
                        .isTrackingOn(false)
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void n04_appVisible_gpsOn_trackingOff_locationUnavailable_TrackingButtonClick_EnableNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, false);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable_Now();
        uiWaitClickButtonCancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(2)  // EventReport calls info too
                        // .notifSwitchToGps_CancelledTimes(2)
                        .notifAskTracking_CancelledTimes(2)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(1)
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
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_WARNING)
                        .eventTrackingOn_ScheduledTimes(1)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void n03_appVisible_gpsOn_trackingOff_locationAvailable_TrackingButtonClick_EnableLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable_Later();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        // .notifSwitchToGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        .mainLoopTrackAutoActivation_EnabledTimes(1)
                        .mainLoopTrackAutoActivation_DisabledTimes(0)
                        .build(),
                AssertLocActivator.builder()
                        .hasSavedTrackingAutoActivation(true)
                        .build(),
                AssertSchedulerPositioned.builder()
                        .eventReport_TRACKING_ON_ScheduledTimes(0)
                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
                        .build()
        );

        assertFinalApplicationState(
                AssertFinalAppState.builder()
                        .isGpsOn(true)
                        .isTrackingOn(false)
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(true)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void n04_appVisible_gpsOn_trackingOff_locationUnavailable_TrackingButtonClick_EnableLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, false);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable_Later();
        uiWaitClickButtonCancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)  // EventReport calls info too
                        // .notifSwitchToGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(1)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        .mainLoopTrackAutoActivation_EnabledTimes(1)
                        .mainLoopTrackAutoActivation_DisabledTimes(0)
                        .build(),
                AssertLocActivator.builder()
                        .hasSavedTrackingAutoActivation(true)
                        .build(),
                AssertSchedulerPositioned.builder()
                        .eventReport_TRACKING_ON_ScheduledTimes(0)
                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
                        .build()
        );

        assertFinalApplicationState(
                AssertFinalAppState.builder()
                        .isGpsOn(true)
                        .isTrackingOn(false)
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(true)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }


    /**
     * APP VISIBLE - GPS OFF
     */
    // =============================================================================================
    @Test
    public void n05_appVisible_gpsOff_trackingOn_locationAvailable__TrackingButtonClick_Cancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        // // .isOrderUnderWay(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable_Cancel();
        clickGoogleGpsOn_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .googleGpsOn_isBetterWithGps_ShownTimes(1)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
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
                        .isGpsOn(false)
                        .isTrackingOn(true)
                        .isLocTrackerRunning(true)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_WARNING)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void n05_appVisible_gpsOff_trackingOn_locationAvailable__TrackingButtonClick_StopNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable_StopNow();
        clickGoogleGpsOn_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(2)
                        .notifAskTracking_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(1)
                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(2)
                        .build(),
                AssertMainLoop.builder()
                        .mainLoopTrackAutoActivation_EnabledTimes(1)
                        .mainLoopTrackAutoActivation_DisabledTimes(0)
                        .build(),
                AssertLocActivator.builder()
                        .hasSavedTrackingAutoActivation(true)
                        .build(),
                AssertSchedulerPositioned.builder()
                        .eventReport_TRACKING_ON_ScheduledTimes(0)
                        .eventReport_TRACKING_OFF_ScheduledTimes(1)
                        .build()
        );

        assertFinalApplicationState(
                AssertFinalAppState.builder()
                        .isGpsOn(false)
                        .isTrackingOn(false)
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(true)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(1)
                        .build()
        );
    }

    @Test
    public void n05_appVisible_gpsOff_trackingOn_locationAvailable__when_GoogleGps_cancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        // // .isOrderUnderWay(false)
                        .build()
        );


        // WHEN
        // ...........................................................
        clickButtonTracking_Disable_Cancel();
        uiWaitClickButtonCancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        // .notifSwitchToGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        // .notifSwitchToGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .reminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(1)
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
                        .isGpsOn(false)
                        .isTrackingOn(true)
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_WARNING)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

//    @Test
//    public void n06_appVisible_gpsOff_trackingOn_locationUnavailable__when_GoogleGps_on() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        // Scenario:
//        // - app is visible
//        // - GPS is off
//        // - tracking is on
//        // - locating is not available due to denied loc permission (reasons other than GPS and tracking)
//        // - MainLoop having discovered GPS off has also shown GPS_OFF notification
//        // ==> now we click the GPS_OFF notification it and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(true)
//                        .locAvailableOtherwise(true)
//                        // // .isOrderUnderWay(false)
//                        .build()
//        );
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_TurnGpsOn();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        // .notifSwitchToGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        // .notifSwitchToGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(1)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(1)
//                        .locTracker_StoppedTimes(0)
//                        .build(),
//                AssertMainLoop.builder()
//                        .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(false)
//                        .build(),
//                AssertSchedulerPositioned.builder()
//                        .eventReport_TRACKING_ON_ScheduledTimes(0)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(true)
//                        .isTrackingOn(true)
//                        .isLocTrackerRunning(true)
//                        .isProblemsTrackingFixed(true)
//                        .isSetAutoStartLocActivator(false)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_OK)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }

//    @Test
//    public void n06_appVisible_gpsOff_trackingOn_locationUnavailable__when_GoogleGps_cancel() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        // Scenario:
//        // - app is visible
//        // - GPS is off
//        // - tracking is on
//        // - locating is not available due to denied loc permission (reasons other than GPS and tracking)
//        // - MainLoop having discovered GPS off has also shown GPS_OFF notification
//        // ==> now we click the GPS_OFF notification it and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(true)
//                        .locAvailableOtherwise(false)
//                        // // .isOrderUnderWay(false)
//                        .build()
//        );
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_Cancel();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        // .notifSwitchToGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
//                        // .notifSwitchToGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(1)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(0)
//                        .locTracker_StoppedTimes(1)
//                        .build(),
//                AssertMainLoop.builder()
//                        .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(false)
//                        .build(),
//                AssertSchedulerPositioned.builder()
//                        .eventReport_TRACKING_ON_ScheduledTimes(0)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(false)
//                        .isTrackingOn(true)
//                        .isLocTrackerRunning(false)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(false)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_WARNING)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }

//    @Test
//    public void n07_appVisible_gpsOff_trackingOff_locationAvailable__when_GoogleGps_on() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//
//        // Scenario:
//        // - then the user turned gps off - notification turn-gps-on was shown
//        // - then the user turned tracking off
//        // - MainLoop having discovered GPS off has also shown GPS_OFF notification
//        // ==> now we click the GPS_OFF notification it and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(true)
//                        // // .isOrderUnderWay(false)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        notificationsSpy.showAskTracking();
//        reset(notificationsSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_TurnGpsOn();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        // .notifSwitchToGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(1)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        // .notifSwitchToGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(0)
//                        .locTracker_StoppedTimes(1)
//                        .build(),
//                AssertMainLoop.builder()
//                        .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(false)
//                        .build(),
//                AssertSchedulerPositioned.builder()
//                        .eventReport_TRACKING_ON_ScheduledTimes(0)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(true)
//                        .isTrackingOn(false)
//                        .isLocTrackerRunning(false)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(false)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }

//    @Test
//    public void n07_appVisible_gpsOff_trackingOff_locationAvailable__when_GoogleGps_cancel() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        // Scenario:
//        // - then the user turned gps off - notification turn-gps-on was shown
//        // - then the user turned tracking off
//        // - MainLoop having discovered GPS off has also shown GPS_OFF notification
//        // ==> now we click the GPS_OFF notification it and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(true)
//                        // // .isOrderUnderWay(false)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        notificationsSpy.showAskTracking();
//        reset(notificationsSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_Cancel();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        // .notifSwitchToGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(1)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
//                        // .notifSwitchToGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(0)
//                        .locTracker_StoppedTimes(1)
//                        .build(),
//                AssertMainLoop.builder()
//                        .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(false)
//                        .build(),
//                AssertSchedulerPositioned.builder()
//                        .eventReport_TRACKING_ON_ScheduledTimes(0)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(false)
//                        .isTrackingOn(false)
//                        .isLocTrackerRunning(false)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(false)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }

//    @Test
//    public void n08_appVisible_gpsOff_trackingOff_locationUnavailable__when_GoogleGps_on() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        // Scenario:
//        // - GPS is off
//        // - tracking is off
//        // - locating is NOT available also due to other problems
//        // ==> now we
//        // - click the GPS_OFF notification
//        // - click OK in GoogleGps dialog
//        // and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        // // .isOrderUnderWay(false)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        notificationsSpy.showAskTracking();
//        reset(notificationsSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_TurnGpsOn();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        // .notifSwitchToGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(1)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        // .notifSwitchToGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(0)
//                        .locTracker_StoppedTimes(1)
//                        .build(),
//                AssertMainLoop.builder()
//                        .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(false)
//                        .build(),
//                AssertSchedulerPositioned.builder()
//                        .eventReport_TRACKING_ON_ScheduledTimes(0)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(true)
//                        .isTrackingOn(false)
//                        .isLocTrackerRunning(false)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(false)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }

//    @Test
//    public void n08_appVisible_gpsOff_trackingOff_locationUnavailable__when_GoogleGps_cancel() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        // Scenario:
//        // - GPS is off
//        // - tracking is off
//        // - locating is NOT available also due to other problems
//        // ==> now we
//        // - click the GPS_OFF notification
//        // - cancel GoogleGps dialog
//        // and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        // // .isOrderUnderWay(false)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        notificationsSpy.showAskTracking();
//        reset(notificationsSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_Cancel();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        // .notifSwitchToGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(1)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
//                        // .notifSwitchToGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(0)
//                        .locTracker_StoppedTimes(1)
//                        .build(),
//                AssertMainLoop.builder()
//                        .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(false)
//                        .build(),
//                AssertSchedulerPositioned.builder()
//                        .eventReport_TRACKING_ON_ScheduledTimes(0)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(false)
//                        .isTrackingOn(false)
//                        .isLocTrackerRunning(false)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(false)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }
}
