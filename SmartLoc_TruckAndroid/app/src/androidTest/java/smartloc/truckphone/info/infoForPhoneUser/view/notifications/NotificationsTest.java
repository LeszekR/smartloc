package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import android.os.Build;

import org.junit.Before;
import org.junit.Test;

import androidx.annotation.RequiresApi;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.ORDER_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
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

        uiCheckShowCancelNotification(
                R.string.problem_switch_to_gps_notif_title,
                () -> notifications.showAskSwitchToGps(),
                () -> notifications.cancelAskSwitchToGps());
    }

    @Test  // FIXED: 22-03-31
    public void showAskReminders() {
        // CASE 1: no problems
        uiShowWaitClick_Notification(
                () -> notifications.showAskReminders(),
                R.string.notif_reminders_title,
                R.string.dialog_reminders_ok);
        espressoWaitClick_TextId(R.string.dialog_button_ok);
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

    @Test  // FIXED: 22-03-29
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

    @Test
    @RequiresApi(24)  // for unknown reason UiAutomator never finds text "THANKS" in GoogleGpsDialog on SDK 23
    public void showAskGps() {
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


    @Test
    public void showAskSwitchToGps() {
        realToggleGps(false);

        uiShowWaitClick_Notification(
                () -> notifications.showAskSwitchToGps(),
                R.string.problem_switch_to_gps_notif_title,
                getGoogleGpsCancelText());
    }

    @Test  // FIXME 0: fix test on ver 23
    public void showTapMultipleNotifications() {

        notifications.showAskTracking();
        notifications.showNewOrder();
        notifications.showAskSwitchToGps();
//        notifications.showNewMessage();
        notifications.showAskReminders();
        notifications.showAskGps();

        // TU PRZERWAEM - NotificationsTest multiple tests fail in SDK 23 - problems with
        // notification drawer and finding notifications by UiAutomator

        // make sure OS created all notifications
//        WaitingUtils.justBlockAndWait(waitTimeMs() / 5, 100);
//        openNotificationDrawer();
//        assertNotificationShows(TRACKING_OFF.notifTitle);
//        assertNotificationShows(ORDER_NEW.notifTitle);
//        assertNotificationShows(MESSAGE_NEW.notifTitle);
//        assertNotificationShows(R.string.notif_reminders_title);
//        assertNotificationShows(GPS_OFF.notifTitle);
//        assertNotificationShows(SWITCH_TO_GPS.notifTitle);
//        device.pressHome();

        uiCheckTapNotifAndDialog(ORDER_NEW.notifTitle, stringRes(R.string.activity_orders_all_title), false);

        realToggleGps(false);
        // FIXME 0: GPS_OFF notification stays in notifications tray after successful click!
        uiCheckTapNotifAndDialog(GPS_OFF.notifTitle, getGoogleGpsCancelText(), true);
        uiCheckTapNotifAndDialog(SWITCH_TO_GPS.notifTitle, getGoogleGpsCancelText(), true);

        realToggleGps(true);
        appStateSpy.makeProblem(TRACKING_OFF);
        uiCheckTapNotifAndDialog(TRACKING_OFF.notifTitle, stringRes(R.string.dialog_button_cancel), true);

        uiCheckTapNotifAndDialog(R.string.notif_reminders_title, stringRes(R.string.dialog_button_cancel), true);
//        uiCheckTapNotifAndDialog(MESSAGE_NEW.notifTxt, stringRes(R.string.activity_messages_title), false);
    }

    private void assertNotificationShows(int notifId) {
        if (checkNotificationExists(notifId))
            return;

        ungroupNotifications();
        if (checkNotificationExists(notifId))
            return;

        fail();

//        // first check without grouping / ungrouping
//        if (deviceWaitForVisible(uiByTextId(notifId)))
//            return;
//
//        // TU PRZERWAŁEM - refactor so notification can be found on SDK 24 with swiping the screen
//        // - now TRACKING_OFF is below screen edge and hidden in notifications group
//        // (represented by "+1")
//        Point point = device.getDisplaySizeDp();
//        Runnable swipeUp = () -> device.swipe((int) (point.x * 0.2), point.y, (int) (point.x * 0.1), point.y, 1);

//        swipeUp.run();
//        swipeUp.run();
//        swipeUp.run();
//        swipeUp.run();
//        if (deviceWaitForVisible(uiByTextId(notifId)))
//            return;
//
//        // didn't find it - now try to group notifications, maybe it was off the screen (too many
//        // notifications, this one was below notification drawer border)
//        ungroupNotifications();
//        if (deviceWaitForVisible(uiByTextId(notifId)))
//            return;
//
//        swipeUp.run();
//        if (deviceWaitForVisible(uiByTextId(notifId)))
//            return;
//
//        fail();
    }

    private boolean checkNotificationExists(int notifId) {
        if (Build.VERSION.SDK_INT <= 23)
            return null != uiFindNotification_SDK_18_23(notifId);
        else
            return null != uiFindNotification_SDK_24_up(notifId);
    }
}