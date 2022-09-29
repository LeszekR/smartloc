package smartloc.truckphone.features.tracking.controller.locActivator;

import org.junit.Test;

import smartloc.truckphone.globals.components.model.ProblemArr;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.reset;

public class TrackActivate_NotifAskGps_Test extends TrackActivateTestBase {


    @Test
    public void setApplicationState_Test() {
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
    public void appVisible_gpsOn_trackingOn_locationAvailable() {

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
                        .locTracker_StartedTimes(1)  // LocTracker will not restart if the engine is running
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
    public void appVisible_gpsOn_trackingOn_locationUnavailable_Cancel() {

        // Scenario:
        // - tracking is on
        // - the user turned GPS off some time ago,
        // - MainLoop having discovered GPS off has shown GPS_OFF notification
        // - just now the user turned GPS back on
        // - but MainLoop still did not run its next loop yet so the notification still persists
        // - locating is unavailable due to other problems
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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
    public void appVisible_gpsOn_trackingOff_locationAvailable() {

        // Scenario:
        // - tracking is off
        // - the user turned GPS off some time ago,
        // - MainLoop having discovered GPS off has shown GPS_OFF notification
        // - just now the user turned GPS back on
        // - but MainLoop still did not run its next loop yet so the notification still persists
        // - locating is available - no other problems
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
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
    public void appVisible_gpsOn_trackingOff_locationUnavailable() {

        // Scenario:
        // - tracking is off
        // - the user turned GPS off some time ago,
        // - MainLoop having discovered GPS off has shown GPS_OFF notification
        // - just now the user turned GPS back on
        // - but MainLoop still did not run its next loop yet so the notification still persists
        // - locating is NOT available - has other problems
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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


    /**
     * APP VISIBLE - GPS OFF
     */
    // =============================================================================================
    @Test
    public void appVisible_gpsOff_trackingOn_locationAvailable__when_GoogleGps_on() {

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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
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
                        .locTracker_StartedTimes(1)    // we do NOT test MainLoop tryStartStopTracking here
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
                        .isLocTrackerRunning(true)    // we do NOT test MainLoop tryStartStopTracking here
                        .isProblemsTrackingFixed(true)
                        .isSetAutoStartLocActivator(false)
                        .colorToggleTrackingButton(EColorTrackingButton.COLOR_OK)
                        .eventTrackingOn_ScheduledTimes(0)
                        .eventTrackingOff_ScheduledTimes(0)
                        .build()
        );
    }

    @Test
    public void appVisible_gpsOff_trackingOn_locationAvailable__when_GoogleGps_Cancel() {

        if (skipOnSdkVersionsUpTo(24))
            return;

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
        doReturn(false).when(appStateSpy).isNetLocatingAvailable(any(ProblemArr.class));


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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
    public void appVisible_gpsOff_trackingOn_locationUnavailable__when_GoogleGps_on() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - app is visible
        // - GPS is off
        // - tracking is on
        // - locating is not available due to denied loc permission (reasons other than GPS and tracking)
        // - MainLoop having discovered GPS off has also shown GPS_OFF notification
        // ==> now we click the GPS_OFF notification it and check what happens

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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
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
    public void appVisible_gpsOff_trackingOn_locationUnavailable__when_GoogleGps_cancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - app is visible
        // - GPS is off
        // - tracking is on
        // - locating is not available due to denied loc permission (reasons other than GPS and tracking)
        // - MainLoop having discovered GPS off has also shown GPS_OFF notification
        // ==> now we click the GPS_OFF notification it and check what happens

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
        clickNotifAskGps();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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
    public void appVisible_gpsOff_trackingOff_locationAvailable__when_GoogleGps_on() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;


        // Scenario:
        // - then the user turned gps off - notification turn-gps-on was shown
        // - then the user turned tracking off
        // - MainLoop having discovered GPS off has also shown GPS_OFF notification
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        notificationsSpy.showAskGps();
        notificationsSpy.showAskTracking();
        reset(notificationsSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_TurnGpsOn();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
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
    public void appVisible_gpsOff_trackingOff_locationAvailable__when_GoogleGps_cancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - then the user turned gps off - notification turn-gps-on was shown
        // - then the user turned tracking off
        // - MainLoop having discovered GPS off has also shown GPS_OFF notification
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );
        notificationsSpy.showAskGps();
        notificationsSpy.showAskTracking();
        reset(notificationsSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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
    public void appVisible_gpsOff_trackingOff_locationUnavailable__when_GoogleGps_on() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - GPS is off
        // - tracking is off
        // - locating is NOT available also due to other problems
        // ==> now we
        // - click the GPS_OFF notification
        // - click OK in GoogleGps dialog
        // and check what happens

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        notificationsSpy.showAskTracking();
        reset(notificationsSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_TurnGpsOn();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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
    public void appVisible_gpsOff_trackingOff_locationUnavailable__when_GoogleGps_cancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - GPS is off
        // - tracking is off
        // - locating is NOT available also due to other problems
        // ==> now we
        // - click the GPS_OFF notification
        // - cancel GoogleGps dialog
        // and check what happens

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        notificationsSpy.showAskTracking();
        reset(notificationsSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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

    /**
     * APP NOT VISIBLE - GPS ON
     */
    // =============================================================================================
    @Test
    public void appNotVisible_gpsOn_trackingOn_locationAvailable() {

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
    public void appNotVisible_gpsOn_trackingOn_locationUnavailable() {

        // Scenario:
        // - tracking is on
        // - the user turned GPS off some time ago
        // - MainLoop having discovered GPS off has shown GPS_OFF notification
        // - just now the user turned GPS back on
        // - hence locating is now available (no problems)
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
    public void appNotVisible_gpsOn_trackingOff_locationAvailable() {

        // Scenario:
        // - tracking is off
        // - the user turned GPS off some time ago
        // - MainLoop having discovered GPS off has shown GPS_OFF notification
        // - just now the user turned GPS back on
        // - hence other than tracking-off locating is now available (no other problems)
        // - but MainLoop still did not run its next loop yet so the notification still persists
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(true)
                        .trackingOn(false)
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
    public void appNotVisible_gpsOn_trackingOff_locationUnavailable() {

        // Scenario:
        // - tracking is off
        // - the user turned GPS off some time ago
        // - MainLoop having discovered GPS off has shown GPS_OFF notification
        // - just now the user turned GPS back on
        // - but MainLoop still did not run its next loop yet so the notification still persists
        // - locating is unavailable not only because of tracking-off, there are more problems
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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


    /**
     * APP NOT VISIBLE - GPS OFF
     */
    // =============================================================================================
    @Test
    public void appNotVisible_gpsOff_trackingOn_locationAvailable__when_GoogleGps_on() {

        // Scenario:
        // - locating is now available except for GPS-off
        // - but the user turned GPS off
        // - just now single position request came - what made SchedulerPositioned call
        //   Info.updateUiTracking() => showing notification GPS_OFF
        // - but MainLoop still did not run its next loop yet so tracking is still on
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );
        notificationsSpy.showAskGps();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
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
    public void appNotVisible_gpsOff_trackingOn_locationAvailable__when_GoogleGps_cancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - locating is now available except for GPS-off
        // - but the user turned GPS off
        // - just now single position request came - what made SchedulerPositioned call
        //   Info.updateUiTracking() => showing notification GPS_OFF
        // - but MainLoop still did not run its next loop yet so tracking is still on
        // ==> now we click the GPS_OFF notification it and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(true)
                        .build()
        );
        notificationsSpy.showAskGps();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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

        // LocTracker will remain running - only on Network location in absence of GPS
        // To see why: AppState.isLocatingAvailable()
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

        //Tracking button YELLOW - since only net-location available now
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
    public void appNotVisible_gpsOff_trackingOn_locationUnavailable__when_GoogleGps_On() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - tracking is on
        // - but the user turned GPS off
        // - locating is NOT available due to other problems too
        // - order is under way
        // ==> now we
        // - click the GPS_OFF notification
        // - turn GPS on
        // and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_TurnGpsOn();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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

        // LocTracker will remain running - only on Network location in absence of GPS
        // To see why: AppState.isLocatingAvailable()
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

        //Tracking button YELLOW - since only net-location available now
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
    public void appNotVisible_gpsOff_trackingOn_locationUnavailable__when_GoogleGps_cancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - tracking is on
        // - but the user turned GPS off
        // - locating is NOT available due to other problems too
        // - order is under way
        // ==> now we
        // - click the GPS_OFF notification
        // - cancel GPS and leave it off
        // and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(false)
                        .trackingOn(true)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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

        // LocTracker will remain running - only on Network location in absence of GPS
        // To see why: AppState.isLocatingAvailable()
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

        //Tracking button YELLOW - since only net-location available now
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
    public void appNotVisible_gpsOff_trackingOff_locationAvailable__when_GoogleGps_on() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - GPs is off
        // - MainLoop has shown notification GPS_OFF
        // - tracking was on but the user turned it off
        // - locating is available NO other problems
        // - no order is under way
        // ==> now we
        // - click the GPS_OFF notification
        // - turn GPS on
        // and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        notificationsSpy.showAskTracking();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_TurnGpsOn();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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

        // LocTracker will remain running - only on Network location in absence of GPS
        // To see why: AppState.isLocatingAvailable()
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

        //Tracking button YELLOW - since only net-location available now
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
    public void appNotVisible_gpsOff_trackingOff_locationAvailable__when_GoogleGps_cancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - GPs is off
        // - MainLoop has shown notification GPS_OFF
        // - tracking was on but the user turned it off
        // - locating is available NO other problems
        // - no order is under way
        // ==> now we
        // - click the GPS_OFF notification
        // - but cancel and leave GPS off
        // and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        notificationsSpy.showAskTracking();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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

        // LocTracker will remain running - only on Network location in absence of GPS
        // To see why: AppState.isLocatingAvailable()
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

        //Tracking button YELLOW - since only net-location available now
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
    public void appNotVisible_gpsOff_trackingOff_locationUnavailable__when_GoogleGps_on() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - GPs is off
        // - MainLoop has shown notification GPS_OFF
        // - tracking was on but the user turned it off
        // - locating is NOT available due to other problems
        // - no order is under way
        // ==> now we
        // - click the GPS_OFF notification
        // - turn GPS on
        // and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        notificationsSpy.showAskTracking();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_TurnGpsOn();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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

        // LocTracker will remain running - only on Network location in absence of GPS
        // To see why: AppState.isLocatingAvailable()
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

        //Tracking button YELLOW - since only net-location available now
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
    public void appNotVisible_gpsOff_trackingOff_locationUnavailable__when_GoogleGps_cancel() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // Scenario:
        // - GPs is off
        // - MainLoop has shown notification GPS_OFF
        // - tracking was on but the user turned it off
        // - locating is NOT available due to other problems
        // - no order is under way
        // ==> now we
        // - click the GPS_OFF notification
        // - cancel and leave GPS off
        // and check what happens

        with(
                WithState.builder()
                        .appVisible(false)
                        .gpsOn(false)
                        .trackingOn(false)
                        .locAvailableOtherwise(false)
                        .build()
        );
        notificationsSpy.showAskGps();
        notificationsSpy.showAskTracking();
        reset(notificationsSpy, locTrackerSpy);


        // WHEN
        // ...........................................................
        clickNotifAskGps();
        clickGoogleGps_Cancel();
        clickDialogTrackingFix_fromNotification_Cancel();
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
                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
                        .googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes(0)
                        .googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes(0)
                        .googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes(0)
                        // ...........................
                        .locTrackerStart_ShownTimes(0)
                        .locTrackerStop_ShownTimes(0)
                        // ...........................
                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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

        // LocTracker will remain running - only on Network location in absence of GPS
        // To see why: AppState.isLocatingAvailable()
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

        //Tracking button YELLOW - since only net-location available now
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
}
