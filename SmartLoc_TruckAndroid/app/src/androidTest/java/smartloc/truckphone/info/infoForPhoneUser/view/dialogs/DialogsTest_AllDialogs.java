package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.graphics.drawable.Drawable;
import android.widget.ProgressBar;

import org.junit.Test;

import java.sql.Date;
import java.util.List;

import androidx.core.content.ContextCompat;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.main.controller.requirements.RequirementsProblems;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto_AppLaunched;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static smartloc.truckphone.main.controller.requirements.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.main.controller.requirements.EProblem.GOOGLE_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.GPS_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.GSM_SIGNAL_LOST;
import static smartloc.truckphone.main.controller.requirements.EProblem.HTTP_CONN_TIMEOUT;
import static smartloc.truckphone.main.controller.requirements.EProblem.HTTP_SERV_NOT_FOUND;
import static smartloc.truckphone.main.controller.requirements.EProblem.NETWORK_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.ORDER_ON_TRACKING_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PASSWORD_MISSING;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_CAMERA_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_FILES_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_NET_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_SMS_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PHONE_MISSING;
import static smartloc.truckphone.main.controller.requirements.EProblem.RODO_DENIED;
import static smartloc.truckphone.main.controller.requirements.EProblem.SERV_ACTIVATE_WINDOW_EXPIRED;
import static smartloc.truckphone.main.controller.requirements.EProblem.SERV_INTERNAL_ERR;
import static smartloc.truckphone.main.controller.requirements.EProblem.SERV_PASSWORD_REJECT;
import static smartloc.truckphone.main.controller.requirements.EProblem.SERV_PHONE_UNKNOWN_TO_SERVER;
import static smartloc.truckphone.main.controller.requirements.EProblem.SWITCH_TO_GPS;
import static smartloc.truckphone.main.controller.requirements.EProblem.TRACKING_OFF;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.ColorMatcherBackground.matchesBackgroundColor;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.ColorMatcherText.withTextColor;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.mainThread;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;

public class DialogsTest_AllDialogs extends InstrTestBaseUiAuto_AppLaunched {

    @Test
    public void androidDaggerMocking() {
        doNothing().when(problemFixerSpy).fix(EProblem.GOOGLE_MISSING);

        when(appStateSpy.isRodoAccepted()).thenReturn(true);
        assertTrue(appStateSpy.isRodoAccepted());

        when(appStateSpy.isRodoAccepted()).thenReturn(false);
        assertFalse(appStateSpy.isRodoAccepted());

        problemFixerSpy.fix((EProblem.GOOGLE_MISSING));
    }

    @Test
    public void cantCopyFromUnreadOrd() {
        String message = main.getString(R.string.dialog_info_cant_copy_unread_order);
        String buttonText = main.getString(R.string.dialog_button_ok);

        mainThread(() -> dialogsSpy.dlgCantCopyFromUnreadOrd());

        uiWaitAssertVisible(uiByText(message));
        viewWithText_checkedIsShowing(buttonText).perform(click());
        assertNotExistsWithText(message);
    }

    @Test
    public void infoZeroCurrOrders() {
        String message = main.getString(R.string.dialog_info_zero_curr_orders);
        String buttonText = main.getString(R.string.dialog_button_ok);

        mainThread(() -> dialogsSpy.infoZeroCurrOrders());

        uiWaitAssertVisible(uiByText(message));
        viewWithText_checkedIsShowing(buttonText).perform(click());
        assertNotExistsWithText(message);
    }

    @Test
    public void showAuthProgres() {
        when(appStateSpy.isAuthCheckerWorking()).thenReturn(true);

        mainThread(() -> dialogsSpy.dlgShowAuthProgres());

        // Espresso hangs on ProgressBars - we must replace animated drawable with static one
        stopPasswordProgressAnimation();

        viewWaitWithTextId(R.string.dialog_info_auth_in_progres).check(isShowing());
        viewWaitWithTextId(R.string.dialog_auth_firebase_id).check(isShowing());
        viewWaitWithTextId(R.string.dialog_auth_password).check(isShowing());

        // TODO 9: adjust when icons and progressbars get bound with actual state of auth
        viewWithId(R.id.auth_firebase_icon).check(isShowing());
        viewWithId(R.id.auth_password_progressbar).check(isShowing());

        viewWaitWithTextId(R.string.button_auth_close_window_smartloc_continues).perform(click());
        viewWithId(R.layout.dialog_auth_progres).check(doesNotExist());
    }

    @Test
    public void askReminders() {
        mainLoopSpy.doNothingExceptInTasks();

        ProblemArr problems = makeProblemArr(
                RODO_DENIED,
                PHONE_MISSING,
                PASSWORD_MISSING,
                GSM_SIGNAL_LOST,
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
        );

        appStateSpy.prepProblems(problems);
        mainThread(() -> dialogsSpy.askReminders());

        viewWaitWithTextId(R.string.dialog_reminders_with_problems).check(isShowing());

        tapFixProblem(PHONE_MISSING);
        tapFixProblem(RODO_DENIED);
        tapFixProblem(PERMISSIONS_ANY_OFF);
        tapFixProblem(NETWORK_OFF);
        tapFixProblem(GSM_SIGNAL_LOST);
        tapFixProblem(GOOGLE_MISSING);
        tapFixProblem(GOOGLE_OFF);
        tapFixProblem(HTTP_SERV_NOT_FOUND);
        tapFixProblem(HTTP_CONN_TIMEOUT);
        tapFixProblem(SERV_INTERNAL_ERR);
        tapFixProblem(SERV_PHONE_UNKNOWN_TO_SERVER);
        tapFixProblem(SERV_PASSWORD_REJECT);
        tapFixProblem(SERV_ACTIVATE_WINDOW_EXPIRED);
        tapFixProblem(PASSWORD_MISSING);

        assertNotExistsWithTextId(R.string.dialog_reminders_with_problems);
        viewWaitWithTextId(R.string.dialog_reminders_ok).check(isShowing());
    }

    @Test
    public void infoServerStatus_allProblems() {
        appStateSpy.prepProblems(makeProblemArr(
                RODO_DENIED,
                PHONE_MISSING,
                PASSWORD_MISSING,
                GOOGLE_MISSING,
                GOOGLE_OFF,

                TRACKING_OFF,  // this will NOT show - not in REQUIREMENTS_SERVER_
                SWITCH_TO_GPS,  // this will NOT show - not in REQUIREMENTS_SERVER_
                GPS_OFF,  // this will NOT show - not in REQUIREMENTS_SERVER_

                GSM_SIGNAL_LOST,
                SERV_PHONE_UNKNOWN_TO_SERVER,
                SERV_ACTIVATE_WINDOW_EXPIRED,
                SERV_PASSWORD_REJECT,

                PERMISSION_NET_OFF,  // this will show under umbrella PERMISSIONS_ANY_OFF
                NETWORK_OFF,
                HTTP_CONN_TIMEOUT,
                HTTP_SERV_NOT_FOUND,
                SERV_INTERNAL_ERR,

                PERMISSION_SMS_OFF  // this will show under umbrella PERMISSIONS_ANY_OFF
        ));

        mainThread(() -> dialogsSpy.infoServerStatus());
        assertTrue(dialogsSpy.getDialogShowingNow() instanceof DialogFrag_Problems_FixServerConn);

        tapFixProblem(RODO_DENIED);
        tapFixProblem(PHONE_MISSING);
        tapFixProblem(PERMISSIONS_ANY_OFF);
        tapFixProblem(NETWORK_OFF);
        tapFixProblem(GSM_SIGNAL_LOST);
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

    @Test
    public void infoServerStatus_fewProblems() {
        appStateSpy.prepProblems(makeProblemArr(
                GSM_SIGNAL_LOST,
                PERMISSION_NET_OFF,
                GOOGLE_MISSING,
                GOOGLE_OFF,
                PERMISSION_SMS_OFF
        ));
        mainThread(() -> dialogsSpy.infoServerStatus());

        viewWaitWithTextId(R.string.dialog_problems_server_out).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).check(isShowing());

        // should have been replaced with umbrella: PERMISSIONS_ANY_OFF
        viewWithProblem(PERMISSION_NET_OFF).check(doesNotExist());
        viewWithProblem(PERMISSION_SMS_OFF).check(doesNotExist());
        // should be shown as umbrella for any permission-off, here: replacing PERMISSION_NET_OFF, PERMISSION_SMS_OFF
        viewWaitWithProblem(PERMISSIONS_ANY_OFF).check(isShowing());
        tapFixProblem(PERMISSIONS_ANY_OFF);
        verify(dialogsSpy, times(1)).repeatInfoServerStatus();

        tapFixProblem(GSM_SIGNAL_LOST);
        verify(dialogsSpy, times(2)).repeatInfoServerStatus();
        tapFixProblem(GOOGLE_MISSING);
        tapFixProblem(GOOGLE_OFF);

        viewWaitWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
        onView(withText(R.string.dialog_button_ok)).perform(click());
        viewWithId(R.layout.dialog_problem_multi_fix).check(doesNotExist());
    }

    @Test
    public void locTrackerStart() {
        ProblemArr problems = makeProblemArr(TRACKING_OFF);
        appStateSpy.prepProblems(problems);
        mainLoopSpy.doNothingExceptInTasks();

        // prepare app with tracking disabled
        locStorage.setTrackingEnabled(false);
        mainThread(() -> appGraph.info().updateUiAll(appStateSpy.checkAllRequirements()));
//        mainThread(() -> appGraph.info().updateUiAllNoDialog(appStateSpy.checkAllRequirements()));
//        mainThread(() -> appGraph.info().trackingAskUpdateStatus(
//                R.string.dialog_enable_tracking_from_notification_or_server_command,
//                R.string.dialog_enable_tracking_now_fixed,
//                problems, DIALOG_NEVER));
        assertFalse(appStateSpy.isTrackingOn());
        assertTrue(isNotifShowing(R.id.notif_ask_tracking));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_main_alarm)));


        // Cancel
        // ...........................................................
        mainThread(() -> dialogsSpy.dlgLocTrackerStart());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());
        assertNotExistsWithTextId(R.string.dialog_tracking_start_button_start_now);

        // resulting method calls
        verify(locActivatorSpy, never()).disableAutoActivation();
        verify(locActivatorSpy, never()).enableTracking(isNull());
        verify(locActivatorSpy, never()).setEnableTrackingAfter(acInt.capture(), acInt.capture(), acInt.capture());
        verify(appStateSpy, times(1)).checkForLocatingNow();

        // app state after cancel
        assertFalse(appStateSpy.isTrackingOn());
        assertTrue(isNotifShowing(R.id.notif_ask_tracking));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_main_alarm)));


        // Start delayed
        // ...........................................................
        doReturn(0L).when(utilsTimeSpy).nowMillis();
        int daysExpect = 2;
        int hoursExpect = 15;
        int minutesExpect = 48;
        Date dateExpect = new Date(daysExpect * config.ONE_DAY + hoursExpect * config.ONE_HOUR + minutesExpect * config.ONE_MINUTE);

        mainThread(() -> dialogsSpy.dlgLocTrackerStart());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_tracking_start_button_start_now));  // Espresso fails here in ver 30

        setDialogStartTracking_delayedTime(daysExpect, hoursExpect, minutesExpect);
        viewWaitWithTextId(R.string.dialog_tracking_start_button_start_delayed).perform(click());
        assertNotExistsWithTextId(R.string.dialog_tracking_start_button_start_delayed);
        verify(appStateSpy, times(2)).checkForLocatingNow();

        // resulting method calls
        verify(locActivatorSpy, never()).disableAutoActivation();
        verify(locActivatorSpy, never()).enableTracking(isNull());
        verify(locActivatorSpy, times(1)).setEnableTrackingAfter(acInt.capture(), acInt.capture(), acInt.capture());
        List<Integer> ints = acInt.getAllValues();
        int days = ints.get(0);
        int hours = ints.get(1);
        int minutes = ints.get(2);
        assertEquals(daysExpect, days);
        assertEquals(hoursExpect, hours);
        assertEquals(minutesExpect, minutes);

        // app state after DELAYED start
        assertEquals(dateExpect.getTime(), locStorage.getTrackingAutoActivateDate());
        assertFalse(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, never()).startTaskLoop(any(ProblemArr.class));
        verify(locTrackerSpy, never()).startTaskLoop(isNull());
        verify(eventReportSpy, never()).sendEventPosition(eq(EEventReport.TRACKING_ON), eq(true));
        assertTrue(isNotifShowing(R.id.notif_ask_tracking));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_main_alarm)));


        // Start immediately
        // ...........................................................
        reset(appStateSpy);
        appStateSpy.killProblemsAll();
        doNothing().when(locTrackerSpy).startTaskLoop(nullable(ProblemArr.class));
        doNothing().when(eventReportSpy).sendEventPosition(eq(EEventReport.TRACKING_ON), eq(true));

        mainThread(() -> dialogsSpy.dlgLocTrackerStart());
        viewWaitWithTextId(R.string.dialog_tracking_start_button_start_now).perform(click());
        assertNotExistsWithTextId(R.string.dialog_tracking_start_button_start_now);

        // resulting method calls
        verify(appStateSpy, times(3)).checkForLocatingNow();
        verify(locActivatorSpy, times(1)).disableAutoActivation();
        verify(locActivatorSpy, times(1)).enableTracking(isNull());
        // n times remains unchanged here (1 call was made in previous section)
        verify(locActivatorSpy, times(1)).setEnableTrackingAfter(acInt.capture(), acInt.capture(), acInt.capture());

        // app state after start
        assertTrue(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, times(1)).startTaskLoop(isNull());  // we mocked appState to return null
        verify(eventReportSpy, times(1)).sendEventPosition(eq(EEventReport.TRACKING_ON), eq(false));
        assertFalse(isNotifShowing(R.id.notif_ask_tracking));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_main_ok)));
    }

    @Test
    public void locTrackerStop() {
        appStateSpy.killProblemsAll();
        doReturn(true).when(appStateSpy).isGpsOn();
        doNothing().when(locActivatorSpy).setEnableTrackingAfter(anyInt(), anyInt(), anyInt());
        mainLoopSpy.doNothingExceptInTasks();

        // prepare app with tracking disabled
        locStorage.setTrackingEnabled(true);
        mainThread(() -> appGraph.info().updateUiAll(new RequirementsProblems(null, null, null, null)));
//        mainThread(() -> appGraph.info().updateUiAllNoDialog(new RequirementsProblems(null, null, null, null)));
//        mainThread(() -> appGraph.info().trackingAskUpdateStatus(
//                R.string.dialog_enable_tracking_from_notification_or_server_command,
//                R.string.dialog_enable_tracking_now_fixed,
//                null, DIALOG_NEVER));
        assertTrue(appStateSpy.isTrackingOn());
        assertFalse(isNotifShowing(R.id.notif_ask_tracking));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_main_ok)));


        // Do not stop
        // ...........................................................
        verify(locTrackerSpy, never()).stop();
        mainThread(() -> dialogsSpy.dlgLocTrackerStop());
        viewWaitWithTextId(R.string.dialog_tracking_stop_button_dont_stop).perform(click());
        assertNotExistsWithTextId(R.string.dialog_tracking_stop_button_dont_stop);
        verify(locActivatorSpy, never()).disableAutoActivation();
        verify(locActivatorSpy, never()).enableTracking(isNull());
        verify(locActivatorSpy, never()).setEnableTrackingAfter(acInt.capture(), acInt.capture(), acInt.capture());

        // app state after cancel
        assertTrue(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, never()).stop();
        assertFalse(isNotifShowing(R.id.notif_ask_tracking));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_main_ok)));
        verify(eventReportSpy, never()).sendEventPosition(eq(EEventReport.TRACKING_OFF), eq(true));


        // Stop tracking
        // ...........................................................
        doNothing().when(locTrackerSpy).stop();
//        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(EMainTask.MAINLOOP_AUTOSTART_TRACKING), anyBoolean(), anyBoolean());
        doNothing().when(eventReportSpy).sendEventPosition(eq(EEventReport.TRACKING_OFF), eq(true));
        appStateSpy.realCheckProblems(TRACKING_OFF);
        reset(locActivatorSpy);

        int daysExpect = 7;
        int hoursExpect = 23;
        int minutesExpect = 59;

        mainThread(() -> dialogsSpy.dlgLocTrackerStop());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_tracking_stop_button_dont_stop));
        setDialogStartTracking_delayedTime(daysExpect, hoursExpect, minutesExpect);
        viewWaitWithTextId(R.string.dialog_tracking_stop_button_stop).perform(click());
        assertNotExistsWithTextId(R.string.dialog_tracking_stop_button_stop);

        // resulting method calls
        verify(locActivatorSpy, times(1)).disableTracking();
        verify(locActivatorSpy, times(1)).setEnableTrackingAfter(acInt.capture(), acInt.capture(), acInt.capture());
        List<Integer> ints = acInt.getAllValues();
        int days = ints.get(0);
        int hours = ints.get(1);
        int minutes = ints.get(2);
        assertEquals(daysExpect, days);
        assertEquals(hoursExpect, hours);
        assertEquals(minutesExpect, minutes);

        // app state after stop tracking
        assertFalse(appStateSpy.isTrackingOn());
        verify(locTrackerSpy, times(1)).stop();
//        verify(mainLoopSpy, times(1)).enableTaskSingleRun(eq(EMainTask.MAINLOOP_AUTOSTART_TRACKING), eq(false), eq(false));
        verify(eventReportSpy, times(1)).sendEventPosition(eq(EEventReport.TRACKING_OFF), eq(false));
        assertTrue(isNotifShowing(R.id.notif_ask_tracking));
        viewWithId(R.id.button_tracking).check(matches(matchesBackgroundColor(R.color.background_button_main_alarm)));
    }

    @Test
    public void askEnableTracking() {
        ProblemArr problemArr = makeProblemArr(
                PERMISSION_LOC_OFF,
                RODO_DENIED,
                NETWORK_OFF,  // but NETWORK_OFF will never be shown since it does not affect tracking
                GSM_SIGNAL_LOST,
                ORDER_ON_TRACKING_OFF,
                TRACKING_OFF,  // but TRACKING_OFF will never be shown among problems - see: comment in DialogFrag_Problems_FixLocating constructor
                GPS_OFF,
                SWITCH_TO_GPS  // but SWITCH_TO_GPS will never be shown covered by its parent GPS_OFF
        );


        // with problems, clicked CANCEL
        // ...........................................................
        appStateSpy.prepProblems(problemArr);
        mainThread(() -> dialogsSpy.askFixLocating(
                false, R.string.dialog_enable_tracking_from_notification_or_server_command,
                R.string.dialog_enable_tracking_now_fixed
        ));

        viewWaitWithTextId(R.string.dialog_enable_tracking_from_notification_or_server_command).check(isShowing());
        assertNotExistsWithTextId(R.string.dialog_enable_tracking_now_fixed);
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());
        assertNotExistsWithTextId(R.string.dialog_enable_tracking_from_notification_or_server_command);


        // with problems, clicked each PROBLEM one-by-one
        // ...........................................................
        appStateSpy.prepProblems(problemArr);
        mainThread(() -> dialogsSpy.askFixLocating(
                false, R.string.dialog_enable_tracking_from_notification_or_server_command,
                R.string.dialog_enable_tracking_now_fixed
        ));
        uiWaitAssertVisible(uiByTextId(R.string.dialog_enable_tracking_from_notification_or_server_command)); // Espresso fails here in ver 30

        tapFixProblem(RODO_DENIED);
        tapFixProblem(PERMISSIONS_ANY_OFF);
        tapFixProblem(GSM_SIGNAL_LOST);
//        tapFixProblem(TRACKING_OFF);  // this problem should never show here
        tapFixProblem(GPS_OFF);
//        tapFixProblem(SWITCH_TO_GPS);  // this problem should never show here
        tapFixProblem(NETWORK_OFF);  // this problem should never show here
        // ...now all problems should have been fixed...


        // ...with NO problems
        // ...........................................................
        assertNotExistsWithTextId(R.string.dialog_enable_tracking_from_notification_or_server_command);
        viewWaitWithTextId(R.string.dialog_enable_tracking_now_fixed).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());
        assertNotExistsWithTextId(R.string.dialog_enable_tracking_from_notification_or_server_command);
        assertNotExistsWithTextId(R.string.dialog_enable_tracking_now_fixed);
    }

    @Test
    public void askEnableNetwork() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                GSM_SIGNAL_LOST
        ));
        mainThread(() -> dialogsSpy.dlgAskEnableNetwork());
        viewWaitWithTextId(R.string.dialog_problems_network).check(isShowing());

        tapFixProblem(PERMISSIONS_ANY_OFF);
        tapFixProblem(NETWORK_OFF);
        tapFixProblem(GSM_SIGNAL_LOST);

        viewWaitWithTextId(R.string.dialog_problems_network_ok).check(isShowing());
        onView(withText(R.string.dialog_button_ok)).perform(click());
        assertNotExistsWithTextId(R.string.dialog_problems_network_ok);
    }

    @Test
    public void askEnableCamera() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_FILES_OFF,
                PERMISSION_CAMERA_OFF
        ));
        mainThread(() -> dialogsSpy.dlgAskEnableCamera());
        viewWaitWithTextId(R.string.dialog_problems_camera).check(isShowing());

        tapFixProblem(PERMISSION_FILES_OFF);
        tapFixProblem(PERMISSION_CAMERA_OFF);

        viewWaitWithTextId(R.string.dialog_problems_camera_ok).check(isShowing());
        onView(withText(R.string.dialog_button_ok)).perform(click());
        assertNotExistsWithTextId(R.string.dialog_problems_camera_ok);
    }

    @Test
    //  https://github.com/android/android-test/issues/751
    //  https://stackoverflow.com/questions/39457305/android-testing-waited-for-the-root-of-the-view-hierarchy-to-have-window-focus
    //   onView(allOf(withText(text)))
    //        .inRoot(isDialog())
    //        .check(matches(isDisplayed()))
    public void askEnableGallery() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_FILES_OFF
        ));

        // Cancel
        // ...........................................................
        mainThread(() -> dialogsSpy.dlgAskEnableGallery());
        viewWaitWithTextId(R.string.dialog_problems_files).check(isShowing());
        onView(withText(R.string.dialog_button_cancel)).perform(click());
        assertNotExistsWithTextId(R.string.dialog_problems_files_ok);

        // Fix - no message, the dialog just disappears
        // ...........................................................
        mainThread(() -> dialogsSpy.dlgAskEnableGallery());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_problems_files));  // Espresso fails here in ver 30

        tapFixProblem(PERMISSION_FILES_OFF);
        assertNotExistsWithTextId(R.string.dialog_problems_files);
    }

    @Test
    public void askEnableAuth() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                GSM_SIGNAL_LOST,
                GOOGLE_MISSING,
                GOOGLE_OFF
        ));
        mainThread(() -> dialogsSpy.dlgAskEnableAuth());
        viewWaitWithTextId(R.string.dialog_problems_auth).check(isShowing());

        tapFixProblem(PERMISSIONS_ANY_OFF);
        tapFixProblem(NETWORK_OFF);
        tapFixProblem(GSM_SIGNAL_LOST);
        tapFixProblem(GOOGLE_MISSING);
        tapFixProblem(GOOGLE_OFF);

        uiWaitAssertVisible(uiByTextId(R.string.dialog_problems_auth_ok));
        onView(withText(R.string.dialog_button_ok)).perform(click());
        assertNotExistsWithTextId(R.string.dialog_problems_auth_ok);
    }

    @Test
    public void askRodo() {
        // Accept RODO
        // ...........................................................
        appStateSpy.realCheckProblems(RODO_DENIED);
        reqsStorage.setRodoAccepted(false);
        assertFalse(appStateSpy.isRodoAccepted());

        mainThread(() -> dialogsSpy.askRodo());
        viewWaitWithTextId(R.string.dialog_rodo_message).check(isShowing());

        viewWaitWithTextId(R.string.rodo_accept_button_text).perform(click());
        assertNotExistsWithTextId(R.string.dialog_rodo_message);
        assertTrue(appStateSpy.isRodoAccepted());


        // Reject RODO
            // ...........................................................
        reqsStorage.setRodoAccepted(false);
        assertFalse(appStateSpy.isRodoAccepted());
//        doNothing().when(testMain).exitWithLocationSave();
        doNothing().when(exitDoorSpy).exitNoLocationSave();

        mainThread(() -> dialogsSpy.askRodo());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_rodo_message));  // Espresso fails here in ver 30

        viewWaitWithTextId(R.string.dialog_rodo_reject_button_text).perform(click());
        assertNotExistsWithTextId(R.string.dialog_rodo_message);
        assertFalse(appStateSpy.isRodoAccepted());
        verify(exitDoorSpy, times(1)).exitNoLocationSave();
    }

    @Test
    public void askPhoneNo_Cancel() {
        String phoneNo, countryName, countryCode;
        reqsStorage.setPhoneNo(null);
        reqsStorage.setPhoneCountryName(null);

        phoneNo = "555666888";
        // TODO 9: test askPhoneNo and other dialogs in UiAutomator for situation when some external
        //  action pushed SmartLoc to background - what happens when it comes back to front (sms,
        //  phone call, switching to other app, locking the phone, etc)
        doNothing().when(exitDoorSpy).exitNoLocationSave();

        // clear saved dialog state from prev tests
        mainThread(() -> dialogsSpy.askPhoneNo());
        viewWithId(R.id.phone_number_edit_text).perform(clearText());
        viewWaitWithTextId(R.string.dialog_button_quit_smartloc).perform(click());


        // Tapped CANCEL
        // ...........................................................
        mainThread(() -> dialogsSpy.askPhoneNo());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_phone_first_declare));

        viewWaitWithTextId(R.string.dialog_phone_first_declare).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_disabled_text)));
        viewWaitWithTextId(R.string.dialog_button_quit_smartloc).check(matches(withTextColor(R.color.dialog_button_enabled_text)));

        viewWaitWithTextId(R.string.dialog_button_quit_smartloc).perform(click());
        assertNull(reqsStorage.getPhoneNo());
        verify(exitDoorSpy, times(2)).exitNoLocationSave();
        assertNotExistsWithTextId(R.string.dialog_phone_first_declare);


        // FIRST TIME entered phone No
        // ...........................................................
        // text for first phone
        // set country
        // set phone
        // bad phone - button "OK" disabled
        // correct phone - button "OK" enabled
        // click "OK": check reqsStorage for phone No
        mainThread(() -> dialogsSpy.askPhoneNo());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_phone_first_declare));  // Espresso fails here in ver 30
        viewWaitWithTextId(R.string.dialog_button_quit_smartloc).check(matches(withTextColor(R.color.dialog_button_enabled_text)));

        // phone empty
        viewWaitWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_disabled_text)));
        viewWithId(R.id.dialog_button_yes).perform(click());
        viewWaitWithTextId(R.string.dialog_phone_first_declare).check(isShowing());
        assertNull(reqsStorage.getPhoneNo());

        // phone too short
        espressoWriteTextInView(R.id.phone_number_edit_text, "11223344", true, click());
        viewWaitWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_disabled_text)));
        viewWithId(R.id.dialog_button_yes).perform(click());
        viewWaitWithTextId(R.string.dialog_phone_first_declare).check(isShowing());
        assertNull(reqsStorage.getPhoneNo());

        // phone too long
        espressoWriteTextInView(R.id.phone_number_edit_text, "1122334455667", true, clearText());
        device.pressBack();  // hide keyboard - on small screens will obstruct the button and test will fail
        viewWaitWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_disabled_text)));
        viewWithId(R.id.dialog_button_yes).perform(click());
        viewWaitWithTextId(R.string.dialog_phone_first_declare).check(isShowing());
        assertNull(reqsStorage.getPhoneNo());

        // phone bad characters
        // - bad characters are purged in TextEdit
        String phoneNoPurged = "112233";
        phoneNo = "a11a22b33c";
        espressoWriteTextInView(R.id.phone_number_edit_text, phoneNo, true, click(), clearText())
//        viewWithId(R.id.phone_number_edit_text)
//                .perform(click(), clearText(), typeText(phoneNo))
                .check(matches(withText(phoneNoPurged)));
        device.pressBack();  // hide keyboard - on small screens will obstruct the button and test will fail

        // cancel before saving phone
        // - nothing is saved
        // - app is exited
        doNothing().when(exitDoorSpy).exitNoLocationSave();
        countryName = "UA";
        selectSpinnerInDialog(R.id.phone_country_code_spinner, countryName, true);
        viewWaitWithTextId(R.string.dialog_button_quit_smartloc).perform(click());
        verify(exitDoorSpy, times(3)).exitNoLocationSave();
        assertNotExistsWithTextId(R.string.dialog_phone_change);
        assertNull(dialogsSpy.getDialogShowingNow());
        assertNull(reqsStorage.getPhoneCountryName());
        assertNull(reqsStorage.getPhoneNo());

        // open again while still phone not saved
        // - last edit should show on opening again (until phone is saved in storage)
        mainThread(() -> dialogsSpy.askPhoneNo());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_phone_first_declare));
        viewWithId(R.id.phone_country_code_spinner).check(matches(withSpinnerText(countryName)));
        viewWithId(R.id.phone_number_edit_text).check(matches(withText(phoneNoPurged)));
    }

    @Test  // FIXME 0: fix test on ver 24
    public void askPhoneNo_Save() {
        String phoneNo, countryName, countryCode;

        // phone correct - SAVE
        mainThread(() -> dialogsSpy.askPhoneNo());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_phone_first_declare));  // Espresso fails here in ver 30

        countryName = "DK";
        countryCode = "45";
        selectSpinnerInDialog(R.id.phone_country_code_spinner, countryName, true);

        phoneNo = "555666888";
        espressoWriteTextInView(R.id.phone_number_edit_text, phoneNo, true, click(), clearText());
//        viewWithId(R.id.phone_number_edit_text).perform(click(), clearText(), typeText(phoneNo));
        device.pressBack();  // hide keyboard - on small screens will obstruct the button and test will fail
        viewWaitWithTextId(R.string.dialog_button_ok).check(matches(withTextColor(R.color.dialog_button_enabled_text)));

        viewWithId(R.id.dialog_button_yes).perform(click());
        assertNotExistsWithTextId(R.string.dialog_phone_first_declare);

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

        mainThread(() -> dialogsSpy.askPhoneNo());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_phone_change)); // Espresso fails here in ver 30
        assertNotExistsWithTextId(R.string.dialog_phone_first_declare);
        assertNotExistsWithTextId(R.string.dialog_button_quit_smartloc);
        viewWaitWithTextId(R.string.dialog_phone_change).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).check(isShowing());

        viewWithId(R.id.phone_country_code_spinner).check(matches(withSpinnerText(countryName)));
        viewWithId(R.id.phone_number_edit_text).check(matches(withText(phoneNo)));

        espressoWriteTextInView(R.id.phone_number_edit_text, newPhoneNo, true, click(), clearText());
//        viewWithId(R.id.phone_number_edit_text).perform(click(), clearText(), typeText(newPhoneNo));
        selectSpinnerInDialog(R.id.phone_country_code_spinner, newCountryName, true);

        // cancel
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());
        assertNotExistsWithTextId(R.string.dialog_phone_change);
        assertNull(dialogsSpy.getDialogShowingNow());
        assertEquals(countryName, reqsStorage.getPhoneCountryName());
        assertEquals(countryCode + phoneNo, reqsStorage.getPhoneNo());

        // until saved new - old phoneNo should show in dialog (unsaved edit should be ignored)
        mainThread(() -> dialogsSpy.askPhoneNo());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_phone_change)); // Espresso fails here in ver 30
        viewWithId(R.id.phone_country_code_spinner).check(matches(withSpinnerText(countryName)));
        viewWithId(R.id.phone_number_edit_text).check(matches(withText(phoneNo)));


        // CHANGE saved phone No - and SAVE
        // ...........................................................
        espressoWriteTextInView(R.id.phone_number_edit_text, newPhoneNo, true, click(), clearText());
//        viewWithId(R.id.phone_number_edit_text).perform(click(), clearText(), typeText(newPhoneNo));
        selectSpinnerInDialog(R.id.phone_country_code_spinner, newCountryName, true);

        // save
        viewWithId(R.id.dialog_button_yes).perform(click());
        assertNotExistsWithTextId(R.string.dialog_phone_change);
        assertNull(dialogsSpy.getDialogShowingNow());
        assertEquals(newCountryName, reqsStorage.getPhoneCountryName());
        assertEquals(newCountryCode + newPhoneNo, reqsStorage.getPhoneNo());

        // only now last edit should appear since it is already saved
        mainThread(() -> dialogsSpy.askPhoneNo());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_phone_change)); // Espresso fails here in ver 30
        viewWithId(R.id.phone_country_code_spinner).check(matches(withSpinnerText(newCountryName)));
        viewWithId(R.id.phone_number_edit_text).check(matches(withText(newPhoneNo)));
    }

    @Test
    public void askInstallGoogle() {
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING));
        assertTrue(appStateSpy.hasProblem(GOOGLE_MISSING));

        // Cancel
        mainThread(() -> dialogsSpy.askInstallGoogle());
        viewWaitWithTextId(GOOGLE_MISSING.dialogTxt).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_fix_problem).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());
        assertTrue(appStateSpy.hasProblem(GOOGLE_MISSING));

        // Fix
        mainThread(() -> dialogsSpy.askInstallGoogle());
        viewWaitWithTextId(GOOGLE_MISSING.dialogTxt).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_fix_problem).perform(click());
        assertFalse(appStateSpy.hasProblem(GOOGLE_MISSING));
    }

    @Test
    public void askTurnOnGoogle() {
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_OFF));
        assertTrue(appStateSpy.hasProblem(GOOGLE_OFF));

        // Cancel
        mainThread(() -> dialogsSpy.askTurnOnGoogle());
        viewWaitWithTextId(GOOGLE_OFF.dialogTxt).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_fix_problem).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());
        assertTrue(appStateSpy.hasProblem(GOOGLE_OFF));

        // Fix
        mainThread(() -> dialogsSpy.askTurnOnGoogle());
        uiWaitAssertVisible(uiByTextId(GOOGLE_OFF.dialogTxt)); // Espresso fails here in ver 30
        viewWaitWithTextId(GOOGLE_OFF.dialogTxt).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_fix_problem).perform(click());
        assertFalse(appStateSpy.hasProblem(GOOGLE_OFF));
    }

    @Test
    public void askPermissionsAll() {
        appStateSpy.prepProblems(makeProblemArr(PERMISSIONS_ANY_OFF));
        assertTrue(appStateSpy.hasProblem(PERMISSIONS_ANY_OFF));

        // Cancel
        mainThread(() -> dialogsSpy.dlgAskPermissionsAll());
        viewWaitWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_fix_problem).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());
        assertTrue(appStateSpy.hasProblem(PERMISSIONS_ANY_OFF));

        // Fix
        mainThread(() -> dialogsSpy.dlgAskPermissionsAll());
        viewWaitWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_fix_problem).perform(click());
        assertFalse(appStateSpy.hasProblem(PERMISSIONS_ANY_OFF));
    }

    // TU PRZERWAŁEM: TODO 0: fix all dialogs: err DIALOG_CREATION_FAILED - then run all
    //                 instrumented tests
    @Test
    public void askDoExit() {
        doNothing().when(exitDoorSpy).exitWithLocationSave();

        // Cancel
        mainThread(() -> dialogsSpy.dlgAskDoExit());
        viewWaitWithTextId(R.string.dialog_quit).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_quit_smartloc).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_dont_quit).perform(click());
        verify(exitDoorSpy, never()).exitWithLocationSave();

        // Quit
        mainThread(() -> dialogsSpy.dlgAskDoExit());
        viewWaitWithTextId(R.string.dialog_button_quit_smartloc).perform(click());
        verify(exitDoorSpy, times(1)).exitWithLocationSave();
    }

    @Test
    public void askDoNotExit() {
        doNothing().when(exitDoorSpy).exitWithLocationSave();

        // Cancel
        mainThread(() -> dialogsSpy.dlgAskDoNotExit());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_really_quit));  // Espresso fails here in ver 30
        viewWaitWithTextId(R.string.dialog_button_quit_smartloc).check(matches(isDisplayed()));
        viewWaitWithTextId(R.string.dialog_button_dont_quit).perform(click());
        verify(exitDoorSpy, never()).exitWithLocationSave();

        // Quit
        mainThread(() -> dialogsSpy.dlgAskDoNotExit());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_button_quit_smartloc));
        viewWaitWithTextId(R.string.dialog_button_quit_smartloc).perform(click());
        verify(exitDoorSpy, times(1)).exitWithLocationSave();
    }


    // ============================================================================================
    private void tapFixProblem(EProblem problem) {
        viewWaitWithProblem(problem).perform(click());
        verify(problemFixerSpy, times(1)).fix(eq(problem));
        viewWithId(problem.problemListTxt).check(doesNotExist());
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
//        DialogFrag_ProgressAuth dialog = ((DialogFrag_ProgressAuth) dialogsSpy.getDialogShowingNow()
        WaitingThread waitingThread = new WaitingThread(100, 2000) {
            ProgressBar progressBar;

            public boolean task() {
                DialogFrag_ProgressAuth dialog = ((DialogFrag_ProgressAuth) dialogsSpy.getDialogShowingNow());
                return dialog != null && dialog.getProgressPassword() != null;
            }
        };
        waitingThread.start();
        WaitingUtils.joinWaitingThread(waitingThread);
        Drawable notAnimatedDrawable = ContextCompat.getDrawable(visibilityChecker.getCurrentActivity(), R.drawable.main_but_exit);
//        Drawable notAnimatedDrawable = ContextCompat.getDrawable(activityTestRule.getActivity(), R.drawable.main_but_exit);
        ((DialogFrag_ProgressAuth) dialogsSpy.getDialogShowingNow())
                .getProgressPassword().setIndeterminateDrawable(notAnimatedDrawable);
//        dialog.getProgressPassword().setIndeterminateDrawable(notAnimatedDrawable);
    }
}