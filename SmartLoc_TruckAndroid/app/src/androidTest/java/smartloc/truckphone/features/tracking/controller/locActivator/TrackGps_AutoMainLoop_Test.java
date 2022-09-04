package smartloc.truckphone.features.tracking.controller.locActivator;

import org.junit.Test;

import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_Functional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doNothing;

public class TrackGps_AutoMainLoop_Test extends InstrTestBase_Functional {

    @Override
    public void setUp() {
        super.setUp();

        mainLoopSpy.doNothingExceptInTasks(
                EMainTask.MAINLOOP_CHECK_REQUIREMENTS,
                EMainTask.MAINLOOP_CHECK_TRACKING,
//                EMainTask.MAINLOOP_AUTOSTART_TRACKING,
                EMainTask.MAINLOOP_UPDATE_UI,
                EMainTask.MAINLOOP_REMINDERS
        );

        doNothing().when(mainLoopEngineSpy).startLoop(nullable(ProblemArr.class), anyLong());

//        locActivatorSpy.setEnableTrackingAfter(0,0,0);
    }


    /**
     * APP VISIBLE - GPS ON
     */
    // =============================================================================================
    @Test
    public void appVisible_gpsOn_trackingOff_locationAvailable() {

        with(
                WithState.builder()
                        .appVisible(true)
                        .gpsOn(true)
                        .trackingOn(false)
                        .locAvailableOtherwise(true)
                        .build()
        );


        // WHEN
        // ...........................................................
        // task MAINLOOP_AUTOSTART_TRACKING will try to start LocTracker
        // since freshly cleared locStorage will return 0 on getTrackingAutoActivateDate()
        mainLoopSpy.runAllTasks();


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

//    @Test
//    public void appVisible_gpsOn_trackingOff_locationUnavailable() {
//
//        with(
//                WithState.builder()
//                        .appVisible(true)
//                        .gpsOn(true)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//        startAppLoops(false, false);
//
//
//        // WHEN
//        // ...........................................................
//        clickButtonTracking_Enable_Now();
//        uiWaitClickButtonCancel();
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
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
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
//
//
//    /**
//     * APP VISIBLE - GPS OFF
//     */
//    // =============================================================================================
//    @Test
//    public void appVisible_gpsOff_trackingOff_locationAvailable__TrackingStartNow_GoogleGpsCancel() {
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
//        clickButtonTracking_Enable_Now();
//        clickGoogleGpsOn_Cancel();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(0)
//                        .notifAskReminders_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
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
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(2)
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
//    public void appVisible_gpsOff_trackingOff_locationAvailable__TrackingStartNow_GoogleGpsTurnOn() {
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
//        clickButtonTracking_Enable_Now();
//        clickGoogleGpsOn_TurnGpsOn();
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
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        assertBackendCalls(
//                AssertLocTracker.builder()
//                        .locTracker_StartedTimes(2)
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
//    public void appVisible_gpsOff_trackingOff_locationUnavailable__TrackingStartNow_GoogleGpsCancel() {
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
//        clickButtonTracking_Enable_Now();
//        clickGoogleGpsOn_Cancel();
//        uiWaitClickButtonCancel();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(1)
//                        .notifAskTracking_ShownTimes(0)
//                        .notifAskReminders_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(0)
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
//                        .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        .mainLoopTrackAutoActivation_DisabledTimes(0)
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
//        clickButtonTracking_Enable_Now();
//        clickGoogleGpsOn_TurnGpsOn();
//        uiWaitClickButtonCancel();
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
//                        .mainLoopTrackAutoActivation_EnabledTimes(0)
//                        .mainLoopTrackAutoActivation_DisabledTimes(0)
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
//
//
//    /**
//     * APP NOT VISIBLE - GPS ON
//     */
//    // =============================================================================================
//    @Test
//    public void appNotVisible_gpsOn_trackingOff_locationAvailable() {
//
//        // Scenario:
//        // - tracking is off
//        // - the user turned GPS off some time ago
//        // - MainLoop having discovered GPS off has shown GPS_OFF notification
//        // - just now the user turned GPS back on
//        // - hence other than tracking-off locating is now available (no other problems)
//        // - but MainLoop still did not run its next loop yet so the notification still persists
//        // ==> now we click the GPS_OFF notification it and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(false)
//                        .gpsOn(true)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(true)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        reset(notificationsSpy, locTrackerSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(1)
//                        .notifAskReminders_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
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
//
//    @Test
//    public void appNotVisible_gpsOn_trackingOff_locationUnavailable() {
//
//        // Scenario:
//        // - tracking is off
//        // - the user turned GPS off some time ago
//        // - MainLoop having discovered GPS off has shown GPS_OFF notification
//        // - just now the user turned GPS back on
//        // - but MainLoop still did not run its next loop yet so the notification still persists
//        // - locating is unavailable not only because of tracking-off, there are more problems
//        // ==> now we click the GPS_OFF notification it and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(false)
//                        .gpsOn(true)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        reset(notificationsSpy, locTrackerSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        uiWaitClick_textIdContains(R.string.dialog_button_cancel);
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(1)
//                        .notifAskReminders_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(0)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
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
//
//
//    /**
//     * APP NOT VISIBLE - GPS OFF
//     */
//    // =============================================================================================
//    @Test
//    public void appNotVisible_gpsOff_trackingOff_locationAvailable__GoogleGpsTurnOn() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        // Scenario:
//        // - GPs is off
//        // - MainLoop has shown notification GPS_OFF
//        // - tracking was on but the user turned it off
//        // - locating is available NO other problems
//        // - no order is under way
//        // ==> now we
//        // - click the GPS_OFF notification
//        // - turn GPS on
//        // and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(false)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        notificationsSpy.showAskTracking();
//        reset(notificationsSpy, locTrackerSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_TurnGpsOn();
//        uiWaitClickButtonCancel();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(1)
//                        .notifAskReminders_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        // LocTracker will remain running - only on Network location in absence of GPS
//        // To see why: AppState.isLocatingAvailable()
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
//        //Tracking button YELLOW - since only net-location available now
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
//
//    @Test
//    public void appNotVisible_gpsOff_trackingOff_locationAvailable__GoogleGpsTurnCancel() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        // Scenario:
//        // - GPs is off
//        // - MainLoop has shown notification GPS_OFF
//        // - tracking was on but the user turned it off
//        // - locating is available NO other problems
//        // - no order is under way
//        // ==> now we
//        // - click the GPS_OFF notification
//        // - but cancel and leave GPS off
//        // and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(false)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        notificationsSpy.showAskTracking();
//        reset(notificationsSpy, locTrackerSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_Cancel();
//        uiWaitClickButtonCancel();
//        uiWaitAssertAppVisible();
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
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        // LocTracker will remain running - only on Network location in absence of GPS
//        // To see why: AppState.isLocatingAvailable()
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
//        //Tracking button YELLOW - since only net-location available now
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
//
//    @Test
//    public void appNotVisible_gpsOff_trackingOff_locationUnavailable__GoogleGpsTurnOn() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        // Scenario:
//        // - GPs is off
//        // - MainLoop has shown notification GPS_OFF
//        // - tracking was on but the user turned it off
//        // - locating is NOT available due to other problems
//        // - no order is under way
//        // ==> now we
//        // - click the GPS_OFF notification
//        // - turn GPS on
//        // and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(false)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        notificationsSpy.showAskTracking();
//        reset(notificationsSpy, locTrackerSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_TurnGpsOn();
//        uiWaitClickButtonCancel();
//        uiWaitAssertAppVisible();
//
//
//        // THEN
//        // ...........................................................
//        assertUiCalls(
//                AssertNotifications.builder()
//                        .notifAskGps_ShownTimes(0)
//                        .notifAskTracking_ShownTimes(1)
//                        .notifAskReminders_ShownTimes(0)
//                        // ...........................
//                        .notifAskGps_CancelledTimes(1)
//                        .notifAskTracking_CancelledTimes(0)
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        // LocTracker will remain running - only on Network location in absence of GPS
//        // To see why: AppState.isLocatingAvailable()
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
//        //Tracking button YELLOW - since only net-location available now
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
//
//    @Test
//    public void appNotVisible_gpsOff_trackingOff_locationUnavailable__GoogleGpsTurnCancel() {
//
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        // Scenario:
//        // - GPs is off
//        // - MainLoop has shown notification GPS_OFF
//        // - tracking was on but the user turned it off
//        // - locating is NOT available due to other problems
//        // - no order is under way
//        // ==> now we
//        // - click the GPS_OFF notification
//        // - cancel and leave GPS off
//        // and check what happens
//
//        with(
//                WithState.builder()
//                        .appVisible(false)
//                        .gpsOn(false)
//                        .trackingOn(false)
//                        .locAvailableOtherwise(false)
//                        .build()
//        );
//        notificationsSpy.showAskGps();
//        notificationsSpy.showAskTracking();
//        reset(notificationsSpy, locTrackerSpy);
//
//
//        // WHEN
//        // ...........................................................
//        clickNotifAskGps();
//        clickGoogleGpsOn_Cancel();
//        uiWaitClickButtonCancel();
//        uiWaitAssertAppVisible();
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
//                        .notifAskReminders_CancelledTimes(0)
//                        .build(),
//                AssertDialogs.builder()
//                        .googleGpsOn_fromNotification_or_ServerCommand_ShownTimes(1)
//                        .googleGpsOn_startTrackingNow_butHasOtherProblems_ShownTimes(0)
//                        .googleGpsOn_fixForLaterTrackingStart_ShownTimes(0)
//                        .googleGpsOn_isBetterWithGps_ShownTimes(0)
//                        .locTrackerStart_ShownTimes(0)
//                        .locTrackerStop_ShownTimes(0)
//                        .dialog_AskFixLocatingNonSpecificMsg_ShownTimes(1)
//                        .dialog_AskFixLocatingDuringOrder_ShownTimes(0)
//                        .dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes(0)
//                        .dialog_AskFixLocatingForLater_ShownTimes(0)
//                        .reminders_ShownTimes(0)
//                        .build()
//        );
//
//        // LocTracker will remain running - only on Network location in absence of GPS
//        // To see why: AppState.isLocatingAvailable()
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
//        //Tracking button YELLOW - since only net-location available now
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
