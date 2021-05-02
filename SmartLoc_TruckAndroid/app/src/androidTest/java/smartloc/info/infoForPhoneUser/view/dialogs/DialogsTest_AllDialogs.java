package smartloc.info.infoForPhoneUser.view.dialogs;

import android.graphics.drawable.Drawable;
import android.widget.ProgressBar;

import org.junit.Test;

import java.util.List;

import androidx.core.content.ContextCompat;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForServer.EEventReport;
import smartloc.main.controller.main.mainLoop.EMainTask;
import smartloc.testInstrImplementations.DialogsTestBase;
import smartloc.test_helpers.waiting_counters.WaitingThread;
import smartloc.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckPhone.R;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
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
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.HTTP_CONN_TIMEOUT;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.HTTP_SERV_NOT_FOUND;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.ORDER_ON_TRACKING_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PASSWORD_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_CAMERA_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_FILES_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_NET_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_SMS_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PHONE_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.RODO_DENIED;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.SERV_ACTIVATE_WINDOW_EXPIRED;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.SERV_INTERNAL_ERR;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.SERV_PASSWORD_REJECT;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.SERV_PHONE_UNKNOWN_TO_SERVER;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.SIGNAL_LOST;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.testInstrImplementations.ColorMatcherBackground.matchesBackgroundColor;
import static smartloc.testInstrImplementations.ColorMatcherText.withTextColor;
import static smartloc.utils.InstrTestUtils.isShowing;
import static smartloc.utils.InstrTestUtils.mainThread;
import static smartloc.utils.InstrTestUtils.makeProblemArr;
import static smartloc.utils.InstrTestUtils.selectSpinnerInDialog;
import static smartloc.utils.InstrTestUtils.setNumber;
import static smartloc.utils.InstrTestUtils.viewWithId;
import static smartloc.utils.InstrTestUtils.viewWithProblem;
import static smartloc.utils.InstrTestUtils.viewWithText;
import static smartloc.utils.InstrTestUtils.viewWithTextId;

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
        String buttonText = mockMain.getString(R.string.dialog_button_ok);

        dialogsSpy.cantCopyFromUnreadOrd();

        viewWithText(message).check(isShowing());
        viewWithText(buttonText).check(isShowing()).perform(click());
        viewWithText(message).check(doesNotExist());
    }

    @Test
    public void infoZeroCurrOrders() {
        String message = mockMain.getString(R.string.dialog_info_zero_curr_orders);
        String buttonText = mockMain.getString(R.string.dialog_button_ok);

        dialogsSpy.infoZeroCurrOrders();

        viewWithText(message).check(isShowing());
        viewWithText(buttonText).check(isShowing()).perform(click());
        viewWithText(message).check(doesNotExist());
    }

    @Test
    public void showAuthProgres() {
        when(appStateSpy.isAuthCheckerWorking()).thenReturn(true);

        dialogsSpy.showAuthProgres();

        // Espresso hangs on ProgressBars - we must replace animated drawable with static one
        stopPasswordProgressAnimation();

        viewWithTextId(R.string.dialog_info_auth_in_progres).check(isShowing());
        viewWithTextId(R.string.dialog_auth_firebase_id).check(isShowing());
        viewWithTextId(R.string.dialog_auth_password).check(isShowing());

        // TODO adjust when icons and progressbars get bound with actual state of auth
        viewWithId(R.id.auth_firebase_icon).check(isShowing());
        viewWithId(R.id.auth_password_progressbar).check(isShowing());

        viewWithTextId(R.string.button_auth_close_window_smartloc_continues).perform(click());
        viewWithId(R.layout.dialog_auth_progres).check(doesNotExist());
    }

    // fails
    @Test
    public void infoServerStatus_allProblems() {
        appStateSpy.prepProblems(makeProblemArr(
                RODO_DENIED,
                PHONE_MISSING,
                PASSWORD_MISSING,
                SIGNAL_LOST,
                SERV_PHONE_UNKNOWN_TO_SERVER,
                SERV_ACTIVATE_WINDOW_EXPIRED,
                SERV_PASSWORD_REJECT,
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                HTTP_CONN_TIMEOUT,
                HTTP_SERV_NOT_FOUND,
                SERV_INTERNAL_ERR,
                GOOGLE_MISSING,
                GOOGLE_OFF,
                PERMISSION_SMS_OFF
        ));

        dialogsSpy.infoServerStatus(appStateSpy.checkForServer());
        assertTrue(dialogsSpy.getDialogShowingNow() instanceof DialogFrag_Problems_ServerStatus);

        tapFixProblem(RODO_DENIED);
        tapFixProblem(PHONE_MISSING);
        tapFixProblem(PERMISSIONS_ANY_OFF);
        tapFixProblem(NETWORK_OFF);
        tapFixProblem(SIGNAL_LOST);
        tapFixProblem(GOOGLE_MISSING);
        tapFixProblem(GOOGLE_OFF);
        tapFixProblem(HTTP_CONN_TIMEOUT);
        tapFixProblem(HTTP_SERV_NOT_FOUND);
        tapFixProblem(SERV_INTERNAL_ERR);
        tapFixProblem(SERV_PHONE_UNKNOWN_TO_SERVER);
        tapFixProblem(SERV_ACTIVATE_WINDOW_EXPIRED);
        tapFixProblem(PASSWORD_MISSING);
        tapFixProblem(SERV_PASSWORD_REJECT);

        onView(withText(R.string.dialog_button_ok)).perform(click());
    }

    // fails
    @Test
    public void infoServerStatus_fewProblems() {
        appStateSpy.prepProblems(makeProblemArr(
                SIGNAL_LOST,
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                GOOGLE_MISSING,
                GOOGLE_OFF,
                PERMISSION_SMS_OFF
        ));
        dialogsSpy.infoServerStatus(appStateSpy.checkForServer());

        viewWithTextId(R.string.dialog_problems_server_out).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).check(isShowing());

        // should have been replaced with umbrella: PERMISSIONS_ANY_OFF
        viewWithProblem(PERMISSION_NET_OFF).check(doesNotExist());
        viewWithProblem(PERMISSION_SMS_OFF).check(doesNotExist());
        // should be shown as umbrella for any permission-off, here: replacing PERMISSION_NET_OFF, PERMISSION_SMS_OFF
        viewWithProblem(PERMISSIONS_ANY_OFF).check(isShowing());
        tapFixProblem(PERMISSIONS_ANY_OFF);
        verify(dialogsSpy, times(1)).repeatInfoServerStatus();

        tapFixProblem(NETWORK_OFF);
        verify(dialogsSpy, times(2)).repeatInfoServerStatus();

        tapFixProblem(SIGNAL_LOST);
        tapFixProblem(GOOGLE_MISSING);
        tapFixProblem(GOOGLE_OFF);

        viewWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
        onView(withText(R.string.dialog_button_ok)).perform(click());
        viewWithId(R.layout.dialog_problem_multi_fix).check(doesNotExist());
    }

    // fails
    @Test
    public void locTrackerStart() {
        doReturn(null).when(appStateSpy).checkForTracking();

        // prepare app with tracking disabled
        locStorage.setTrackingEnabled(false);
        mainThread(() -> appGraph.info().askTrackingUpdateStatus(false, "", null, false));
        assertFalse(appStateSpy.isTrackingOn());
        assertFalse(notificationsSpy.isShowing(R.id.notif_tracking_on));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_tracking_off)));


        // Cancel
        // ...........................................................
        dialogsSpy.locTrackerStart();
        viewWithTextId(R.string.dialog_button_cancel).perform(click());
        viewWithTextId(R.string.dialog_tracking_start_button_start_now).check(doesNotExist());
        verify(locActivatorSpy, never()).disableAutoActivation();
        verify(locActivatorSpy, never()).enableTracking((ProblemArr) isNull());
        verify(locActivatorSpy, never()).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());

        // app state after cancel
        assertFalse(appStateSpy.isTrackingOn());
        assertFalse(notificationsSpy.isShowing(R.id.notif_tracking_on));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_tracking_off)));


        // Start delayed
        // ...........................................................
        int daysExpect = 2;
        int hoursExpect = 15;
        int minutesExpect = 48;

        dialogsSpy.locTrackerStart();
        viewWithId(R.id.dialog_tracking_spinner_days).perform(setNumber(daysExpect));
        viewWithId(R.id.dialog_tracking_spinner_hours).perform(setNumber(hoursExpect));
        viewWithId(R.id.dialog_tracking_spinner_minutes).perform(setNumber(minutesExpect));
        viewWithTextId(R.string.dialog_tracking_start_button_start_delayed).perform(click());
        viewWithTextId(R.string.dialog_tracking_start_button_start_delayed).check(doesNotExist());

        // resulting method calls
        verify(locActivatorSpy, never()).disableAutoActivation();
        verify(locActivatorSpy, never()).enableTracking(isNull());
        verify(locActivatorSpy, times(1)).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());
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
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_tracking_off)));


        // Start immediately
        // ...........................................................
        doNothing().when(locTrackerSpy).startTaskLoop(any(ProblemArr.class));
        doNothing().when(locTrackerSpy).startTaskLoop(isNull());
        doNothing().when(eventReportSpy).sendEventPosition(eq(EEventReport.TRACKING_ON));

        dialogsSpy.locTrackerStart();
        viewWithTextId(R.string.dialog_tracking_start_button_start_now).perform(click());
        viewWithTextId(R.string.dialog_tracking_start_button_start_now).check(doesNotExist());

        // resulting method calls
        verify(appStateSpy, times(1)).checkForTracking();
        verify(locActivatorSpy, times(1)).disableAutoActivation();
        verify(locActivatorSpy, times(1)).enableTracking(isNull());
        // n times remains unchanged here (1 call was made in previous section)
        verify(locActivatorSpy, times(1)).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());

        // app state after start
        assertTrue(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, times(1)).startTaskLoop(isNull());  // we mocked appState to return null
        verify(eventReportSpy, times(1)).sendEventPosition(eq(EEventReport.TRACKING_ON));
        assertTrue(notificationsSpy.isShowing(R.id.notif_tracking_on));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_tracking_on)));
    }


    // fails
    @Test
    public void locTrackerStop() {
        doNothing().when(locActivatorSpy).activateAfter(anyInt(), anyInt(), anyInt());

        // prepare app with tracking disabled
        locStorage.setTrackingEnabled(true);
        mainThread(() -> appGraph.info().askTrackingUpdateStatus(true, "", null, false));
        assertTrue(appStateSpy.isTrackingOn());
        assertTrue(notificationsSpy.isShowing(R.id.notif_tracking_on));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_tracking_on)));


        // Do not stop
        // ...........................................................
        dialogsSpy.locTrackerStop();
        viewWithTextId(R.string.dialog_tracking_stop_button_dont_stop).perform(click());
        viewWithTextId(R.string.dialog_tracking_stop_button_dont_stop).check(doesNotExist());
        verify(locActivatorSpy, never()).disableAutoActivation();
        verify(locActivatorSpy, never()).enableTracking(isNull());
        verify(locActivatorSpy, never()).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());

        // app state after cancel
        assertTrue(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, never()).stopTaskLoop();
        assertTrue(notificationsSpy.isShowing(R.id.notif_tracking_on));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_tracking_on)));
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
        viewWithId(R.id.dialog_tracking_spinner_days).perform(setNumber(daysExpect));
        viewWithId(R.id.dialog_tracking_spinner_hours).perform(setNumber(hoursExpect));
        viewWithId(R.id.dialog_tracking_spinner_minutes).perform(setNumber(minutesExpect));
        viewWithTextId(R.string.dialog_tracking_stop_button_stop).perform(click());
        viewWithTextId(R.string.dialog_tracking_stop_button_stop).check(doesNotExist());

        // resulting method calls
        verify(locActivatorSpy, times(1)).disableTracking();
        verify(locActivatorSpy, times(1)).activateAfter(acInt.capture(), acInt.capture(), acInt.capture());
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
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_tracking_off)));
    }

    @Test
    public void askEnableTracking() {
        ProblemArr problemArr = makeProblemArr(
                PERMISSION_LOC_OFF,
                RODO_DENIED,
                NETWORK_OFF,
                SIGNAL_LOST,
                ORDER_ON_TRACKING_OFF,
                TRACKING_OFF,
                GPS_OFF,
                SWITCH_TO_GPS
        );

//        // no button stop-tracking, no problems
//        // ...........................................................
//        appStateSpy.killProblemsAll();
//        dialogsSpy.askEnableTracking(
//                false,
//                R.string.dialog_enable_tracking_smartloc_needs_location,
//                R.string.dialog_enable_tracking_all_fixed,
//                appStateSpy.checkForTracking());
//        viewWithTextId(R.string.dialog_enable_tracking_smartloc_needs_location).check(doesNotExist());
//        viewWithTextId(R.string.dialog_enable_tracking_all_fixed).check(isShowing());
////        viewWithTextId(R.string.dialog_tracking_stop_button_stop).check(doesNotExist());
//        viewWithTextId(R.string.dialog_button_cancel).check(doesNotExist());
//        viewWithTextId(R.string.dialog_button_ok).perform(click());


        // with problems, clicked CANCEL
        // // // // with button stop-tracking, with problems, clicked CANCEL
        // ...........................................................
//        doReturn(true).when(appStateSpy).isTrackingOn();
        appStateSpy.prepProblems(problemArr);
        dialogsSpy.askEnableTracking(
                false, R.string.dialog_enable_tracking_smartloc_needs_location,
                R.string.dialog_enable_tracking_all_fixed,
                appStateSpy.checkForTracking());

        viewWithTextId(R.string.dialog_enable_tracking_smartloc_needs_location).check(isShowing());
        viewWithTextId(R.string.dialog_enable_tracking_all_fixed).check(doesNotExist());
//        viewWithTextId(R.string.dialog_enable_tracking_button_stop_tracking).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());
        viewWithTextId(R.string.dialog_enable_tracking_smartloc_needs_location).check(doesNotExist());


//        // with button stop-tracking, with problems, clicked STOP TRACKING
//        // ...........................................................
//        appStateSpy.prepProblems(problemArr);
//        dialogsSpy.askEnableTracking(
//                false,
//                R.string.dialog_enable_tracking_smartloc_needs_location,
//                R.string.dialog_enable_tracking_all_fixed,
//                appStateSpy.checkForTracking());
//
//        viewWithTextId(R.string.dialog_enable_tracking_button_stop_tracking).perform(click());
//
//        // dialog "Stop tracking" should open now
//        assertTrue(dialogsSpy.getDialogShowingNow() instanceof DialogFrag_LocTrackerStop);
//        viewWithTextId(R.string.dialog_tracking_stop_message).check(isShowing());
//        viewWithTextId(R.string.dialog_tracking_stop_button_dont_stop).perform(click());
//        viewWithTextId(R.string.dialog_tracking_stop_button_dont_stop).check(doesNotExist());
//
//        // since the user did not stop tracking dialog askEnableTracking should return
//        viewWithTextId(R.string.dialog_enable_tracking_smartloc_needs_location).check(isShowing());
//        viewWithTextId(R.string.dialog_enable_tracking_button_stop_tracking).perform(click());
//
//        // dialog "Stop tracking" should open now
//        doNothing().when(locActivatorSpy).disableTracking();
//        doNothing().when(locActivatorSpy).activateAfter(anyInt(), anyInt(), anyInt());
//        viewWithTextId(R.string.dialog_tracking_stop_message).check(isShowing());
//        viewWithTextId(R.string.dialog_tracking_stop_button_stop).perform(click());
//        viewWithTextId(R.string.dialog_tracking_stop_message).check(doesNotExist());
//
//        // TU PRZERWAŁEM - DIALOG SIĘ NIE CHOWA
//        assertNull(dialogsSpy.getDialogShowingNow());


        // with problems, clicked each PROBLEM one-by-one
        // // with button stop-tracking, with problems, clicked each PROBLEM one-by-one
        // ...........................................................
        appStateSpy.prepProblems(problemArr);
        dialogsSpy.askEnableTracking(
                false, R.string.dialog_enable_tracking_smartloc_needs_location,
                R.string.dialog_enable_tracking_all_fixed,
                appStateSpy.checkForTracking());

        viewWithTextId(R.string.dialog_enable_tracking_smartloc_needs_location).check(isShowing());

        tapFixProblem(RODO_DENIED);
        tapFixProblem(PERMISSIONS_ANY_OFF);
        tapFixProblem(NETWORK_OFF);
        tapFixProblem(TRACKING_OFF);
        tapFixProblem(SWITCH_TO_GPS);
        tapFixProblem(SIGNAL_LOST);

        viewWithTextId(R.string.dialog_enable_tracking_smartloc_needs_location).check(doesNotExist());
        viewWithTextId(R.string.dialog_enable_tracking_all_fixed).check(isShowing());
//        viewWithTextId(R.string.dialog_enable_tracking_button_start_tracking).perform(click());
        viewWithTextId(R.string.dialog_button_ok).perform(click());
        viewWithTextId(R.string.dialog_enable_tracking_smartloc_needs_location).check(doesNotExist());
        viewWithTextId(R.string.dialog_enable_tracking_all_fixed).check(doesNotExist());
    }

    // fails
    @Test
    public void askEnableNetwork() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                SIGNAL_LOST
        ));
        dialogsSpy.askEnableNetwork(appStateSpy.checkForNetwork());
        viewWithTextId(R.string.dialog_problems_network).check(isShowing());

        tapFixProblem(PERMISSIONS_ANY_OFF);
        tapFixProblem(NETWORK_OFF);
        tapFixProblem(SIGNAL_LOST);

        viewWithTextId(R.string.dialog_problems_network_ok).check(isShowing());
        onView(withText(R.string.dialog_button_ok)).perform(click());
        viewWithTextId(R.string.dialog_problems_network_ok).check(doesNotExist());
    }

    // fails
    @Test
    public void askEnableCamera() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_FILES_OFF,
                PERMISSION_CAMERA_OFF
        ));
        dialogsSpy.askEnableCamera(appStateSpy.checkForCamera());
        viewWithTextId(R.string.dialog_problems_camera).check(isShowing());

        tapFixProblem(PERMISSION_FILES_OFF);
        tapFixProblem(PERMISSION_CAMERA_OFF);

        viewWithTextId(R.string.dialog_problems_camera_ok).check(isShowing());
        onView(withText(R.string.dialog_button_ok)).perform(click());
        viewWithTextId(R.string.dialog_problems_camera_ok).check(doesNotExist());
    }

    @Test
    public void askEnableGallery() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_FILES_OFF
        ));
        dialogsSpy.askEnableGallery(appStateSpy.checkForFiles());
        viewWithTextId(R.string.dialog_problems_files).check(isShowing());

        tapFixProblem(PERMISSION_FILES_OFF);

        viewWithTextId(R.string.dialog_problems_files_ok).check(isShowing());
        onView(withText(R.string.dialog_button_ok)).perform(click());
        viewWithTextId(R.string.dialog_problems_files_ok).check(doesNotExist());
    }

    // fails
    @Test
    public void askEnableAuth() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                SIGNAL_LOST,
                GOOGLE_MISSING,
                GOOGLE_OFF
        ));
        dialogsSpy.askEnableAuth(appStateSpy.checkForAuth());
        viewWithTextId(R.string.dialog_problems_auth).check(isShowing());

        tapFixProblem(PERMISSIONS_ANY_OFF);
        tapFixProblem(NETWORK_OFF);
        tapFixProblem(SIGNAL_LOST);
        tapFixProblem(GOOGLE_MISSING);
        tapFixProblem(GOOGLE_OFF);

        viewWithTextId(R.string.dialog_problems_auth_ok).check(isShowing());
        onView(withText(R.string.dialog_button_ok)).perform(click());
        viewWithTextId(R.string.dialog_problems_auth_ok).check(doesNotExist());
    }

    @Test
    public void askRodo() {
        // Accept RODO
        // ...........................................................
        reqsStorage.setRodoAccepted(false);
        assertFalse(appStateSpy.isRodoAccepted());

        dialogsSpy.askRodo();
        viewWithTextId(R.string.rodo_dialog_message).check(isShowing());

        viewWithTextId(R.string.rodo_accept_button_text).perform(click());
        viewWithTextId(R.string.rodo_dialog_message).check(doesNotExist());
        assertTrue(appStateSpy.isRodoAccepted());


        // Reject RODO
        // ...........................................................
        reqsStorage.setRodoAccepted(false);
        assertFalse(appStateSpy.isRodoAccepted());
        doNothing().when(mockMain).exitWithLocationSave();

        dialogsSpy.askRodo();

        viewWithTextId(R.string.rodo_dialog_message).check(isShowing());

        viewWithTextId(R.string.rodo_reject_button_text).perform(click());
        viewWithTextId(R.string.rodo_dialog_message).check(doesNotExist());
        assertFalse(appStateSpy.isRodoAccepted());
        verify(mockMain, times(1)).exitWithLocationSave();
    }

    @Test
    public void askPhoneNo_Cancel() {
        String phoneNo, countryName, countryCode;
        reqsStorage.setPhoneNo(null);
        reqsStorage.setPhoneCountryName(null);

        phoneNo = "555666888";
        // TODO test askPhoneNo and other dialogs in UiAutomator for situation when some external
        //  action pushed SmartLoc to background - what happens when it comes back to front (sms,
        //  phone call, switching to other app, locking the phone, etc)
        doNothing().when(mockMain).exitNoLocationSave();

        // clear saved dialog state from prev tests
        dialogsSpy.askPhoneNo();
        viewWithId(R.id.phone_number_edit_text).perform(clearText());
        viewWithTextId(R.string.button_quit_smartloc).perform(click());


        // Tapped CANCEL
        // ...........................................................
        dialogsSpy.askPhoneNo();

        viewWithTextId(R.string.dialog_phone_first_declare).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_disabled_text)));
        viewWithTextId(R.string.button_quit_smartloc).check(matches(withTextColor(R.color.dialog_button_enabled_text)));

        viewWithTextId(R.string.button_quit_smartloc).perform(click());
        assertNull(reqsStorage.getPhoneNo());
        verify(mockMain, times(2)).exitNoLocationSave();
        viewWithTextId(R.string.dialog_phone_first_declare).check(doesNotExist());


        // FIRST TIME entered phone No
        // ...........................................................
        // text for first phone
        // set country
        // set phone
        // bad phone - button "OK" disabled
        // correct phone - button "OK" enabled
        // click "OK": check reqsStorage for phone No
        dialogsSpy.askPhoneNo();
        viewWithTextId(R.string.dialog_phone_first_declare).check(isShowing());
        viewWithTextId(R.string.button_quit_smartloc).check(matches(withTextColor(R.color.dialog_button_enabled_text)));

        // phone empty
        viewWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_disabled_text)));
        viewWithId(R.id.dialog_button_yes).perform(click());
        viewWithTextId(R.string.dialog_phone_first_declare).check(isShowing());
        assertNull(reqsStorage.getPhoneNo());

        // phone too short
        viewWithId(R.id.phone_number_edit_text).perform(click(), typeText("11223344"));
        viewWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_disabled_text)));
        viewWithId(R.id.dialog_button_yes).perform(click());
        viewWithTextId(R.string.dialog_phone_first_declare).check(isShowing());
        assertNull(reqsStorage.getPhoneNo());

        // phone too long
        viewWithId(R.id.phone_number_edit_text).perform(clearText(), typeText("1122334455667"));
        viewWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_disabled_text)));
        viewWithId(R.id.dialog_button_yes).perform(click());
        viewWithTextId(R.string.dialog_phone_first_declare).check(isShowing());
        assertNull(reqsStorage.getPhoneNo());

        // phone bad characters
        // - bad characters are purged in TextEdit
        String phoneNoPurged = "112233";
        phoneNo = "a11a22b33c";
        viewWithId(R.id.phone_number_edit_text)
                .perform(click(), clearText(), typeText(phoneNo))
                .check(matches(withText(phoneNoPurged)));

        // cancel before saving phone
        // - nothing is saved
        // - app is exited
        doNothing().when(mockMain).exitNoLocationSave();
        countryName = "UA";
        selectSpinnerInDialog(R.id.phone_country_code_spinner, countryName);
        viewWithTextId(R.string.button_quit_smartloc).perform(click());
        verify(mockMain, times(3)).exitNoLocationSave();
        viewWithTextId(R.string.dialog_phone_change).check(doesNotExist());
        assertNull(dialogsSpy.getDialogShowingNow());
        assertNull(reqsStorage.getPhoneCountryName());
        assertNull(reqsStorage.getPhoneNo());

        // open again while still phone not saved
        // - last edit should show on opening again (until phone is saved in storage)
        dialogsSpy.askPhoneNo();
        viewWithId(R.id.phone_country_code_spinner).check(matches(withSpinnerText(countryName)));
        viewWithId(R.id.phone_number_edit_text).check(matches(withText(phoneNoPurged)));
    }

    @Test
    public void askPhoneNo_Save() {
        String phoneNo, countryName, countryCode;

        // phone correct - SAVE
        dialogsSpy.askPhoneNo();

        countryName = "DK";
        countryCode = "45";
        selectSpinnerInDialog(R.id.phone_country_code_spinner, countryName);

        phoneNo = "555666888";
        viewWithId(R.id.phone_number_edit_text).perform(click(), clearText(), typeText(phoneNo));
        viewWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_enabled_text)));

        viewWithId(R.id.dialog_button_yes).perform(click());
        viewWithTextId(R.string.dialog_phone_first_declare).check(doesNotExist());

        // phone is properly saved in storage
        assertEquals(countryName, reqsStorage.getPhoneCountryName());
        assertEquals(countryCode + phoneNo, reqsStorage.getPhoneNo());


        // CHANGE saved phone No - but CANCEL
        // ...........................................................
        // text for phone change
        // buttons for phone change
        // saved country and phone are showing
        String newPhoneNo = "999000888";
        String newCountryName = "RS";
        String newCountryCode = "381";

        dialogsSpy.askPhoneNo();
        viewWithTextId(R.string.dialog_phone_first_declare).check(doesNotExist());
        viewWithTextId(R.string.button_quit_smartloc).check(doesNotExist());
        viewWithTextId(R.string.dialog_phone_change).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).check(isShowing());

        viewWithId(R.id.phone_country_code_spinner).check(matches(withSpinnerText(countryName)));
        viewWithId(R.id.phone_number_edit_text).check(matches(withText(phoneNo)));

        viewWithId(R.id.phone_number_edit_text).perform(click(), clearText(), typeText(newPhoneNo));
        selectSpinnerInDialog(R.id.phone_country_code_spinner, newCountryName);

        // cancel
        viewWithTextId(R.string.dialog_button_cancel).perform(click());
        viewWithTextId(R.string.dialog_phone_change).check(doesNotExist());
        assertNull(dialogsSpy.getDialogShowingNow());
        assertEquals(countryName, reqsStorage.getPhoneCountryName());
        assertEquals(countryCode + phoneNo, reqsStorage.getPhoneNo());

        // until saved new - old phoneNo should show in dialog (unsaved edit should be ignored)
        dialogsSpy.askPhoneNo();
        viewWithId(R.id.phone_country_code_spinner).check(matches(withSpinnerText(countryName)));
        viewWithId(R.id.phone_number_edit_text).check(matches(withText(phoneNo)));


        // CHANGE saved phone No - and SAVE
        // ...........................................................
        viewWithId(R.id.phone_number_edit_text).perform(click(), clearText(), typeText(newPhoneNo));
        selectSpinnerInDialog(R.id.phone_country_code_spinner, newCountryName);

        // save
        viewWithId(R.id.dialog_button_yes).perform(click());
        viewWithTextId(R.string.dialog_phone_change).check(doesNotExist());
        assertNull(dialogsSpy.getDialogShowingNow());
        assertEquals(newCountryName, reqsStorage.getPhoneCountryName());
        assertEquals(newCountryCode + newPhoneNo, reqsStorage.getPhoneNo());

        // only now last edit should appear since it is already saved
        dialogsSpy.askPhoneNo();
        viewWithId(R.id.phone_country_code_spinner).check(matches(withSpinnerText(newCountryName)));
        viewWithId(R.id.phone_number_edit_text).check(matches(withText(newPhoneNo)));
    }

    @Test
    public void askInstallGoogle() {
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING));
        assertTrue(appStateSpy.hasProblem(GOOGLE_MISSING));

        // Cancel
        dialogsSpy.askInstallGoogle();
        viewWithText(GOOGLE_MISSING.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_fix_problem).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_cancel).perform(click());
        assertTrue(appStateSpy.hasProblem(GOOGLE_MISSING));

        // Fix
        dialogsSpy.askInstallGoogle();
        viewWithText(GOOGLE_MISSING.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_fix_problem).perform(click());
        assertFalse(appStateSpy.hasProblem(GOOGLE_MISSING));
    }

    @Test
    public void askTurnOnGoogle() {
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_OFF));
        assertTrue(appStateSpy.hasProblem(GOOGLE_OFF));

        // Cancel
        dialogsSpy.askTurnOnGoogle();
        viewWithText(GOOGLE_OFF.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_fix_problem).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_cancel).perform(click());
        assertTrue(appStateSpy.hasProblem(GOOGLE_OFF));

        // Fix
        dialogsSpy.askTurnOnGoogle();
        viewWithText(GOOGLE_OFF.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_fix_problem).perform(click());
        assertFalse(appStateSpy.hasProblem(GOOGLE_OFF));
    }

    @Test
    public void askPermissionsAll() {
        appStateSpy.prepProblems(makeProblemArr(PERMISSIONS_ANY_OFF));
        assertTrue(appStateSpy.hasProblem(PERMISSIONS_ANY_OFF));

        // Cancel
        dialogsSpy.askPermissionsAll();
        viewWithText(PERMISSIONS_ANY_OFF.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_fix_problem).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_cancel).perform(click());
        assertTrue(appStateSpy.hasProblem(PERMISSIONS_ANY_OFF));

        // Fix
        dialogsSpy.askPermissionsAll();
        viewWithText(PERMISSIONS_ANY_OFF.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_fix_problem).perform(click());
        assertFalse(appStateSpy.hasProblem(PERMISSIONS_ANY_OFF));
    }

    @Test
    public void askDoExit() {
        doNothing().when(mockMain).exitWithLocationSave();

        // Cancel
        dialogsSpy.askDoExit();
        viewWithTextId(R.string.dialog_quit).check(matches(isDisplayed()));
        viewWithTextId(R.string.button_quit_smartloc).check(matches(isDisplayed()));
        viewWithTextId(R.string.button_dont_quit).perform(click());
        verify(mockMain, never()).exitWithLocationSave();

        // Quit
        dialogsSpy.askDoExit();
        viewWithTextId(R.string.button_quit_smartloc).perform(click());
        verify(mockMain, times(1)).exitWithLocationSave();
    }

    @Test
    public void askDoNotExit() {
        doNothing().when(mockMain).exitWithLocationSave();

        // Cancel
        dialogsSpy.askDoNotExit();
        viewWithTextId(R.string.dialog_really_quit).check(matches(isDisplayed()));
        viewWithTextId(R.string.button_quit_smartloc).check(matches(isDisplayed()));
        viewWithTextId(R.string.button_dont_quit).perform(click());
        verify(mockMain, never()).exitWithLocationSave();

        // Quit
        dialogsSpy.askDoNotExit();
        viewWithTextId(R.string.button_quit_smartloc).perform(click());
        verify(mockMain, times(1)).exitWithLocationSave();
    }


    // ============================================================================================
    private void tapFixProblem(EProblem problem) {
        viewWithProblem(problem).perform(click());
        verify(problemFixerSpy, times(1)).fix(eq(problem));
        viewWithProblem(problem).check(doesNotExist());
    }

    /**
     * Tricky bit = Espresso hangs on ProgressBars - we must replace animated drawable with static one
     * source:
     * https://stackoverflow.com/questions/35186902/testing-progress-bar-on-android-with-espresso
     * others:
     * https://blog.baukunst.io/2015/05/test-your-ui-on-android-with-espresso-damn-you-progressbar/
     * https://gist.github.com/Mauin/62c24c8a53593c0a605e
     * https://www.reddit.com/r/androiddev/comments/9vl9s8/test_progress_dialog_with_espresso/
     */
    private void stopPasswordProgressAnimation() {
        DialogFrag_ProgressAuth dialog = ((DialogFrag_ProgressAuth) dialogsSpy.getDialogShowingNow());
        WaitingThread waitingThread = new WaitingThread(100, 2000) {
            ProgressBar progressBar;
            public boolean task() { return dialog.getProgressPassword() != null; }
        };
        waitingThread.start();
        WaitingUtils.joinWaitingThread(waitingThread);
        Drawable notAnimatedDrawable = ContextCompat.getDrawable(activityTestRule.getActivity(), R.drawable.main_but_exit);
        dialog.getProgressPassword().setIndeterminateDrawable(notAnimatedDrawable);
    }
}