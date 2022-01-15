package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import org.junit.Before;
import org.junit.Test;

import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.MESSAGE_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.ORDER_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;

public class NotificationsTest extends InstrTestBaseUiAuto {


    @Before
    public void setUp() {
        super.setUp();
        doNothing().when(mainLoopEngineSpy).startLoop(isNull(), anyLong());
        doNothing().when(mainLoopEngineSpy).startLoop(any(ProblemArr.class), anyLong());

        gpsSwitch(SwitchState.OFF);
//        System.out.println("====> TURN PHONE GPS OFF manually - otherwise some tests will fail here.");
    }

    // ============================================================================================
    @Test
    public void showCancelNotificationsAll() {
        checkShowCancelNotification(
                R.string.notif_reminders_title,
                () -> notifications.showAskReminders(),
                () -> notifications.cancelAskReminders());

        checkShowCancelNotification(
                R.string.problem_msg_new_notif_title,
                () -> notifications.showNewMessage(),
                () -> notifications.cancelNewMessage());

        checkShowCancelNotification(
                R.string.problem_order_new_notif_title,
                () -> notifications.showNewOrder(),
                () -> notifications.cancelNewOrder());

        checkShowCancelNotification(
                R.string.problem_tracking_off_notif_title,
                () -> notifications.showAskTracking(),
                () -> notifications.cancelAskTracking());

        checkShowCancelNotification(
                R.string.problem_gps_off_notif_title,
                () -> notifications.showAskGps(),
                () -> notifications.cancelAskGps());

        checkShowCancelNotification(
                R.string.problem_switch_to_gps_notif_title,
                () -> notifications.showAskSwitchToGps(),
                () -> notifications.cancelAskSwitchToGps());
    }

    @Test
    public void showAskReminders() {
        checkTapNotification(
                () -> notifications.showAskReminders(),
                R.string.notif_reminders_title,
                R.string.dialog_reminders_with_problems);
    }

    @Test
    public void showNewMessage() {
        checkTapNotification(
                () -> notifications.showNewMessage(),
                R.string.problem_msg_new_notif_title,
                R.string.activity_messages_title);
    }

    @Test
    public void showNewOrder() {
        checkTapNotification(
                () -> notifications.showNewOrder(),
                R.string.problem_order_new_notif_title,
                R.string.activity_orders_all_title);
    }

    @Test
    public void showAskTracking() {
        checkTapNotification(
                () -> notifications.showAskTracking(),
                R.string.problem_tracking_off_notif_title,
                R.string.dialog_tracking_start_label_start_later);
    }

    @Test
    public void showAskGps() {
        // IMPORTANT: the test will fail if emulator GPS is ON - turn it OFF first
        checkTapNotification(
                () -> notifications.showAskGps(),
                R.string.problem_gps_off_notif_title,
                "thanks");
    }

    @Test
    public void showAskSwitchToGps() {
        // IMPORTANT: the test will fail if emulator GPS is ON - turn it OFF first
        checkTapNotification(
                () -> notifications.showAskSwitchToGps(),
                R.string.problem_switch_to_gps_notif_title,
                "thanks");
    }

    @Test
    public void showTapMultipleNotifications() {

        // FIXME 1: test fails if run among others, passes when run as single test

        notifications.showAskTracking();
        notifications.showNewOrder();
        notifications.showAskSwitchToGps();
        notifications.showNewMessage();
        notifications.showAskReminders();

        // IMPORTANT: the test will fail if emulator GPS is ON - turn it OFF first
        notifications.showAskGps();


        checkTapNotifAndDialog(ORDER_NEW.notifTitle, R.string.activity_orders_all_title, false);
        checkTapNotifAndDialog(TRACKING_OFF.notifTitle, R.string.dialog_button_cancel, true);
        checkTapNotifAndDialog(GPS_OFF.notifTitle, "thanks", true);
        checkTapNotifAndDialog(R.string.notif_reminders_title, R.string.dialog_button_cancel, true);
        checkTapNotifAndDialog(MESSAGE_NEW.notifTxt, R.string.activity_messages_title, false);
        checkTapNotifAndDialog(SWITCH_TO_GPS.notifTitle, "thanks", true);
    }
}