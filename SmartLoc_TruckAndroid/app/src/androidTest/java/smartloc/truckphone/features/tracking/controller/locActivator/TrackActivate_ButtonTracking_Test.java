package smartloc.truckphone.features.tracking.controller.locActivator;

import org.junit.Test;

public class TrackActivate_ButtonTracking_Test extends TrackActivateTestBase {


    /**
     * GPS ON - STOP TRACKING
     */
    // =============================================================================================
    @Test
    public void appVisible_gpsOn_trackingOn_locationAvailable__TrackingStopNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Disable();
        clickDialogTrackingStop_StopNow();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)  // LocTracker will not restart if the engine is running
                        .locTracker_StoppedTimes(1)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOn_trackingOn_locationAvailable_TrackingStopCancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Disable();
        clickDialogTrackingStop_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)  // LocTracker will not restart if the engine is running
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOn_trackingOn_locationUnavailable_TrackingStopNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable();
        clickDialogTrackingStop_StopNow();
        clickDialogTrackingFix_forLater_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(1)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)  // LocTracker will not restart if the engine is running
                        .locTracker_StoppedTimes(1)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOn_trackingOn_locationUnavailable_TrackingStopCancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable();
        clickDialogTrackingStop_Cancel();
        clickDialogTrackingFix_forNow_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)  // LocTracker will not restart if the engine is running
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }


    /**
     * GPS ON - START TRACKING
     */
    // =============================================================================================
    @Test
    public void appVisible_gpsOn_trackingOff_locationAvailable_TrackingStartCancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOn_trackingOff_locationAvailable_TrackingStartNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartNow();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(1)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOn_trackingOff_locationAvailable__TrackingStartLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOn_trackingOff_locationUnavailable_TrackingStartCancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        startAppLoops(false, false);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOn_trackingOff_locationUnavailable_TrackingStartNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        startAppLoops(false, false);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartNow();
        clickDialogTrackingFix_forNow_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(1)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(1)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void appVisible_gpsOn_trackingOff_locationUnavailable__TrackingStartLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        startAppLoops(false, false);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();
        clickDialogTrackingFix_forLater_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)  // EventReport calls info too
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(1)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
     * GPS OFF - STOP TRACKING
     */
    // =============================================================================================
    @Test
    public void appVisible_gpsOff_trackingOn_locationAvailable__TrackingStopCancel_GoogleGpsCancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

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
        clickButtonTracking_FixOrDisable();
        clickDialogTrackingStop_Cancel();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_forNowSwitchToGps_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(1)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(1)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(1)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOff_trackingOn_locationAvailable__TrackingStopCancel_GoogleGpsTurnOn() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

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
        clickButtonTracking_FixOrDisable();
        clickDialogTrackingStop_Cancel();
        clickGoogleGps_TurnGpsOn();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(1)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(1)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOff_trackingOn_locationAvailable__TrackingStopNow() {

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
        clickButtonTracking_FixOrDisable();
        clickDialogTrackingStop_StopNow();
        clickDialogTrackingFix_forLater_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(1)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(1)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOff_trackingOn_locationUnavailable__TrackingStopCancel_GoogleGpsCancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        .build()
        );


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable();
        clickDialogTrackingStop_Cancel();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_forNow_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(1)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(1)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void appVisible_gpsOff_trackingOn_locationUnavailable__TrackingStopCancel_GoogleGpsTurnOn() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        .build()
        );


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable();
        clickDialogTrackingStop_Cancel();
        clickGoogleGps_TurnGpsOn();
        clickDialogTrackingFix_forNow_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(1)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(1)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void appVisible_gpsOff_trackingOn_locationUnavailable__TrackingStopNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        .build()
        );
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable();
        clickDialogTrackingStop_StopNow();
        clickDialogTrackingFix_forLater_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(1)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(1)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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


    /**
     * GPS OFF - START TRACKING
     */
    // =============================================================================================
    @Test
    public void appVisible_gpsOff_trackingOff_locationAvailable__TrackingStartCancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOff_trackingOff_locationAvailable__TrackingStartNow_GoogleGpsCancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartNow();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_forNow_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(1)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(2)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
                        .isGpsOn(false)
                        .isTrackingOn(true)
                        .isLocTrackerRunning(true)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_WARNING)
                        .eventTrackingOn_ScheduledTimes(1)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void appVisible_gpsOff_trackingOff_locationAvailable__TrackingStartNow_GoogleGpsTurnOn() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartNow();
        clickGoogleGps_TurnGpsOn();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(1)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(1)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(2)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOff_trackingOff_locationAvailable__TrackingStartLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();
        clickDialogTrackingFix_forLater_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(1)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
                        .isGpsOn(false)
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

    // =============================================================================================
    @Test
    public void appVisible_gpsOff_trackingOff_locationUnavailable__TrackingStartCancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
    public void appVisible_gpsOff_trackingOff_locationUnavailable__TrackingStartNow_GoogleGpsCancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartNow();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_forNow_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(1)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(2)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
                        .isGpsOn(false)
                        .isTrackingOn(true)
                        .isLocTrackerRunning(false)
                        .isProblemsTrackingFixed(false)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(1)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void appVisible_gpsOff_trackingOff_locationUnavailable__TrackingStartNow_GoogleGpsTurnOn() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartNow();
        clickGoogleGps_TurnGpsOn();
        clickDialogTrackingFix_forNow_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(1)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(2)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
                        .eventTrackingOn_ScheduledTimes(1)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void appVisible_gpsOff_trackingOff_locationUnavailable__TrackingStartLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();
        clickDialogTrackingFix_forLater_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(1)
                        .dialog_RepeatAskFixLocating_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingForNowFixed_ShownTimes(0)
                        .dialog_AskFixLocatingForLaterFixed_ShownTimes(0)
                        // ...........................
                        .askReminders_ShownTimes(0)
                        .repeatReminders_ShownTimes(0)
                        .build()
        );

        assertBackendCalls(
                AssertLocTracker.builder()
                        .locTracker_StartedTimes(0)
                        .locTracker_StoppedTimes(0)
                        .build(),
                AssertMainLoop.builder()
                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
                        .isGpsOn(false)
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
}
