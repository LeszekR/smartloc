package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import org.jetbrains.annotations.NotNull;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import androidx.test.uiautomator.By;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.R;
import smartloc.truckphone.testInstrImplementations.TestBaseUiAuto;

import static org.junit.Assert.assertTrue;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.MESSAGE_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.ORDER_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.truckphone.utils.InstrTestUtils.waitTime;

public class NotificationsTest extends TestBaseUiAuto {

    private Notifications notifications;

    @Before
    public void setUp() {
        super.setUp();
        notifications = appGraph.notifications();
        cancelAllNotifications();
    }

    @After
    public void tearDown() throws Exception {
        cancelAllNotifications();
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
    public void showAskRequirements() {
        checkTapNotification(
                () -> notifications.showAskReminders(),
                R.string.notif_reminders_title,
                R.string.notif_reminders_text);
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
        checkTapNotification(
                () -> notifications.showAskGps(),
                R.string.problem_gps_off_notif_title,
                "location service");
    }

    @Test
    public void showAskSwitchToGps() {
        checkTapNotification(
                () -> notifications.showAskSwitchToGps(),
                R.string.problem_switch_to_gps_notif_title,
                "location");
    }

    @Test
    public void showTapMultipleNotifications() {
        notifications.showAskTracking();
        notifications.showNewOrder();
        notifications.showAskSwitchToGps();
        notifications.showNewMessage();
        notifications.showAskReminders();
        notifications.showAskGps();

        checkTapNotifAndDialog(ORDER_NEW.notifTitle, R.string.activity_orders_all_title, false);
        checkTapNotifAndDialog(TRACKING_OFF.notifTitle, R.string.dialog_button_cancel, true);
        checkTapNotifAndDialog(GPS_OFF.notifTitle, "thanks", true);
        checkTapNotifAndDialog(R.string.notif_reminders_title, R.string.dialog_button_cancel, true);
        checkTapNotifAndDialog(MESSAGE_NEW.notifTxt, R.string.activity_messages_title, false);
        checkTapNotifAndDialog(SWITCH_TO_GPS.notifTitle, "thanks", true);
    }

    // ============================================================================================
    private void checkTapNotifAndDialog(int notifTextId, int buttonTextId, boolean closeDialog) {
        checkTapNotifAndDialog(notifTextId, context.getString(buttonTextId), closeDialog);
    }

    private void checkTapNotifAndDialog(int notifTextId, @NotNull String buttonText, boolean closeDialog) {
        device.openNotification();

        assertTrue(device.wait(untilHasByTextContainsId(notifTextId), waitTime()));
        device.findObject(getByTextIdContains(notifTextId)).click();

        assertTrue(device.wait(untilHasByTextContains(buttonText), waitTime()));

        if (closeDialog) {
            device.findObject(getByTextContains(buttonText)).click();
            assertTrue(device.wait(untilGoneByTextContains(buttonText), waitTime()));
        }
    }

    private void checkShowCancelNotification(int textId,
                                             @NotNull Runnable showNotif,
                                             @NotNull Runnable cancelNotif) {
        device.openNotification();

        showNotif.run();
        assertTrue(device.wait(untilHasByTextContainsId(textId), waitTime()));

        cancelNotif.run();
        assertTrue(device.wait(untilGoneByTextContainsId(textId), waitTime()));
    }

    private void checkTapNotification(@NotNull Runnable showNotif,
                                      int notifTextId,
                                      int resultTextId) {
        checkTapNotification(showNotif, notifTextId, stringRes(resultTextId));
    }

    private void checkTapNotification(@NotNull Runnable showNotif,
                                      int notifTextId,
                                      @NotNull String resultText) {
        showNotif.run();

        device.openNotification();

        assertTrue(device.wait(untilHasByTextContainsId(notifTextId), waitTime()));
        device.findObject(getByTextIdContains(notifTextId)).click();

        assertTrue(device.wait(Until.hasObject(By.textContains(resultText)), waitTime()));
    }

    private void cancelAllNotifications() {
        notifications.cancelAskReminders();
        notifications.cancelAskGps();
        notifications.cancelAskSwitchToGps();
        notifications.cancelAskTracking();
        notifications.cancelNewMessage();
        notifications.cancelNewOrder();
    }
}