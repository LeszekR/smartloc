package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import org.junit.Before;
import org.junit.Test;

import androidx.test.uiautomator.Until;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.MESSAGE_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.ORDER_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTime;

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

        uiCheckShowCancelNotification(
                R.string.problem_switch_to_gps_notif_title,
                () -> notifications.showAskSwitchToGps(),
                () -> notifications.cancelAskSwitchToGps());
    }

    @Test  // FIXED: 22-03-31
    public void showAskReminders() {
        // CASE 1: no problems
        uiCheckTapNotification(
                () -> notifications.showAskReminders(),
                R.string.notif_reminders_title,
                R.string.dialog_reminders_ok);
        espressoClick_TextId(R.string.dialog_button_ok);
        device.wait(uiSearchUntilGoneByTextContainsId(R.string.dialog_reminders_ok), waitTime());


        // CASE 2: has some problems
        appStateSpy.prepProblems(makeProblemArr(
                EProblem.RODO_DENIED, EProblem.GOOGLE_MISSING
        ));
        uiCheckTapNotification(
                () -> notifications.showAskReminders(),
                R.string.notif_reminders_title,
                R.string.dialog_reminders_with_problems);
    }

    @Test  // FIXME 0: fix test on Android version 24
    public void showNewMessage() {
        uiCheckTapNotification(
                () -> notifications.showNewMessage(),
                R.string.problem_msg_new_notif_title,
                R.string.activity_messages_title);
    }

    @Test  // FIXME 0: fix test on Android version 24
    public void showNewOrder() {
        uiCheckTapNotification(
                () -> notifications.showNewOrder(),
                R.string.problem_order_new_notif_title,
                R.string.activity_orders_all_title);
    }

    @Test  // FIXED: 22-03-29
    public void showAskTracking() {
        // prevent showing GoogleGpsDialog
        assertTrue(appStateSpy.isGpsOn());

        // mock turn off tracking
        appStateSpy.makeProblem(TRACKING_OFF);
        assertTrue(appStateSpy.hasProblem(TRACKING_OFF));

        uiCheckTapNotification(
                () -> notifications.showAskTracking(),
                R.string.problem_tracking_off_notif_title,
                R.string.dialog_tracking_start_label_start_later);
    }

    @Test  // FIXME 0: fix test on Android version 24
    public void showAskGps() {
        // CASE: only GPS is off
        appStateSpy.makeProblem(GPS_OFF);
        assertFalse(appStateSpy.isGpsOn());

        uiCheckTapNotification(
                () -> notifications.showAskGps(),
                R.string.problem_gps_off_notif_title,
                getGoogleGpsCancelText());


        // CASE: GPS and tracking are
        appStateSpy.makeProblem(TRACKING_OFF);
        assertTrue(appStateSpy.hasProblem(TRACKING_OFF));

        uiCheckTapNotification(
                () -> notifications.showAskGps(),
                R.string.problem_gps_off_notif_title,
                getGoogleGpsCancelText());
    }


    @Test  // FIXME 0: fix test on Android version 24
    public void showAskSwitchToGps() {
        realToggleGps(false);

        uiCheckTapNotification(
                () -> notifications.showAskSwitchToGps(),
                R.string.problem_switch_to_gps_notif_title,
                getGoogleGpsCancelText());
    }

    @Test  // FIXME 0: fix test on Android version 24, 28
    public void showTapMultipleNotifications() {

        notifications.showAskTracking();
        notifications.showNewOrder();
        notifications.showAskSwitchToGps();
        notifications.showNewMessage();
        notifications.showAskReminders();
        notifications.showAskGps();

        // make sure OS created all notifications
        WaitingUtils.justBlockAndWait(waitTime() / 5, 100);

        uiCheckTapNotifAndDialog(ORDER_NEW.notifTitle, stringRes(R.string.activity_orders_all_title), false);

        realToggleGps(false);
        uiCheckTapNotifAndDialog(GPS_OFF.notifTitle, getGoogleGpsCancelText(), true);
        uiCheckTapNotifAndDialog(SWITCH_TO_GPS.notifTitle, getGoogleGpsCancelText(), true);

        realToggleGps(true);
        appStateSpy.makeProblem(TRACKING_OFF);
        uiCheckTapNotifAndDialog(TRACKING_OFF.notifTitle, stringRes(R.string.dialog_button_cancel), true);

        uiCheckTapNotifAndDialog(R.string.notif_reminders_title, stringRes(R.string.dialog_button_cancel), true);
        uiCheckTapNotifAndDialog(MESSAGE_NEW.notifTxt, stringRes(R.string.activity_messages_title), false);
    }

    private boolean assertAllNotificationsAreShowing(int... notifIds) {
        device.openNotification();

        // TU PRZERWAŁEM - add WaitingThread waiting until all show
        for (int notifId : notifIds)
            if (!isNotificationShowing(notifId))
                return false;
        return true;
    }

    private boolean isNotificationShowing(int notifId) {
        if (!device.wait(Until.hasObject(uiSelectByTextId(notifId)), waitTime()))
            ungroupNotifications();
        return device.wait(Until.hasObject(uiSelectByTextId(notifId)), waitTime());
    }
}