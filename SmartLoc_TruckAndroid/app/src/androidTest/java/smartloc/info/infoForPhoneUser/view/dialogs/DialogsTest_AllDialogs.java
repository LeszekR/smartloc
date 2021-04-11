package smartloc.info.infoForPhoneUser.view.dialogs;

import org.junit.Test;

import java.util.List;

import smartloc.exceptions.MException;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForServer.EEventReport;
import smartloc.main.controller.main.mainLoop.EMainTask;
import smartloc.testInstrImplementations.DialogsTestBase;
import smartloc.truckPhone.R;
import smartloc.utils.EInstrTestException;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.ORDER_ON_TRACKING_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_NET_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_SMS_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.RODO_DENIED;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.SIGNAL_LOST;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.testInstrImplementations.ColorMatcher.matchesBackgroundColor;
import static smartloc.utils.InstrTestUtils.mainThread;
import static smartloc.utils.InstrTestUtils.makeProblemArr;
import static smartloc.utils.InstrTestUtils.setNumber;

public class DialogsTest_AllDialogs extends DialogsTestBase {

    @Test
    public void a03_androidDaggerMocking() {
        doNothing().when(problemFixerSpy).fix(EProblem.GOOGLE_MISSING);

        when(appStateSpy.isRodoAccepted()).thenReturn(true);
        assertTrue(appStateSpy.isRodoAccepted());

        when(appStateSpy.isRodoAccepted()).thenReturn(false);
        assertFalse(appStateSpy.isRodoAccepted());

        problemFixerSpy.fix((EProblem.GOOGLE_MISSING));
    }

    @Test
    public void cantCopyFromUnreadOrd() {
        String message = mockMain.getString(R.string.dialog_info_cant_copy_unread_order);
        String buttonText = mockMain.getString(R.string.button_ok);

        dialogsSpy.cantCopyFromUnreadOrd();

        onView(withText(message)).check(matches(isDisplayed()));
        onView(withText(buttonText)).check(matches(isDisplayed())).perform(click());
        onView(withText(message)).check(doesNotExist());
    }

    @Test
    public void infoZeroCurrOrders() {
        String message = mockMain.getString(R.string.dialog_info_zero_curr_orders);
        String buttonText = mockMain.getString(R.string.button_ok);

        dialogsSpy.infoZeroCurrOrders();

        onView(withText(message)).check(matches(isDisplayed()));
        onView(withText(buttonText)).check(matches(isDisplayed())).perform(click());
        onView(withText(message)).check(doesNotExist());
    }

    @Test
    public void showAuthProgres() {
        when(appStateSpy.isAuthCheckerWorking()).thenReturn(true);

        dialogsSpy.showAuthProgres();

        onView(withText(stringRes(R.string.dialog_info_auth_in_progres))).check(matches(isDisplayed()));
//        onView(withId(R.id.dialog_text_message)).check(matches(isDisplayed()));
        onView(withText(stringRes(R.string.dialog_auth_firebase_id))).check(matches(isDisplayed()));
        onView(withText(stringRes(R.string.dialog_auth_password))).check(matches(isDisplayed()));

        // TODO adjust when icons and progressbars get bound with actual state of auth
        onView(withId(R.id.auth_firebase_icon)).check(matches(isDisplayed()));
        onView(withId(R.id.auth_password_progressbar)).check(matches(isDisplayed()));

        onView(withText(stringRes(R.string.button_auth_close_window_smartloc_continues)))
                .check(matches(isDisplayed()))
                .perform(click());
        onView(withId(R.layout.dialog_auth_progres)).check(doesNotExist());
    }

    @Test
    public void infoServerStatus() {
        ProblemArr problemArr = makeProblemArr(
                SIGNAL_LOST,
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                GOOGLE_MISSING,
                GOOGLE_OFF,
                PERMISSION_SMS_OFF
        );
        appStateSpy.prepProblems(problemArr);
        dialogsSpy.infoServerStatus(appStateSpy.checkForServer());

        onView(withText(stringRes(R.string.dialog_problems_server_out))).check(matches(isDisplayed()));
        onView(withText(stringRes(R.string.button_cancel))).check(matches(isDisplayed()));

        // should have been replaced with umbrella: PERMISSIONS_ANY_OFF
        onView(withText(PERMISSION_NET_OFF.problemListTxt)).check(doesNotExist());
        onView(withText(PERMISSION_SMS_OFF.problemListTxt)).check(doesNotExist());
        // should be shown as umbrella for any permission-off, here: replacing PERMISSION_NET_OFF, PERMISSION_SMS_OFF
        onView(withText(PERMISSIONS_ANY_OFF.problemListTxt)).perform(click());
        verify(problemFixerSpy, times(1)).fix(eq(PERMISSIONS_ANY_OFF));
        verify(dialogsSpy, times(1)).repeatInfoServerStatus();
        onView(withText(PERMISSIONS_ANY_OFF.problemListTxt)).check(doesNotExist());

        onView(withText(NETWORK_OFF.problemListTxt)).perform(click());
        verify(problemFixerSpy, times(1)).fix(eq(NETWORK_OFF));
        verify(dialogsSpy, times(2)).repeatInfoServerStatus();
        onView(withText(NETWORK_OFF.problemListTxt)).check(doesNotExist());

        onView(withText(SIGNAL_LOST.problemListTxt)).perform(click());
        verify(problemFixerSpy, times(1)).fix(eq(NETWORK_OFF));
        onView(withText(SIGNAL_LOST.problemListTxt)).check(doesNotExist());

        onView(withText(GOOGLE_MISSING.problemListTxt)).perform(click());
        verify(problemFixerSpy, times(1)).fix(eq(GOOGLE_MISSING));
        onView(withText(GOOGLE_MISSING.problemListTxt)).check(doesNotExist());

        onView(withText(GOOGLE_OFF.problemListTxt)).perform(click());
        verify(problemFixerSpy, times(1)).fix(eq(GOOGLE_OFF));
        onView(withText(GOOGLE_OFF.problemListTxt)).check(doesNotExist());

        onView(withText(stringRes(R.string.dialog_problems_server_ok))).check(matches(isDisplayed()));
        onView(withText(R.string.button_ok)).perform(click());

        onView(withId(R.layout.dialog_problem_multi_fix)).check(doesNotExist());
    }

    @Test
    public void locTrackerStart() {
        doReturn(null).when(appStateSpy).checkForTracking();

        // prepare app with tracking disabled
        locStorage.setTrackingEnabled(false);
        mainThread(() -> appGraph.info().askTrackingUpdateStatus(false, "", null, false));
        assertFalse(appStateSpy.isTrackingOn());
        assertFalse(notificationsSpy.isShowing(R.id.notif_tracking_on));
        onView(withId(R.id.button_tracking)).check(matches(matchesBackgroundColor(R.color.background_button_tracking_off)));


        // Cancel
        // ...........................................................
        dialogsSpy.locTrackerStart();
        onView(withText(stringRes(R.string.button_cancel))).perform(click());
        onView(withText(stringRes(R.string.dialog_tracking_button_start_now))).check(doesNotExist());
        verify(locActivatorMock, never()).disableAutoActivation();
        verify(locActivatorMock, never()).enableTracking((ProblemArr) isNull());
        verify(locActivatorMock, never()).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());

        // app state after cancel
        assertFalse(appStateSpy.isTrackingOn());
        assertFalse(notificationsSpy.isShowing(R.id.notif_tracking_on));
        onView(withId(R.id.button_tracking)).check(matches(matchesBackgroundColor(R.color.background_button_tracking_off)));


        // Start delayed
        // ...........................................................
        int daysExpect = 2;
        int hoursExpect = 15;
        int minutesExpect = 48;

        dialogsSpy.locTrackerStart();
        onView(withId(R.id.dialog_tracking_spinner_days)).perform(setNumber(daysExpect));
        onView(withId(R.id.dialog_tracking_spinner_hours)).perform(setNumber(hoursExpect));
        onView(withId(R.id.dialog_tracking_spinner_minutes)).perform(setNumber(minutesExpect));
        onView(withText(stringRes(R.string.dialog_tracking_button_start_delayed))).perform(click());
        onView(withText(stringRes(R.string.dialog_tracking_button_start_delayed))).check(doesNotExist());

        // resulting method calls
        verify(locActivatorMock, never()).disableAutoActivation();
        verify(locActivatorMock, never()).enableTracking(isNull());
        verify(locActivatorMock, times(1)).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());
        List<Integer> ints = acInt.getAllValues();
        int days = ints.get(0);
        int hours = ints.get(1);
        int minutes = ints.get(2);
        assertEquals(daysExpect, days);
        assertEquals(hoursExpect, hours);
        assertEquals(minutesExpect, minutes);

        // app state after DELAYED start
        assertFalse(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, never()).startTaskLoop(any(ProblemArr.class));
        verify(locTrackerSpy, never()).startTaskLoop(isNull());
        verify(eventReportSpy, never()).sendEventPosition(eq(EEventReport.TRACKING_ON));
        assertFalse(notificationsSpy.isShowing(R.id.notif_tracking_on));
        onView(withId(R.id.button_tracking)).check(matches(matchesBackgroundColor(R.color.background_button_tracking_off)));


        // Start immediately
        // ...........................................................
        doNothing().when(locTrackerSpy).startTaskLoop(any(ProblemArr.class));
        doNothing().when(locTrackerSpy).startTaskLoop(isNull());
        doNothing().when(eventReportSpy).sendEventPosition(eq(EEventReport.TRACKING_ON));

        dialogsSpy.locTrackerStart();
        onView(withText(stringRes(R.string.dialog_tracking_button_start_now))).perform(click());
        onView(withText(stringRes(R.string.dialog_tracking_button_start_now))).check(doesNotExist());

        // resulting method calls
        verify(appStateSpy, times(1)).checkForTracking();
        verify(locActivatorMock, times(1)).disableAutoActivation();
        verify(locActivatorMock, times(1)).enableTracking(isNull());
        // n times remains unchanged here (1 call was made in previous section)
        verify(locActivatorMock, times(1)).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());

        // app state after start
        assertTrue(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, times(1)).startTaskLoop(isNull());  // we mocked appState to return null
        verify(eventReportSpy, times(1)).sendEventPosition(eq(EEventReport.TRACKING_ON));
        assertTrue(notificationsSpy.isShowing(R.id.notif_tracking_on));
        onView(withId(R.id.button_tracking)).check(matches(matchesBackgroundColor(R.color.background_button_tracking_on)));
    }

    @Test
    public void locTrackerStop() {
        doNothing().when(locActivatorMock).activateAfter(anyInt(), anyInt(), anyInt());

        // prepare app with tracking disabled
        locStorage.setTrackingEnabled(true);
        mainThread(() -> appGraph.info().askTrackingUpdateStatus(true, "", null, false));
        assertTrue(appStateSpy.isTrackingOn());
        assertTrue(notificationsSpy.isShowing(R.id.notif_tracking_on));
        onView(withId(R.id.button_tracking)).check(matches(matchesBackgroundColor(R.color.background_button_tracking_on)));


        // Do not stop
        // ...........................................................
        dialogsSpy.locTrackerStop();
        onView(withText(stringRes(R.string.dialog_tracking_button_cancel))).perform(click());
        onView(withText(stringRes(R.string.dialog_tracking_button_cancel))).check(doesNotExist());
        verify(locActivatorMock, never()).disableAutoActivation();
        verify(locActivatorMock, never()).enableTracking(isNull());
        verify(locActivatorMock, never()).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());

        // app state after cancel
        assertTrue(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, never()).stopTaskLoop();
        assertTrue(notificationsSpy.isShowing(R.id.notif_tracking_on));
        onView(withId(R.id.button_tracking)).check(matches(matchesBackgroundColor(R.color.background_button_tracking_on)));
        verify(eventReportSpy, never()).sendEventPosition(eq(EEventReport.TRACKING_OFF));


        // Stop tracking
        // ...........................................................
        doNothing().when(locTrackerSpy).stopTaskLoop();
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(EMainTask.AUTOSTART_TRACKING), anyBoolean(), anyBoolean());
        doNothing().when(eventReportSpy).sendEventPosition(eq(EEventReport.TRACKING_OFF));

        int daysExpect = 7;
        int hoursExpect = 23;
        int minutesExpect = 59;

        dialogsSpy.locTrackerStop();
        onView(withId(R.id.dialog_tracking_spinner_days)).perform(setNumber(daysExpect));
        onView(withId(R.id.dialog_tracking_spinner_hours)).perform(setNumber(hoursExpect));
        onView(withId(R.id.dialog_tracking_spinner_minutes)).perform(setNumber(minutesExpect));
        onView(withText(stringRes(R.string.dialog_enable_tracking_button_stop))).perform(click());
        onView(withText(stringRes(R.string.dialog_enable_tracking_button_stop))).check(doesNotExist());

        // resulting method calls
        verify(locActivatorMock, times(1)).disableTracking();
        verify(locActivatorMock, times(1)).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());
        List<Integer> ints = acInt.getAllValues();
        int days = ints.get(0);
        int hours = ints.get(1);
        int minutes = ints.get(2);
        assertEquals(daysExpect, days);
        assertEquals(hoursExpect, hours);
        assertEquals(minutesExpect, minutes);

        // app state after stop tracking
        assertFalse(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, times(1)).stopTaskLoop();
        verify(mainLoopSpy, times(1)).enableTaskSingleRun(eq(EMainTask.AUTOSTART_TRACKING), eq(false), eq(false));
        verify(eventReportSpy, times(1)).sendEventPosition(eq(EEventReport.TRACKING_OFF));
        assertFalse(notificationsSpy.isShowing(R.id.notif_tracking_on));
        onView(withId(R.id.button_tracking)).check(matches(matchesBackgroundColor(R.color.background_button_tracking_off)));
    }

    @Test
    public void askEnableTracking() {

        // no button stop-tracking, no problems
        // ...........................................................
        appStateSpy.killProblemsAll();
        dialogsSpy.askEnableTracking(
                R.string.dialog_enable_tracking_smartloc_needs_location,
                R.string.dialog_enable_tracking_all_fixed,
                false, false,
                appStateSpy.checkForTracking());
        onView(withText(stringRes(R.string.dialog_enable_tracking_smartloc_needs_location))).check(doesNotExist());
        onView(withText(stringRes(R.string.dialog_enable_tracking_all_fixed))).check(matches(isDisplayed()));
        onView(withText(stringRes(R.string.dialog_enable_tracking_button_stop))).check(doesNotExist());
        onView(withText(stringRes(R.string.button_cancel))).check(doesNotExist());
        onView(withText(stringRes(R.string.button_ok))).perform(click());


        // with button stop-tracking, with problems
        // ...........................................................
        final ProblemArr problemArr = makeProblemArr(
                PERMISSION_LOC_OFF,
                RODO_DENIED,
                NETWORK_OFF,
                SIGNAL_LOST,
                ORDER_ON_TRACKING_OFF,
                TRACKING_OFF,
                GPS_OFF,
                SWITCH_TO_GPS
        );
        appStateSpy.prepProblems(problemArr);
        dialogsSpy.askEnableTracking(
                R.string.dialog_enable_tracking_smartloc_needs_location,
                R.string.dialog_enable_tracking_all_fixed,
                true, false,
                problemArr);

        onView(withText(stringRes(R.string.dialog_enable_tracking_smartloc_needs_location))).check(matches(isDisplayed()));
        onView(withText(stringRes(R.string.dialog_enable_tracking_all_fixed))).check(doesNotExist());
        onView(withText(stringRes(R.string.dialog_enable_tracking_button_stop))).check(matches(isDisplayed()));
        onView(withText(stringRes(R.string.button_cancel))).check(matches(isDisplayed()));

        // TU PRZERWAŁEM - TERAZ PO KOLEI FIXOWAĆ PROBLEMY I SPRAWDZAĆ

//        // should have been replaced with umbrella: PERMISSIONS_ANY_OFF
//        onView(withText(PERMISSION_NET_OFF.problemListTxt)).check(doesNotExist());
//        onView(withText(PERMISSION_SMS_OFF.problemListTxt)).check(doesNotExist());
//        // should be shown as umbrella for any permission-off, here: replacing PERMISSION_NET_OFF, PERMISSION_SMS_OFF
//        onView(withText(PERMISSIONS_ANY_OFF.problemListTxt)).perform(click());
//        verify(problemFixerSpy, times(1)).fix(eq(PERMISSIONS_ANY_OFF));
//        verify(dialogsSpy, times(1)).repeatInfoServerStatus();
//        onView(withText(PERMISSIONS_ANY_OFF.problemListTxt)).check(doesNotExist());
    }

    @Test
    public void repeatAskEnableTracking() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askEnableNetwork() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askEnableCamera() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
//
//    @Test
//    public void repeatAskEnableCamera() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }

    @Test
    public void askEnableGallery() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
//
//    @Test
//    public void repeatAskEnableGallery() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }

    @Test
    public void askEnableAuth() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
//
//    @Test
//    public void repeatAskEnableAuth() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }

    @Test
    public void askRodo() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askPhoneNo() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askInstallGoogle() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askTurnOnGoogle() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askPermissionsAll() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askDoExit() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askDoNotExit() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}