package smartloc.truckphone.features.tracking.controller.locActivator;

import org.junit.Test;

import smartloc.truckphone.R;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_Functional;

import static org.mockito.Mockito.doReturn;

public class TrackActivate_ButtonTracking_Test extends InstrTestBase_Functional {


    /**
     * APP VISIBLE - GPS ON
     */
    // =============================================================================================
    @Test
    public void appVisible_gpsOn_trackingOn_locationAvailable_hasOrder__TrackingStopNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );
        orderUnderWay(true);
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Disable();
        clickDialogTrackingStop_StopNow();  // calls Info.updateUi()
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
    public void appVisible_gpsOn_trackingOn_locationAvailable_noOrder__TrackingStopNow() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );
        orderUnderWay(false);
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Disable();
        clickDialogTrackingStop_StopNow();  // calls Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(1)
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
        clickDialogTrackingStop_Cancel();       // cancel - does not call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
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
        clickDialogTrackingStop_StopNow();          // calls Info.updateUi()
        clickDialogTrackingFix_forLater_Cancel();   // cancel - does not call Info.updateUi()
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
        clickDialogTrackingStop_Cancel();           // calls Info.updateUi()
        clickDialogTrackingFix_forNow_Cancel();     // cancel - does not call Info.updateUi()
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
        clickDialogTrackingStart_Cancel();      // cancel - does not call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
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
        clickDialogTrackingStart_StartNow();  // calls Info.updateUi()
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
        clickDialogTrackingStart_Cancel();      // cancel - does not call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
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
        clickDialogTrackingStart_StartNow();        // calls Info.updateUi()
        clickDialogTrackingFix_forNow_Cancel();     // cancel - does not call Info.updateUi()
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
    public void appVisible_gpsOn_trackingOff_locationAvailable_hasOrder__TrackingStartLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        orderUnderWay(true);
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();  // calls Info.updateUi()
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
    public void appVisible_gpsOn_trackingOff_locationAvailable_noOrder__TrackingStartLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        orderUnderWay(false);
        startAppLoops(false, true);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();  // calls Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(1)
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
    public void appVisible_gpsOn_trackingOff_locationUnavailable_hasOrder__TrackingStartLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        orderUnderWay(true);
        startAppLoops(false, false);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
        clickDialogTrackingFix_forLater_Cancel();   // cancel - does not call Info.updateUi()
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
    public void appVisible_gpsOn_trackingOff_locationUnavailable_noOrder__TrackingStartLater() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        orderUnderWay(false);
        startAppLoops(false, false);


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
        clickDialogTrackingFix_forLater_Cancel();   // cancel - does not call Info.updateUi()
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
     * APP VISIBLE - GPS OFF
     */
    // =============================================================================================
    @Test
    public void appVisible_gpsOff_trackingOn_locationAvailable__TrackingStopCancel() {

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
        clickGoogleGpsOn_Cancel();              // calls Info.updateUi()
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

//    @Test
//    public void appVisible_gpsOff_trackingOn_locationAvailable__TrackingStopCancel_GoogleGpsTurnOn() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(true)
//                        .locAvailableOtherwise(true)
//                        .build()
//        );
//
//
//        // WHEN
//        // ...........................................................
//        clickButtonTracking_FixOrDisable();
//        clickDialogTrackingStop_Cancel();
//        clickGoogleGpsOn_TurnGpsOn();       // calls Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(0)
//                        .notifAskReminders_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(1)
//                        .notifAskReminders_CancelledTimes(1)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(1)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(1)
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
//                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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

    @Test
    public void appVisible_gpsOff_trackingOn_locationAvailable__TrackingStopNow() {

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
        clickDialogTrackingStop_StopNow();            // calls Info.updateUi()
//        clickGoogleGpsOn_Cancel();                  // calls Info.updateUi()
        clickDialogTrackingFix_forLater_Cancel();     // cancel - does not call Info.updateUi()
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

//    @Test
//    public void appVisible_gpsOff_trackingOn_locationAvailable__TrackingStopNow_GoogleGpsTurnOn() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(true)
//                        .locAvailableOtherwise(true)
//                        .build()
//        );
//        startAppLoops(false, true);
//
//
//        // WHEN
//        // ...........................................................
//        clickButtonTracking_FixOrDisable();
//        clickDialogTrackingStop_StopNow();
////        clickGoogleGpsOn_TurnGpsOn();           // calls Info.updateUi()
//        uiWaitAssertAppVisible();               // calls Info.updateUi()
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(1)
//                        .notifAskReminders_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(1)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(1)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(1)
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
//                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
//                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(true)
//                        .build(),
//                AssertSchedulerPositioned.builder()
//                        .eventReport_TRACKING_ON_ScheduledTimes(0)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(1)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(false)
//                        .isTrackingOn(false)
//                        .isLocTrackerRunning(false)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(true)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(1)
//                        .build()
//        );
//    }

    @Test
    public void appVisible_gpsOff_trackingOn_locationUnavailable__TrackingStopCancel() {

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
        clickGoogleGpsOn_Cancel();               // calls Info.updateUi()
        clickDialogTrackingFix_forNow_Cancel();  // cancel - does not call Info.updateUi()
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
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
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

//    @Test
//    public void appVisible_gpsOff_trackingOn_locationUnavailable__TrackingStopCancel_GoogleGpsTurnOn() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(true)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//
//
//        // WHEN
//        // ...........................................................
//        clickButtonTracking_FixOrDisable();
//        clickDialogTrackingStop_Cancel();
//        clickGoogleGpsOn_TurnGpsOn();           // calls Info.updateUi()
//        clickDialogTrackingFix_forNow_Cancel(); // cancel - does not call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(0)
//                        .notifAskReminders_ShownTimes(1)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(1)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(1)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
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
//                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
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
//                        .isLocTrackerRunning(false)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(false)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }

    @Test
    public void appVisible_gpsOff_trackingOn_locationUnavailable__TrackingStopNow() {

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
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_FixOrDisable();
        clickDialogTrackingStop_StopNow();          // calls Info.updateUi()
//        clickGoogleGpsOn_Cancel();                  // calls Info.updateUi()
        clickDialogTrackingFix_forLater_Cancel();   // cancel - does not call Info.updateUi()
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

//    @Test
//    public void appVisible_gpsOff_trackingOn_locationUnavailable__TrackingStopNow_GoogleGpsTurnOn() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(true)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//        mainLoopSpy.doNothingExceptInTasks();
//
//
//        // WHEN
//        // ...........................................................
//        clickButtonTracking_FixOrDisable();
//        clickDialogTrackingStop_StopNow();
////        clickGoogleGpsOn_TurnGpsOn();               // calls Info.updateUi()
//        clickDialogTrackingFix_forLater_Cancel();   // cancel - does not call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(1)
//                        .notifAskReminders_ShownTimes(1)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(1)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(1)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(0)
//                        .locTracker_StoppedTimes(2)
//                        .build(),
//                AssertMainLoop.builder()
//                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
//                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(true)
//                        .build(),
//                AssertSchedulerPositioned.builder()
//                        .eventReport_TRACKING_ON_ScheduledTimes(0)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(1)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(false)
//                        .isTrackingOn(false)
//                        .isLocTrackerRunning(false)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(true)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(1)
//                        .build()
//        );
//    }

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
        clickDialogTrackingStart_Cancel();      // cancel - does not call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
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
        clickGoogleGpsOn_Cancel();      // calls Info.updateUi()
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
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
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
        clickGoogleGpsOn_TurnGpsOn();       // calls Info.updateUi()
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
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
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
    public void appVisible_gpsOff_trackingOff_locationAvailable_hasOrder__TrackingStartLater() {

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
        orderUnderWay(true);
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
        clickDialogTrackingFix_forLater_Cancel();   // cancel - does not call Info.updateUi()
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

    @Test
    public void appVisible_gpsOff_trackingOff_locationAvailable_noOrder__TrackingStartLater() {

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
        orderUnderWay(false);
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
        clickDialogTrackingFix_forLater_Cancel();   // cancel - does not call Info.updateUi()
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

//    @Test
//    public void appVisible_gpsOff_trackingOff_locationAvailable__TrackingStartLater_GoogleGpsTurnOn() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(true)
//                        .build()
//        );
//        mainLoopSpy.doNothingExceptInTasks();
//
//
//        // WHEN
//        // ...........................................................
//        clickButtonTracking_Enable();
//        clickDialogTrackingStart_StartLater();
////        clickGoogleGpsOn_TurnGpsOn();               // calls Info.updateUi()
//        uiWaitAssertAppVisible();                   // calls Info.updateUi()
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(1)
//                        .notifAskReminders_ShownTimes(1)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(1)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(1)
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
//                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
//                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(true)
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
//                        .isSetAutoStartLocActivator(true)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }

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
        clickDialogTrackingStart_Cancel();      // cancel - does not call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(0)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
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
    public void appVisible_gpsOff_trackingOff_locationUnavailable__TrackingStartNow() {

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
        clickGoogleGpsOn_Cancel();                  // calls Info.updateUi()
        clickDialogTrackingFix_forNow_Cancel();     // cancel - does not call Info.updateUi()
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
                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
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

//    @Test
//    public void appVisible_gpsOff_trackingOff_locationUnavailable__TrackingStartNow_GoogleGpsTurnOn() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//        mainLoopSpy.doNothingExceptInTasks();
//
//
//        // WHEN
//        // ...........................................................
//        clickButtonTracking_Enable();
//        clickDialogTrackingStart_StartNow();
//        clickGoogleGpsOn_TurnGpsOn();               // calls Info.updateUi()
//        clickDialogTrackingFix_forNow_Cancel();     // cancel - does not call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(0)
//                        .notifAskReminders_ShownTimes(1)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(1)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(1)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(0)
//                        .locTracker_StoppedTimes(2)
//                        .build(),
//                AssertMainLoop.builder()
//                        // .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(false)
//                        .build(),
//                AssertSchedulerPositioned.builder()
//                        .eventReport_TRACKING_ON_ScheduledTimes(1)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(true)
//                        .isTrackingOn(true)
//                        .isLocTrackerRunning(false)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(false)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(1)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }

    @Test
    public void appVisible_gpsOff_trackingOff_locationUnavailable_hasOrder__TrackingStartLater() {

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
        orderUnderWay(true);
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();          // calls Info.updateUi()
//        clickGoogleGpsOn_Cancel();
        clickDialogTrackingFix_forLater_Cancel();       // cancel - does not call Info.updateUi()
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

    @Test
    public void appVisible_gpsOff_trackingOff_locationUnavailable_noOrder__TrackingStartLater() {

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
        orderUnderWay(false);
        mainLoopSpy.doNothingExceptInTasks();


        // WHEN
        // ...........................................................
        clickButtonTracking_Enable();
        clickDialogTrackingStart_StartLater();          // calls Info.updateUi()
        clickDialogTrackingFix_forLater_Cancel();       // cancel - does not call Info.updateUi()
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

//    @Test
//    public void appVisible_gpsOff_trackingOff_locationUnavailable__TrackingStartLater_GoogleGpsTurnOn() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//        mainLoopSpy.doNothingExceptInTasks();
//
//
//        // WHEN
//        // ...........................................................
//        clickButtonTracking_Enable();
//        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
////        clickGoogleGpsOn_TurnGpsOn();
//        clickDialogTrackingFix_forLater_Cancel();   // cancel - does not call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(1)
//                        .notifAskReminders_ShownTimes(1)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(1)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(1)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(1)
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
//                        // .mainLoopTrackAutoActivation_EnabledTimes(1)
//                        // .mainLoopTrackAutoActivation_DisabledTimes(0)
//                        .build(),
//                AssertLocActivator.builder()
//                        .hasSavedTrackingAutoActivation(true)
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
//                        .isSetAutoStartLocActivator(true)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_ALARM)
//                        .eventTrackingOn_ScheduledTimes(0)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }

    // =============================================================================================
    private void clickDialogTrackingStop_StopNow() {
        setDialogStartTracking_delayedTime(1, 2, 3);
        uiWaitClick_textIdContains(R.string.dialog_tracking_stop_button_stop);
    }

    private void clickButtonTracking_Enable() {
        uiWaitClick_textIdContains(R.string.button_main_tracking_enable);
    }

    private void clickButtonTracking_Disable() {
        uiWaitClick_textIdContains(R.string.button_main_tracking_disable);
    }

    private void clickDialogTrackingStart_StartNow() {
        uiWaitClick_textIdContains(R.string.dialog_tracking_start_button_start_now);
    }

    private void clickDialogTrackingStart_StartLater() {
        setDialogStartTracking_delayedTime(1, 2, 3);
        uiWaitClick_textIdContains(R.string.dialog_tracking_start_button_start_delayed);
    }

    private void orderUnderWay(boolean hasActiveOrder) {
        doReturn(hasActiveOrder).when(appStateSpy).isOrderUnderWay();
    }

    private void clickDialogTrackingStart_Cancel() {
        uiWaitClick_textIdContains(R.string.dialog_button_cancel);
    }

    private void clickDialogTrackingStop_Cancel() {
        setDialogStartTracking_delayedTime(1, 2, 3);
        uiWaitClick_textIdContains(R.string.dialog_tracking_stop_button_dont_stop);
    }

    private void clickButtonTracking_FixOrDisable() {
        uiWaitClick_textIdContains(R.string.button_main_tracking_disable_or_fix);
    }

    private void clickDialogTrackingFix_forNow_Cancel() {
        uiWaitClickButtonCancel(R.string.dialog_enable_tracking_startNow_butHasOtherProblems);
    }

    private void clickDialogTrackingFix_forLater_Cancel() {
        uiWaitClickButtonCancel(R.string.dialog_enable_tracking_enableLater);
    }

    // ...........................
//    private void clickButtonTracking_Enable_Later() {
//        clickButtonTracking_Enable();
//        clickDialogTrackingStart_StartLater();
//    }
//
//    private void clickButtonTracking_Enable_Now() {
//        clickButtonTracking_Enable();
//        clickDialogTrackingStart_StartNow();
//    }
//
//    private void clickButtonTracking_Enable_Cancel() {
//        clickButtonTracking_Enable();
//        clickDialogTrackingStart_Cancel();
//    }
//
//    private void clickButtonTracking_Disable_Now() {
//        clickButtonTracking_Disable();
//        clickDialogTrackingStop_StopNow();
//    }
//
//    private void clickButtonTracking_Disable_Cancel() {
//        clickButtonTracking_Disable();
//        clickDialogTrackingStop_Cancel();
//    }
//
//    private void clickButtonTracking_FixOrDisable_StopNow() {
//        clickButtonTracking_FixOrDisable();
//        clickDialogTrackingStop_StopNow();
//    }
//
//    private void clickButtonTracking_FixOrDisable_Cancel() {
//        clickButtonTracking_FixOrDisable();
//        clickDialogTrackingStop_Cancel();
//    }

}
