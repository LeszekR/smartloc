package smartloc.truckphone.features.tracking.controller.locActivator;

import org.junit.Test;

import smartloc.truckphone.testTools.MyLog;

public class TrackActivate_RemindTrackingGps_Test extends TrackActivateTestBase {


    /**
     * FIX TRACKING OFF (GPS ON)
     */
    // =============================================================================================
    @Test
    public void gpsOn_trackingOff_locationAvailable_TrackingStartCancel() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        startAppLoops(false, false);


        // WHEN
        // ...........................................................
        showDialogReminders();
        clickRemindersFix_TrackingOff();
        clickDialogTrackingStart_Cancel();
        clickDialogReminders_Cancel();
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
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOn_trackingOff_locationAvailable_TrackingStartNow() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();        // calls Info.updateUi()
        clickDialogTrackingStart_StartNow();    // calls Info.updateUi()
        clickDialogReminders_Ok();              // calls Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(3)
                        .notifAskTracking_CancelledTimes(2)
                        .notifAskReminders_CancelledTimes(2)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOn_trackingOff_locationAvailable_TrackingStartLater() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
        clickDialogReminders_Cancel();              // ...cancel - doesn't call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(2)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(2)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOn_trackingOff_locationUnavailable_TrackingStartCancel() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();        // calls Info.updateUi()
        clickDialogTrackingStart_Cancel();      // ...cancel - no Info.updateUi()
        clickDialogReminders_Cancel();          // ...cancel - no Info.updateUi()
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
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOn_trackingOff_locationUnavailable_TrackingStartNow() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();          // calls Info.updateUi()
        clickDialogTrackingStart_StartNow();      // calls Info.updateUi()
        clickDialogReminders_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(2)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOn_trackingOff_locationUnavailable_TrackingStartLater() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
        clickDialogReminders_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(0)
                        .notifAskTracking_ShownTimes(2)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(2)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
     * FIX GPS OFF (TRACKING ON)
     */
    // =============================================================================================
    @Test
    public void gpsOff_trackingOn_locationAvailable__GoogleGpsCancel() {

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
        showDialogReminders();
        clickRemindersFix_GpsOff();         // calls Info.updateUi()
        clickGoogleGpsOn_Cancel();          // calls Info.updateUi()
        clickDialogReminders_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(2)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(2)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(1)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOff_trackingOn_locationAvailable__GoogleGpsTurnOn() {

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


        // WHEN
        // ...........................................................
        showDialogReminders();
        clickRemindersFix_GpsOff();         // calls Info.updateUi()
        clickGoogleGpsOn_TurnGpsOn();       // calls Info.updateUi()
        clickDialogReminders_Ok();          // calls Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(2)
                        .notifAskTracking_CancelledTimes(3)
                        .notifAskReminders_CancelledTimes(2)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(1)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(1)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOff_trackingOn_locationUnavailable__GoogleGpsCancel() {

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
        showDialogReminders();
        clickRemindersFix_GpsOff();         // calls Info.updateUi()
        clickGoogleGpsOn_Cancel();          // calls Info.updateUi()
        clickDialogReminders_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(2)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(2)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(1)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOff_trackingOn_locationUnavailable__GoogleGpsTurnOn() {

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
        showDialogReminders();
        clickRemindersFix_GpsOff();         // calls Info.updateUi()
        clickGoogleGpsOn_TurnGpsOn();       // calls Info.updateUi()
        clickDialogReminders_Cancel();
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(0)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(2)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(1)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0    )
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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


    /**
     * FIX TRACKING OFF (GPS 0FF)
     */
    // =============================================================================================
    @Test
    public void gpsOff_trackingOff_locationAvailable__TrackingStartCancel() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();        // calls Info.updateUi()
        clickDialogTrackingStart_Cancel();      // ...cancel - no calls Info.updateUi()
        clickDialogReminders_Cancel();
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
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOff_trackingOff_locationAvailable__TrackingStartNow_GoogleGpsCancel() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
        clickDialogTrackingStart_StartNow();        // ...Info.updateUi().GoogleGpsDialog
        clickGoogleGpsOn_Cancel();                  // calls Info.updateUi()
        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(2)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(1)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOff_trackingOff_locationAvailable__TrackingStartNow_GoogleGpsTurnOn() {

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
        MyLog.d(TAG, "=====> TEST: showDialogReminders");
        showDialogReminders();
        MyLog.d(TAG, "=====> TEST: clickRemindersFix_TrackingOff");
        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
        MyLog.d(TAG, "=====> TEST: clickDialogTrackingStart_StartNow");
        clickDialogTrackingStart_StartNow();        // ...Info.updateUi().GoogleGpsDialog
        MyLog.d(TAG, "=====> TEST: clickGoogleGpsOn_TurnGpsOn");
        clickGoogleGpsOn_TurnGpsOn();               // calls Info.updateUi()
        // TU PRZERWAŁEM - bug - reminders show gps-off but it has just been turned on
        MyLog.d(TAG, "=====> TEST: clickDialogReminders_Ok");
        clickDialogReminders_Ok();                  // calls Info.updateUi()
        MyLog.d(TAG, "=====> TEST: uiWaitAssertAppVisible");
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(1)
                        // ...........................
                        .notifAskGps_CancelledTimes(2)
                        .notifAskTracking_CancelledTimes(2)
                        .notifAskReminders_CancelledTimes(2)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(1)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOff_trackingOff_locationAvailable__TrackingStartLater() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(2)
                        .notifAskTracking_ShownTimes(2)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
//
//    @Test
//    public void gpsOff_trackingOff_locationAvailable__TrackingStartLater_GoogleGpsTurnOn() {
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
//        showDialogReminders();
//        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
//        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
////        clickGoogleGpsOn_TurnGpsOn();               // calls Info.updateUi()
//        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(2)
//                        .notifAskReminders_ShownTimes(2)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(1)
//                        .googleGpsOn_startTracking_fromReminders_ShownTimes(0)
//                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(1)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .askReminders_ShownTimes(1)
//                        .repeatReminders_ShownTimes(1)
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
//                        .isGpsOn(true)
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
    public void gpsOff_trackingOff_locationUnavailable__TrackingStartCancel() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
        clickDialogTrackingStart_Cancel();          // ...cancel - no call Info.updateUi()
        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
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
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOff_trackingOff_locationUnavailable__TrackingStartNow_GoogleGpsCancel() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
        clickDialogTrackingStart_StartNow();        // ...Info.updateUi().GoogleGpsDialog
        clickGoogleGpsOn_Cancel();                  // calls Info.updateUi()
        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(2)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(1)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOff_trackingOff_locationUnavailable__TrackingStartNow_GoogleGpsTurnOn() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
        clickDialogTrackingStart_StartNow();        // ...Info.updateUi().GoogleGpsDialog
        clickGoogleGpsOn_TurnGpsOn();               // calls Info.updateUi()
        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
        assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(1)
                        .notifAskTracking_ShownTimes(1)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(1)
                        .notifAskTracking_CancelledTimes(1)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(1)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
    public void gpsOff_trackingOff_locationUnavailable__TrackingStartLater() {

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
        showDialogReminders();
        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
        clickDialogTrackingStart_StartLater();      // calls Info.updateUi()
        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
        uiWaitAssertAppVisible();


        // THEN
        // ...........................................................
            assertUiCalls(
                AssertNotifications.builder()
                        .notifAskGps_ShownTimes(2)
                        .notifAskTracking_ShownTimes(2)
                        .notifAskReminders_ShownTimes(2)
                        // ...........................
                        .notifAskGps_CancelledTimes(0)
                        .notifAskTracking_CancelledTimes(0)
                        .notifAskReminders_CancelledTimes(0)
                        .build(),
                AssertDialogs.builder()
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_reminders_startGpsOrTracking_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .locTrackerStart_ShownTimes(1)
                        .locTrackerStop_ShownTimes(0)
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
                        .dialog_AskFixLocatingForLater_ShownTimes(0)
                        .askReminders_ShownTimes(1)
                        .repeatReminders_ShownTimes(1)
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
//    public void gpsOff_trackingOff_locationUnavailable__TrackingStartLater_GoogleGpsTurnOn() {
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
//        showDialogReminders();
//        clickRemindersFix_TrackingOff();            // calls Info.updateUi()
//        clickDialogTrackingStart_StartLater();      // ...Info.updateUi().GoogleGpsDialog
//        clickGoogleGpsOn_TurnGpsOn();               // calls Info.updateUi()
//        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(2)
//                        .notifAskReminders_ShownTimes(2)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(1)
//                        .googleGpsOn_startTracking_fromReminders_ShownTimes(0)
//                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(1)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(1)
//                        .askReminders_ShownTimes(1)
//                        .repeatReminders_ShownTimes(1)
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
//                        .isGpsOn(true)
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


//    /**
//     * FIX GPS OFF (TRACKING 0FF)
//     */
//    // =============================================================================================
//    @Test
//    public void gpsOff_trackingOff_locationAvailable__GoogleGpsCancel() {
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
//        showDialogReminders();
//        clickRemindersFix_GpsOff();                 // calls Info.updateUi()
//        clickGoogleGpsOn_Cancel();                  // calls Info.updateUi()
//        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(2)
//                        .notifAskTracking_ShownTimes(2)
//                        .notifAskReminders_ShownTimes(2)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
//                        .notifAskTracking_CancelledTimes(1)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
//                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_startTracking_fromReminders_ShownTimes(0)
//                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(1)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .askReminders_ShownTimes(1)
//                        .repeatReminders_ShownTimes(1)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(2)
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
//                        .eventReport_TRACKING_ON_ScheduledTimes(1)
//                        .eventReport_TRACKING_OFF_ScheduledTimes(0)
//                        .build()
//        );
//
//        assertFinalApplicationState(
//                AssertFinalAppState.builder()
//                        .isGpsOn(false)
//                        .isTrackingOn(true)
//                        .isLocTrackerRunning(true)
//                        .isProblemsTrackingFixed(false)
//                        .isSetAutoStartLocActivator(false)
//                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_WARNING)
//                        .eventTrackingOn_ScheduledTimes(1)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }
//
//    @Test
//    public void gpsOff_trackingOff_locationAvailable__GoogleGpsTurnOn() {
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
//        showDialogReminders();
//        clickRemindersFix_GpsOff();                 // calls Info.updateUi()
//        clickGoogleGpsOn_TurnGpsOn();               // calls Info.updateUi()
//        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(2)
//                        .notifAskReminders_ShownTimes(2)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
//                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_startTracking_fromReminders_ShownTimes(0)
//                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(1)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .askReminders_ShownTimes(1)
//                        .repeatReminders_ShownTimes(1)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(2)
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
//                        .eventReport_TRACKING_ON_ScheduledTimes(1)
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
//                        .eventTrackingOn_ScheduledTimes(1)
//                        .eventTrackingOff_ScheduledTimes(0)
//                        .build()
//        );
//    }
//
//    @Test
//    public void gpsOff_trackingOff_locationUnavailable__GoogleGpsCancel() {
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
//        showDialogReminders();
//        clickRemindersFix_GpsOff();                 // calls Info.updateUi()
//        clickGoogleGpsOn_Cancel();                  // calls Info.updateUi()
//        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(2)
//                        .notifAskTracking_ShownTimes(2)
//                        .notifAskReminders_ShownTimes(2)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
//                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_startTracking_fromReminders_ShownTimes(0)
//                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(1)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .askReminders_ShownTimes(1)
//                        .repeatReminders_ShownTimes(1)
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
//                        .isGpsOn(false)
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
//
//    @Test
//    public void gpsOff_trackingOff_locationUnavailable__GoogleGpsTurnOn() {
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
//        showDialogReminders();
//        clickRemindersFix_GpsOff();                 // calls Info.updateUi()
//        clickGoogleGpsOn_TurnGpsOn();               // calls Info.updateUi()
//        clickDialogReminders_Cancel();              // ...cancel - no call Info.updateUi()
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(2)
//                        .notifAskReminders_ShownTimes(2)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(1)
//                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_startTracking_fromReminders_ShownTimes(0)
//                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(1)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(0)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(1)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .askReminders_ShownTimes(1)
//                        .repeatReminders_ShownTimes(1)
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
}
