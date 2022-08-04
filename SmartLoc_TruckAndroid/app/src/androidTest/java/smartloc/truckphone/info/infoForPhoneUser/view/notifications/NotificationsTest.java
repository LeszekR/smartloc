package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import org.junit.Before;
import org.junit.Test;

import androidx.annotation.RequiresApi;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.MESSAGE_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.ORDER_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_REMINDERS;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;

public class NotificationsTest extends InstrTestBase {


    @Before
    public void setUp() {
        super.setUp();
        doNothing().when(mainLoopEngineSpy).startLoop(isNull(), anyLong());
        doNothing().when(mainLoopEngineSpy).startLoop(any(ProblemArr.class), anyLong());

//        System.out.println("====> TURN PHONE GPS OFF manually - otherwise some tests will fail here.");
    }

    // ============================================================================================
    @Test
    public void showCancelNotificationsAll() {
        uiCheckShowCancelNotification(
                R.string.notif_reminders_title,
                () -> notifications.showAskReminders(),
                () -> notifications.cancelAskReminders());

        uiCheckShowCancelNotification(
                R.string.problem_msg_new_notif_title,
                () -> notifications.showNewMessage(),
                () -> notifications.cancelNewMessage());

        uiCheckShowCancelNotification(
                R.string.problem_order_new_notif_title,
                () -> notifications.showNewOrder(),
                () -> notifications.cancelNewOrder());

        uiCheckShowCancelNotification(
                R.string.problem_tracking_off_notif_title,
                () -> notifications.showAskTracking(),
                () -> notifications.cancelAskTracking());

        uiCheckShowCancelNotification(
                R.string.problem_gps_off_notif_title,
                () -> notifications.showAskGps(),
                () -> notifications.cancelAskGps());

//        uiCheckShowCancelNotification(
//                R.string.problem_switch_to_gps_notif_title,
//                () -> notifications.showAskSwitchToGps(),
//                () -> notifications.cancelAskSwitchToGps());
    }

    @Test  // FIXED: 22-03-31
    public void showAskReminders() {
        // CASE 1: no problems
        uiShowWaitClick_Notification(
                () -> notifications.showAskReminders(),
                R.string.notif_reminders_title,
                R.string.dialog_reminders_ok);
        espressoClick_TextId(R.string.dialog_button_ok);
        deviceWaitForGone(uiByTextContainsId(R.string.dialog_reminders_ok));


        // CASE 2: has some problems
        appStateSpy.prepProblems(makeProblemArr(
                EProblem.RODO_DENIED, EProblem.GOOGLE_MISSING
        ));
        uiShowWaitClick_Notification(
                () -> notifications.showAskReminders(),
                R.string.notif_reminders_title,
                R.string.dialog_reminders_with_problems);
    }

    @Test  // FIXME 0: fix test on ver 23
    public void showNewMessage() {
        uiShowWaitClick_Notification(
                () -> notifications.showNewMessage(),
                R.string.problem_msg_new_notif_title,
                R.string.activity_messages_title);
    }

    @Test  // FIXME 0: fix test on ver 23
    public void showNewOrder() {
        uiShowWaitClick_Notification(
                () -> notifications.showNewOrder(),
                R.string.problem_order_new_notif_title,
                R.string.activity_orders_all_title);
    }

    @RequiresApi(25)  // for unknown reason UiAutomator never finds text "THANKS" in GoogleGpsDialog on SDK 23,24
    @Test
    public void showAskTracking() {
        // prevent showing GoogleGpsDialog
        assertTrue(appStateSpy.isGpsOn());

        // mock turn off tracking
        appStateSpy.makeProblem(TRACKING_OFF);
        assertTrue(appStateSpy.hasProblem(TRACKING_OFF));

        uiShowWaitClick_Notification(
                () -> notifications.showAskTracking(),
                R.string.problem_tracking_off_notif_title,
                R.string.dialog_tracking_start_label_start_later);
    }

    @RequiresApi(25)  // for unknown reason UiAutomator never finds text "THANKS" in GoogleGpsDialog on SDK 23,24
    @Test
    public void showAskGps() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        // CASE: only GPS is off
        realToggleGps(false);

        uiShowWaitClick_Notification(
                () -> notifications.showAskGps(),
                R.string.problem_gps_off_notif_title,
                getGoogleGpsCancelText());


        // CASE: GPS and tracking are
        appStateSpy.makeProblem(TRACKING_OFF);
        assertTrue(appStateSpy.hasProblem(TRACKING_OFF));

        uiShowWaitClick_Notification(
                () -> notifications.showAskGps(),
                R.string.problem_gps_off_notif_title,
                getGoogleGpsCancelText());
    }


//    @RequiresApi(25)  // for unknown reason UiAutomator never finds text "THANKS" in GoogleGpsDialog on SDK 23,24
//    @Test
//    public void showAskSwitchToGps() {
//        // UiAutomator never finds GoogleGpsDialog on SDK < 25
//        if (skipOnSdkVersionsUpTo(24)) return;
//
//        realToggleGps(false);
//
//        uiShowWaitClick_Notification(
//                () -> notifications.showAskSwitchToGps(),
//                R.string.problem_switch_to_gps_notif_title,
//                getGoogleGpsCancelText());
//    }

    @RequiresApi(25)  // for unknown reason UiAutomator never finds text "THANKS" in GoogleGpsDialog on SDK 23,24
    @Test
    public void showTapMultipleNotifications() {

        // UiAutomator never finds GoogleGpsDialog on SDK < 25
        if (skipOnSdkVersionsUpTo(24)) return;

        mainLoopSpy.doNothingExceptInTasks(MAINLOOP_REMINDERS);
        appStateSpy.makeProblem(TRACKING_OFF);

        notifications.showAskTracking();
        notifications.showNewOrder();
        notifications.showNewMessage();
        notifications.showAskReminders();
        notifications.showAskGps();

        uiCheckTapNotifAndDialog(ORDER_NEW.notifTitle, stringRes(R.string.activity_orders_all_title), false);

        realToggleGps(false);
        uiCheckTapNotifAndDialog(GPS_OFF.notifTitle, getGoogleGpsCancelText(), true);
        uiWaitClickButtonCancel();

        realToggleGps(true);
//        appStateSpy.makeProblem(TRACKING_OFF);
        uiCheckTapNotifAndDialog(TRACKING_OFF.notifTitle, stringRes(R.string.dialog_button_cancel), true);

        uiCheckTapNotifAndDialog(R.string.notif_reminders_title, stringRes(R.string.dialog_button_cancel), true);

        uiCheckTapNotifAndDialog(MESSAGE_NEW.notifTxt, stringRes(R.string.activity_messages_title), false);
    }

}