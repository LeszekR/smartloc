package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import org.jetbrains.annotations.NotNull;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import smartloc.truckphone.R;
import smartloc.truckphone.testInstrImplementations.TestBaseUiAuto;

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
                R.string.notif_requirements_title,
                () -> notifications.showAskRequirements(),
                () -> notifications.cancelAskRequirements());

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
                () -> notifications.showAskRequirements(),
                R.string.notif_requirements_title,
                R.string.button_main_exit);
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
                R.string.button_main_exit);
    }

    @Test
    public void showAskGps() {
        checkTapNotification(
                () -> notifications.showAskGps(),
                R.string.problem_gps_off_notif_title,
                "Settings");
    }

    @Test
    public void showAskSwitchToGps() {
        checkTapNotification(
                () -> notifications.showAskSwitchToGps(),
                R.string.problem_switch_to_gps_notif_title,
                "Settings");
    }

    // ============================================================================================
    private void checkShowCancelNotification(int textId,
                                             @NotNull Runnable showNotif,
                                             @NotNull Runnable cancelNotif) {
        device.openNotification();

        showNotif.run();
        device.wait(untilHasByTextContainsId(textId), waitTime());

        cancelNotif.run();
        device.wait(untilGoneByTextContainsId(textId), waitTime());
    }

    private void checkTapNotification(@NotNull Runnable showNotif,
                                      int notifTextId,
                                      @NotNull String resultText) {
        showNotif.run();

        device.openNotification();
        device.wait(untilHasByTextContainsId(notifTextId), waitTime());

        device.findObject(getByTextIdContains(notifTextId)).click();
        device.wait(untilHasByTextContains(resultText), waitTime());
    }

    private void checkTapNotification(@NotNull Runnable showNotif,
                                      int notifTextId,
                                      int resultTextId) {
        checkTapNotification(showNotif, notifTextId, stringRes(resultTextId));
    }

    private void cancelAllNotifications() {
        notifications.cancelAskRequirements();
        notifications.cancelAskGps();
        notifications.cancelAskSwitchToGps();
        notifications.cancelAskTracking();
        notifications.cancelNewMessage();
        notifications.cancelNewOrder();
    }

}