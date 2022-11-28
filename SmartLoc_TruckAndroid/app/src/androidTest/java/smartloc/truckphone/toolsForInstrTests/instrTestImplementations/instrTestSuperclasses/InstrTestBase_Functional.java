package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import org.jetbrains.annotations.NotNull;

import lombok.Builder;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_NEVER;
import static smartloc.truckphone.info.infoForServer.EEventReport.TRACKING_OFF;
import static smartloc.truckphone.info.infoForServer.EEventReport.TRACKING_ON;
import static smartloc.truckphone.test_helpers.waiting_counters.EWaiter.GoogleGps_CLICKED;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justBlockAndWait;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.mainThread;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTimeMs;

public class InstrTestBase_Functional extends InstrTestBase {

    // IF DO IT IN ESPRESSO
    // - you will have to mock gps-on / off
    // - you will only be able to test calls to Notifications - never actual notifications shown /
    //   cancelled / clicked
    // - but the tests will be faster, while AppState gps on / off and Notifications are tested
    //   separately in full
    // (Otherwise you must run it on UiAutomator - and that is what we do now).

    // METHOD_WITH - variables
    // - tracking on / off
    // - GPS on / off
    // - locating available / notAvailable (for reasons other than tracking and GPS)
    // - app visible / notVisible

    // METHOD_WHEN - Actions
    // - Notifications turn GPS on | (switch-to-gps : same)
    // - click button "Tracking" -> enable now | enable later | disable and start later
    // - MainLoop tracking-auto-activation
    // - Reminders fix tracking off | fix GPS off
    // - DialogFragProblems_EnableTracking: start now | start later | ..Disable cancel -> GPS off: fix | cancel
    // *** TODO TU PRZERWAŁEM - continue the tests below
    // - Notifications turn tracking on

    // METHOD_THEN_UI - UI elements influenced
    // - notification show-cancel
    // - Google dialog turn-on-GPS
    // - dialog fix-tracking-problems
    // - UI tracking button color (GREEN, YELLOW, RED)

    // METHOD_THEN_APPSTATE - app state elements influenced
    // - start / stop saving positions in LocStorage
    // - scheduleSendWithLocation / sendNowNoLocation EventReport packet
    // - save tracking-activation time in LocStorage
    // - MainLoop tracking-auto-activation on / off
    // - MainLoop tracking-auto-activation on time

    // METHOD_THEN_HTTP - resulting http actions
    // - EventReport TRACKING_ON
    // - EventReport TRACKING_OFF

    private int nLocTrackerStart, nLocTrackerStop;
    private int nMainLoopTrackAutoActivation_Enable, nMainLoopTrackAutoActivation_Disable;
    private int nScheduleEventReport_TRACKING_ON, nScheduleEventReport_TRACKING_OFF;


    /**
     * WITH method
     */
    // =============================================================================================
    @Builder
    public static class WithState {
        @Builder.Default public final Boolean trackingOn = null;
        @Builder.Default public final Boolean gpsOn = null;
        @Builder.Default public final Boolean locAvailableOtherwise = null;
        @Builder.Default public final Boolean appVisible = null;
//        @Builder.Default public final Boolean isOrderUnderWay = null;

        public void verifyMe() {
            assert trackingOn != null;
            assert gpsOn != null;
            assert locAvailableOtherwise != null;
            assert appVisible != null;
//            assert isOrderUnderWay != null;
        }
    }

    protected void withSimple(boolean appVisible, boolean gpsOn, boolean trackingOn, boolean locAvailableOtherwise) {
        with(WithState.builder()
                        .gpsOn(gpsOn)
                        .trackingOn(trackingOn)
                        .locAvailableOtherwise(locAvailableOtherwise)
                        .appVisible(appVisible)
//                // .isOrderUnderWay(isOrderUnderWay)
                        .build()
        );
    }

    @SuppressWarnings("ConstantConditions")
    protected void with(@NotNull WithState withState) {
        withState.verifyMe();

        mainLoopSpy.stop();
        locTrackerSpy.stop();
        appStateSpy.killProblemsAllExceptLeaveReal(
                EProblem.TRACKING_OFF, EProblem.GPS_OFF, EProblem.PERMISSION_LOC_OFF);
        locationManager.useRealLocationManager(main);


        // TRACKING
        locStorage.setTrackingEnabled(withState.trackingOn);

        // GPS
        if (withState.gpsOn)
            uiGpsSwitch(SwitchState.ON);
        else
            uiGpsSwitch(SwitchState.OFF);

        // OTHER PROBLEMS OF LOCATING
        if (!withState.locAvailableOtherwise)
            appStateSpy.makeProblem(EProblem.GOOGLE_OFF);

        // APP VISIBILITY
        // I know, I know - I'm using AppState object here to prep AppState mock - but using
        // UiAutomator.wait either fails on some OS versions (too short wait time) or makes the
        // following line take ages to complete.
        // So - consciously did this plus and commented out UiAutomator wait:
//        if (withState.appVisible != uiWaitIsAppVisible()) {
        if (withState.appVisible != appStateSpy.isAppVisible()) {
            if (withState.appVisible)
                uiLaunchApp();
            else
                device.pressHome();
        }

//        // IS ORDER UNDER WAY
//        doReturn(withState.isOrderUnderWay).when(appStateSpy)// .isOrderUnderWay();


        // Show the new state in UI
        mainThread(() -> {
                    infoSpy.updateUiAll(appStateSpy.checkAllRequirements());
                    infoSpy.notificationRemindersShowCancel(appStateSpy.checkForReminders() != null);

                    doNothing().when(dialogsSpy).askReminders();
                    doNothing().when(dialogsSpy).repeatReminders();
                    doNothing().when(mainLoopEngineSpy).startLoop(nullable(ProblemArr.class), anyLong());
                    // Reminders memorize current problems for future comparisons with newProblems
                    remindersSpy.checkShowReminders();
                }
        );


        // CHECK EVERYTHING IS SET PROPERLY
        assertEquals(withState.trackingOn, appStateSpy.isTrackingOn());
        assertEquals(!withState.trackingOn, appStateSpy.hasProblem(EProblem.TRACKING_OFF));
        // .....................................................................
        assertEquals(withState.gpsOn, appStateSpy.isGpsOn());
        assertEquals(!withState.gpsOn, appStateSpy.hasProblem(EProblem.GPS_OFF));
        // .....................................................................
        boolean locatingPossibleStill;
        final ProblemArr trackProblems = appStateSpy.checkForLocatingNow();
        if (trackProblems == null)
            locatingPossibleStill = true;
        else {
            ProblemArr exceptProblems = makeProblemArr();
            if (!withState.trackingOn) exceptProblems.add(EProblem.TRACKING_OFF);
            if (!withState.gpsOn) exceptProblems.add(EProblem.GPS_OFF);
            locatingPossibleStill = trackProblems.size() == exceptProblems.size()
                    && trackProblems.containsAll(exceptProblems);
        }
        assertEquals(withState.locAvailableOtherwise, locatingPossibleStill);
        assertEquals(!withState.locAvailableOtherwise, appStateSpy.hasProblem(EProblem.GOOGLE_OFF));
        // .....................................................................
        assertEquals(withState.appVisible, appStateSpy.isAppVisible());


        // RESET MOCKS AND VARS
        // .....................................................................
        mainThread(() ->
                reset(
                mainLoopSpy, mainLoopEngineSpy, locTrackerSpy, locationManagerSpy,
                notificationsSpy, dialogsSpy, googleGpsOnDialogSpy, remindersSpy));

        nLocTrackerStart = nLocTrackerStop = 0;
        nMainLoopTrackAutoActivation_Enable = nMainLoopTrackAutoActivation_Disable = 0;
        nScheduleEventReport_TRACKING_ON = nScheduleEventReport_TRACKING_OFF = 0;
    }

    protected void startAppLoops(boolean startMainLoop, boolean startLocTracker) {
        if (startMainLoop) {
            mainLoopSpy.startTaskLoop(null);
            reset(mainLoopSpy, mainLoopEngineSpy);
        } else {
            mainLoopSpy.doNothingExceptInTasks();
            doNothing().when(mainLoopEngineSpy).startLoop(nullable(ProblemArr.class), anyLong());
        }

        if (startLocTracker) {
            locTrackerSpy.startTaskLoop(null);
            reset(locTrackerSpy, locationManagerSpy);
        }

        // wait for both loops to start before resetting the spies
        if (startMainLoop || startLocTracker) {
            final int delayInstant = (int) config.DELAY_INSTANT_RUN_ONCE;
            justBlockAndWait(delayInstant * 2, delayInstant);
        }
    }


    /**
     * WHEN methods - actions
     */
    // =============================================================================================
    protected void clickNotifAskTracking() {
        uiWaitClick_Notification(R.string.problem_tracking_off_notif_title );
    }

    protected void clickNotifAskGps() {
        uiWaitClick_Notification(R.string.problem_gps_off_notif_title);
    }

    // GoogleGpsOn dialog
    protected void clickGoogleGps_TurnGpsOn() {
        waitingThread = WaitingUtils.lockAndStartWaiting(TAG, "GoogleGps_OK_CLICK",
                0, waitTimeMs() * 4, 100, true,
                GoogleGps_CLICKED);
        uiWaitClick_byTextsContained(true, true, "Ok", "OK");
        joinWaitingThread(waitingThread);
    }

    protected void clickGoogleGps_Cancel() {
        waitingThread = WaitingUtils.lockAndStartWaiting(TAG, "GoogleGps_OK_CLICK",
                0, waitTimeMs() * 4, 100, true,
                GoogleGps_CLICKED);
        uiWaitClick_byTextsContained(true, true, getGoogleGpsCancelText());
        joinWaitingThread(waitingThread);
    }



    /**
     * THEN UI - UI elements changes assertions
     */
    // =============================================================================================
    protected void assertUiCalls(
            @NotNull AssertNotifications assertNotifications,
            @NotNull AssertDialogs assertDialogs) {

        assertNotifications.verifyMe();
        assertDialogs.verifyMe();

        // NOTIFICATIONS
        verify(notificationsSpy, times(assertNotifications.notifAskGps_ShownTimes)).showAskGps();
        verify(notificationsSpy, times(assertNotifications.notifAskTracking_ShownTimes)).showAskTracking();
        verify(notificationsSpy, times(assertNotifications.notifAskReminders_ShownTimes)).showAskReminders();

        verify(notificationsSpy, times(assertNotifications.notifAskGps_CancelledTimes)).cancelAskGps();
        verify(notificationsSpy, times(assertNotifications.notifAskTracking_CancelledTimes)).cancelAskTracking();
        verify(notificationsSpy, times(assertNotifications.notifAskReminders_CancelledTimes)).cancelAskReminders();


        // DIALOGS
        verify(googleGpsOnDialogSpy, times(assertDialogs.googleGpsOn_fromNotification_or_ServerCommand_ShownTimes)).googleAskGpsOn(
                eq(R.string.dialog_enable_tracking_from_notification_or_server_command),
                anyInt(),
                any(EShowAskTracking.class));
        verify(googleGpsOnDialogSpy, times(assertDialogs.googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes)).googleAskGpsOn(
                eq(R.string.dialog_enable_tracking_startNow_butHasOtherProblems),
                anyInt(),
                eq(DIALOG_IF_HAS_PROBLEMS));
        verify(googleGpsOnDialogSpy, times(assertDialogs.googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes)).googleAskGpsOn(
                eq(R.string.dialog_enable_tracking_enableLater),
                anyInt(),
                eq(DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF));
        verify(googleGpsOnDialogSpy, times(assertDialogs.googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes)).googleAskGpsOn(
                anyInt(),
                anyInt(),
                eq(DIALOG_NEVER));
        verify(googleGpsOnDialogSpy, times(assertDialogs.googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes)).googleAskGpsOn(
                eq(R.string.dialog_enable_tracking_onNow_butSwitchToGps),
                anyInt(),
                eq(DIALOG_IF_HAS_PROBLEMS));

        verify(dialogsSpy, times(assertDialogs.dialog_AskFixLocatingNonSpecificMsg_ShownTimes))
                .askFixLocating(anyBoolean(), eq(R.string.dialog_enable_tracking_from_notification_or_server_command), anyInt());
        verify(dialogsSpy, times(assertDialogs.dialog_AskFixLocatingDuringOrder_ShownTimes))
                .askFixLocating(anyBoolean(), eq(R.string.dialog_enable_tracking_during_order), anyInt());
        verify(dialogsSpy, times(assertDialogs.dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes))
                .askFixLocating(anyBoolean(), eq(R.string.dialog_enable_tracking_startNow_butHasOtherProblems), anyInt());
        verify(dialogsSpy, times(assertDialogs.dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes))
                .askFixLocating(anyBoolean(), eq(R.string.dialog_enable_tracking_onNow_butSwitchToGps), anyInt());
        verify(dialogsSpy, times(assertDialogs.dialog_RepeatAskFixLocating_ShownTimes))
                .repeatAskFixLocating();
        verify(dialogsSpy, times(assertDialogs.dialog_AskFixLocatingForLater_ShownTimes))
                .askFixLocating(anyBoolean(), eq(R.string.dialog_enable_tracking_enableLater), anyInt());
        verify(dialogsSpy, times(assertDialogs.dialog_AskFixLocatingForNowFixed_ShownTimes))
                .askFixLocating(anyBoolean(), eq(R.string.dialog_enable_tracking_now_fixed), anyInt());
        verify(dialogsSpy, times(assertDialogs.dialog_AskFixLocatingForLaterFixed_ShownTimes))
                .askFixLocating(anyBoolean(), eq(R.string.dialog_enable_tracking_later_fixed), anyInt());

        verify(dialogsSpy, times(assertDialogs.locTrackerStart_ShownTimes)).dlgLocTrackerStart();
        verify(dialogsSpy, times(assertDialogs.locTrackerStop_ShownTimes)).dlgLocTrackerStop();
        verify(dialogsSpy, times(assertDialogs.askReminders_ShownTimes)).askReminders();
        verify(dialogsSpy, times(assertDialogs.repeatReminders_ShownTimes)).repeatReminders();
    }


    // NOTIFICATIONS
    @Builder
    public static class AssertNotifications {
        @Builder.Default final Integer notifAskGps_ShownTimes = null;
        @Builder.Default final Integer notifAskGps_CancelledTimes = null;
        @Builder.Default final Integer notifAskTracking_ShownTimes = null;
        @Builder.Default final Integer notifAskTracking_CancelledTimes = null;
        @Builder.Default final Integer notifAskReminders_ShownTimes = null;
        @Builder.Default final Integer notifAskReminders_CancelledTimes = null;

        public void verifyMe() {
            assert notifAskGps_ShownTimes != null;
            assert notifAskGps_CancelledTimes != null;
            assert notifAskTracking_ShownTimes != null;
            assert notifAskTracking_CancelledTimes != null;
            assert notifAskReminders_ShownTimes != null;
            assert notifAskReminders_CancelledTimes != null;
        }
    }


    // DIALOGS
    @Builder
    public static class AssertDialogs {
        @Builder.Default final Integer googleGpsOn_fromNotification_or_ServerCommand_ShownTimes = null;
        @Builder.Default final Integer googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes = null;
        @Builder.Default final Integer googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes = null;
        @Builder.Default final Integer googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes = null;
        @Builder.Default final Integer googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes = null;
        @Builder.Default final Integer locTrackerStart_ShownTimes = null;
        @Builder.Default final Integer locTrackerStop_ShownTimes = null;
        @Builder.Default final Integer dialog_AskFixLocatingNonSpecificMsg_ShownTimes = null;
        @Builder.Default final Integer dialog_AskFixLocatingDuringOrder_ShownTimes = null;
        @Builder.Default final Integer dialog_AskFixLocatingForLater_ShownTimes = null;
        @Builder.Default final Integer dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes = null;
        @Builder.Default final Integer dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes = null;
        @Builder.Default final Integer dialog_RepeatAskFixLocating_ShownTimes = null;
        @Builder.Default final Integer dialog_AskFixLocatingForNowFixed_ShownTimes = null;
        @Builder.Default final Integer dialog_AskFixLocatingForLaterFixed_ShownTimes = null;
        @Builder.Default final Integer askReminders_ShownTimes = null;
        @Builder.Default final Integer repeatReminders_ShownTimes = null;

        public void verifyMe() {
            assert googleGpsOn_fromNotification_or_ServerCommand_ShownTimes != null;
//            assert googleGpsOn_TrackingOnButHasProblems_ShownTimes != null;
            assert googleGpsOn_trackingIsOn_butHasOtherProblems_ShownTimes != null;
            assert googleGpsOn_startTrackingLater_butHasOtherProblems_ShownTimes != null;
            assert googleGpsOn_fromProblemList_startGpsOrTracking_ShownTimes != null;
            assert googleGpsOn_stopTrackingCancel_isBetterWithGps_ShownTimes != null;
            assert locTrackerStart_ShownTimes != null;
            assert locTrackerStop_ShownTimes != null;
            assert dialog_AskFixLocatingNonSpecificMsg_ShownTimes != null;
            assert dialog_AskFixLocatingDuringOrder_ShownTimes != null;
            assert dialog_AskFixLocatingForLater_ShownTimes != null;
            assert dialog_AskFixLocatingTrackingOnButOtherProblems_ShownTimes != null;
            assert dialog_AskFixLocatingTrackingOnSwitchToGps_ShownTimes != null;
            assert dialog_RepeatAskFixLocating_ShownTimes != null;
            assert dialog_AskFixLocatingForNowFixed_ShownTimes != null;
            assert dialog_AskFixLocatingForLaterFixed_ShownTimes != null;
            assert askReminders_ShownTimes != null;
            assert repeatReminders_ShownTimes != null;
        }
    }


    // - UI tracking button color (GREEN, YELLOW, RED)
    // ...........................................................
    // methods ready in InstrTestUtils
    // - espressoAssertTrackingButtonColorOk
    // - espressoAssertTrackingButtonColorWarning
    // - espressoAssertTrackingButtonColorAlarm


    /**
     * THEN BACKEND - backend calls assertions
     */
    // =============================================================================================
    protected void assertBackendCalls(
            @NotNull AssertLocTracker assertLocTracker,
            @NotNull AssertMainLoop assertMainLoop,
            @NotNull AssertLocActivator assertLocActivator,
            @NotNull AssertSchedulerPositioned assertSchedulerPositioned) {

        assertLocTracker.verifyMe();
        assertMainLoop.verifyMe();
        assertLocActivator.verifyMe();
        assertSchedulerPositioned.verifyMe();

        // - start / stop saving positions in LocStorage
        // ...........................................................
        nLocTrackerStart += assertLocTracker.locTracker_StartedTimes;
        verify(locTrackerSpy, times(nLocTrackerStart)).startTaskLoop(nullable(ProblemArr.class));

        nLocTrackerStop += assertLocTracker.locTracker_StoppedTimes;
        verify(locTrackerSpy, times(nLocTrackerStop)).stop();


        // - scheduleSendWithLocation / sendNowNoLocation EventReport packet
        // ...........................................................
        nScheduleEventReport_TRACKING_ON += assertSchedulerPositioned.eventReport_TRACKING_ON_ScheduledTimes;
        verify(schedulerPositionedSpy, times(nScheduleEventReport_TRACKING_ON)).scheduleEventReport(TRACKING_ON, false);

        nScheduleEventReport_TRACKING_OFF += assertSchedulerPositioned.eventReport_TRACKING_OFF_ScheduledTimes;
        verify(schedulerPositionedSpy, times(nScheduleEventReport_TRACKING_OFF)).scheduleEventReport(TRACKING_OFF, false);


        // - save tracking-activation time in LocStorage
        // ...........................................................
        assertEquals(assertLocActivator.hasSavedTrackingAutoActivation, locStorage.getTrackingAutoActivateDate() > 0);


//        // - MainLoop tracking-auto-activation on / off
//        // ...........................................................
//        nMainLoopTrackAutoActivation_Enable += assertMainLoop.mainLoopTrackAutoActivation_EnabledTimes;
//        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Enable)).enableTaskSingleRun(eq(MAINLOOP_AUTOSTART_TRACKING), anyBoolean(), anyBoolean());
//
//        nMainLoopTrackAutoActivation_Disable += assertMainLoop.mainLoopTrackAutoActivation_DisabledTimes;
//        verify(mainLoopSpy, times(nMainLoopTrackAutoActivation_Disable)).disableTask(MAINLOOP_AUTOSTART_TRACKING);
    }

    @Builder
    public static class AssertLocTracker {
        @Builder.Default public final Integer locTracker_StartedTimes = null;
        @Builder.Default public final Integer locTracker_StoppedTimes = null;

        public void verifyMe() {
            assert locTracker_StartedTimes != null;
            assert locTracker_StoppedTimes != null;
        }
    }

    @Builder
    public static class AssertLocActivator {
        @Builder.Default public final Boolean hasSavedTrackingAutoActivation = null;

        public void verifyMe() {
            assert hasSavedTrackingAutoActivation != null;
        }
    }

    @Builder
    public static class AssertMainLoop {
//        @Builder.Default public final Integer mainLoopTrackAutoActivation_EnabledTimes = null;
//        @Builder.Default public final Integer mainLoopTrackAutoActivation_DisabledTimes = null;

        public void verifyMe() {
//            assert mainLoopTrackAutoActivation_EnabledTimes != null;
//            assert mainLoopTrackAutoActivation_DisabledTimes != null;
        }
    }

    @Builder
    public static class AssertSchedulerPositioned {
        public final Integer eventReport_TRACKING_ON_ScheduledTimes;
        public final Integer eventReport_TRACKING_OFF_ScheduledTimes;

        public void verifyMe() {
            assertNotNull(eventReport_TRACKING_ON_ScheduledTimes);
            assertNotNull(eventReport_TRACKING_OFF_ScheduledTimes);
        }
    }


    /**
     * THEN FINAL APPLICATION STATE - left after the actions
     */
    // =============================================================================================
    @Builder
    public static class AssertFinalAppState {
        @Builder.Default public final Boolean isGpsOn = null;
        @Builder.Default public final Boolean isTrackingOn = null;
        @Builder.Default public final Boolean isProblemsTrackingFixed = null;
        @Builder.Default public final Boolean isLocTrackerRunning = null;
        @Builder.Default public final EColorTrackingButton colorToggleTrackingButton = null;
        @Builder.Default public final Boolean isSetAutoStartLocActivator = null;
        @Builder.Default public final Integer eventTrackingOn_ScheduledTimes = null;
        @Builder.Default public final Integer eventTrackingOff_ScheduledTimes = null;

        public void verifyMe() {
            assert isGpsOn != null;
            assert isGpsOn != null;
            assert isTrackingOn != null;
            assert isProblemsTrackingFixed != null;
            assert isLocTrackerRunning != null;
            assert colorToggleTrackingButton != null;
            assert isSetAutoStartLocActivator != null;
            assert eventTrackingOn_ScheduledTimes != null;
            assert eventTrackingOff_ScheduledTimes != null;
        }
    }

    protected void assertFinalApplicationState(@NotNull AssertFinalAppState assertFinalAppState) {
        assertFinalAppState.verifyMe();

        assertEquals(assertFinalAppState.isGpsOn, appStateSpy.isGpsOn());
        assertEquals(assertFinalAppState.isTrackingOn, appStateSpy.isTrackingOn());
        assertEquals(assertFinalAppState.isProblemsTrackingFixed, appStateSpy.checkForLocatingNow() == null);
        assertEquals(assertFinalAppState.isLocTrackerRunning, locReceiverSpy.isRunning());

        switch (assertFinalAppState.colorToggleTrackingButton) {
            case COLOR_OK:
                espressoAssertTrackingButtonColorOk();
                break;
            case COLOR_WARNING:
                espressoAssertTrackingButtonColorWarning();
                break;
            case COLOR_ALARM:
                espressoAssertTrackingButtonColorAlarm();
                break;
            case APP_NOT_VISIBLE:
                // We want AssertFinalAppState to require colorToggleTrackingButton
                // so we will never allow null there, so we need to skip this test whenever
                // the app is in background
                assertFalse(appStateSpy.isAppVisible());
        }

        assertEquals(
                locStorage.getTrackingAutoActivateDate() > 0,
                assertFinalAppState.isSetAutoStartLocActivator
        );

        verify(eventReportSpy, times(assertFinalAppState.eventTrackingOn_ScheduledTimes))
                .sendEventPosition(eq(TRACKING_ON), eq(false));

        verify(eventReportSpy, times(assertFinalAppState.eventTrackingOff_ScheduledTimes))
                .sendEventPosition(eq(TRACKING_OFF), eq(false));
    }

    protected enum EColorTrackingButton {COLOR_OK, COLOR_WARNING, COLOR_ALARM, APP_NOT_VISIBLE}
}