package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import smartloc.truckphone.R;
import smartloc.truckphone.features.messages.view.ActvMessages;
import smartloc.truckphone.features.orders.view.ActvOrdersAll;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.view.ActvMain;

import static android.content.Context.NOTIFICATION_SERVICE;
import static androidx.core.content.ContextCompat.getSystemService;

@Singleton
public class Notifications {

    private final Main main;

    public static final String CHANNEL_ID_REQUIREMENTS = "smartloc.requirements";
    public static final String CHANNEL_ID_MSG = "smartloc.message";
    public static final String CHANNEL_ID_ORDER = "smartloc.order";
    public static final String CHANNEL_ID_TRACKING = "smartloc.tracking";

//    public static final String EXTRA_SHOW_REMINDERS = "show_reminders";
//    public static final String EXTRA_TURN_ON_GPS = "turn_on_gps";
//    public static final String EXTRA_TURN_ON_TRACKING = "turn_on_tracking";

    // TU PRZERWAŁEM: https://developer.android.com/guide/components/activities/tasks-and-back-stack.html

    // TODO 1: implement fix-problem and receive-msg-order actions for the notifications
    //  https://developer.android.com/training/notify-user/navigation
    //  https://developer.android.com/reference/android/app/PendingIntent

    // TODO 1:
    //  - open Reminders dialog immediately from notification "requirements"
    //      https://stackoverflow.com/questions/21653648/passing-variable-through-notification-to-activity
    //      https://www.tutorialspoint.com/how-to-send-parameters-from-a-notification-click-to-an-android-activity
    //  - turn GPS on directly from notification
    //        JobService?
    //        start activity with intent-extras to ask gps?
    //  - turn GPS on directly from ProblemFixer (not via Settings) on fix-click in ask-gps-dialog
    //  - open "start tracking" dialog immediately from notification "tracking"
    //        (look above - run sth on activity start called from notification)
    //  - CONSIDER:
    //        - separate notifications for single-fix problems (as in Dialogs) - ?
    //        - cancel such notification and replace with reminders-notivication when others join and reminders should be called - ?
    //  - learn how to open Settings of the app (not general settings)
    //  - properly close app and remove it from recents on SmartLoc exit dialog

    // TODO 2: set proper SmartLoc notification icon

    // TODO 2: implement time-sensitive new-msg and new-order notifications
    //  https://developer.android.com/training/notify-user/time-sensitive

    // TODO 3:
    //  https://material.io/design/platform-guidance/android-notifications.html#settings
    //  - use sound for new message and new order notifications
    //  - use predefined categories

    // TODO 3: - from ver 7 group message notifications and order notifications
    //  https://developer.android.com/training/notify-user/group


    public Notifications(@NonNull Main main) {
        this.main = main;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            createChannels();
    }

    private void showNotification(@NotNull String channelId,
                                  int priority,
                                  int notifId,
                                  @NotNull EProblem problem,
                                  @Nullable PendingIntent pendingIntent,
                                  int... specialFlags) {
        showNotification(channelId,
                priority, notifId, problem.notifTitle, problem.notifTxt, pendingIntent, specialFlags);
    }

    private void showNotification(@NotNull String channelId,
                                  int priority,
                                  int notifId,
                                  @Nullable Integer titleId,
                                  @Nullable Integer textId,
                                  @Nullable PendingIntent pendingIntent,
                                  int... specialFlags) {

        NotificationCompat.Builder notifBuilder = new NotificationCompat.Builder(main, channelId)
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setPriority(priority)
                .setAutoCancel(true);

        if (titleId != null)
            notifBuilder.setContentTitle(main.getString(titleId));

        if (textId != null) {
            final String text = main.getString(textId);
            notifBuilder.setContentText(text);
            notifBuilder.setStyle(new NotificationCompat.BigTextStyle().bigText(text));
        }

        if (pendingIntent != null)
            notifBuilder.setContentIntent(pendingIntent);

        Notification notification = notifBuilder.build();

        notification.flags |= Notification.FLAG_NO_CLEAR;
        for (int flag : specialFlags)
            notification.flags |= flag;

        ((NotificationManager) main.getSystemService(NOTIFICATION_SERVICE))
                .notify(notifId, notification);
    }

    private void cancelNotification(int notifId) {
        ((NotificationManager) main.getSystemService(NOTIFICATION_SERVICE))
                .cancel(notifId);
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private void createChannels() {
        createNotificationChannel(
                CHANNEL_ID_REQUIREMENTS,
                R.string.channel_name_requirements,
                R.string.channel_description_requirements,
                NotificationManager.IMPORTANCE_DEFAULT);

        createNotificationChannel(
                CHANNEL_ID_MSG,
                R.string.channel_name_message,
                R.string.channel_description_message,
                NotificationManager.IMPORTANCE_HIGH);        // should show heads-up

        createNotificationChannel(
                CHANNEL_ID_ORDER,
                R.string.channel_name_order,
                R.string.channel_description_order,
                NotificationManager.IMPORTANCE_HIGH);       // should show heads-up

        createNotificationChannel(
                CHANNEL_ID_TRACKING,
                R.string.channel_name_tracking,
                R.string.channel_description_tracking,
                NotificationManager.IMPORTANCE_DEFAULT);
    }

    // Create the NotificationChannel only on API 26+ because the NotificationChannel class
    // is new and not in the support library
    // source: https://developer.android.com/training/notify-user/build-notification#java
    @RequiresApi(Build.VERSION_CODES.O)
    private void createNotificationChannel(@NotNull final String channelId,
                                           final int channelNameId,
                                           final int channelDescriptionId,
                                           final int channelImportance) {

        NotificationChannel channel = new NotificationChannel(
                channelId,
                main.getString(channelNameId),
                channelImportance);

        channel.setDescription(main.getString(channelDescriptionId));

        // Register the channel with the system;
        // You can't change the importance or other notification behaviors after this (the user can)
        Objects.requireNonNull(getSystemService(main, NotificationManager.class))
                .createNotificationChannel(channel);
    }


    /**
     * SPECIFIC NOTIFICATION SHOW / CANCEL CALLS
     */
    // =============================================================================================
    // TODO create notification for foreground service SmartLoc use FLAG_FOREGROUND_SERVICE

    /**
     * REQUIREMENTS (REMINDERS)
     */
    public void showAskReminders() {
        final Intent intent = makeIntentStartActivity(
                ActvMain.class,
                 R.id.action_show_reminders);
//        final Intent intent = makeIntentStartActivity(
//                ActvMain.class,
//                EXTRA_SHOW_REMINDERS, R.id.action_show_reminders);

        showNotification(
                CHANNEL_ID_REQUIREMENTS,
                NotificationCompat.PRIORITY_DEFAULT,
                R.id.notif_ask_requirements,
                R.string.notif_requirements_title,
                R.string.notif_requirements_text,
                makePendingIntent(intent));
    }

    public void cancelAskReminders() {
        cancelNotification(R.id.notif_ask_requirements);
    }

    /**
     * NEW MESSAGE, NEW ORDER
     */
    // ...........................................................
    // From ver 5 heads-up notifications interrupt UI if priority HIGH or higher
    // https://developer.android.com/guide/topics/ui/notifiers/notifications
    public void showNewMessage() {
        final Intent intent = makeIntentStartActivity(ActvMessages.class, null);
//        final Intent intent = makeIntentStartActivity(ActvMain.class, null, null);
        final PendingIntent pendingIntent = makePendingIntent(intent);

        showNotification(
                CHANNEL_ID_MSG,
                NotificationCompat.PRIORITY_MAX,        // should show heads-up
                R.id.notif_new_msg,
                EProblem.MSG_NEW,
                pendingIntent);
    }

    public void cancelNewMessage() {
        cancelNotification(R.id.notif_new_msg);
    }

    // ...........................................................
    // From ver 5 heads-up notifications interrupt UI if priority HIGH or higher
    // https://developer.android.com/guide/topics/ui/notifiers/notifications
    public void showNewOrder() {
        final Intent intent = makeIntentStartActivity(ActvOrdersAll.class, null);
//        final Intent intent = makeIntentStartActivity(ActvOrdersAll.class, null, null);
        final PendingIntent pendingIntent = makePendingIntent(intent);

        showNotification(
                CHANNEL_ID_ORDER,
                NotificationCompat.PRIORITY_MAX,        // should show heads-up
                R.id.notif_new_order,
                EProblem.ORDER_NEW,
                pendingIntent);
    }

    public void cancelNewOrder() {
        cancelNotification(R.id.notif_new_order);
    }


    /**
     * TRACKING
     */
    // ...........................................................
    public void showAskTracking() {
        final Intent intent = makeIntentStartActivity(
                ActvMain.class,
                R.id.action_turn_on_tracking);
//        final Intent intent = makeIntentStartActivity(
//                ActvMain.class,
//                EXTRA_TURN_ON_TRACKING, R.id.action_turn_on_tracking);

        final PendingIntent pendingIntent = makePendingIntent(intent);

        showNotification(
                CHANNEL_ID_TRACKING,
                NotificationCompat.PRIORITY_DEFAULT,
                R.id.notif_ask_tracking,
                EProblem.TRACKING_OFF,
                pendingIntent);
    }

    public void cancelAskTracking() {
        cancelNotification(R.id.notif_ask_tracking);
    }

    /**
     * GPS
     */
    // ...........................................................
    public void showAskGps() {
        final Intent intent = makeIntentStartActivity(
                ActvMain.class,
                R.id.action_turn_on_gps);
//        final Intent intent = makeIntentStartActivity(
//                ActvMain.class,
//                EXTRA_TURN_ON_GPS, R.id.action_turn_on_gps);

        final PendingIntent pendingIntent = makePendingIntent(intent);

        showNotification(
                CHANNEL_ID_TRACKING,
                NotificationCompat.PRIORITY_DEFAULT,
                R.id.notif_ask_gps,
                EProblem.GPS_OFF,
                pendingIntent);
    }

    public void cancelAskGps() {
        cancelNotification(R.id.notif_ask_gps);
    }

    // ...........................................................
    public void showAskSwitchToGps() {
//        new Intent(android.provider.Settings.ACTION_SETTINGS)
        final Intent intent = makeIntentStartActivity(
                ActvMain.class,
                R.id.action_turn_on_gps);
//        final Intent intent = makeIntentStartActivity(
//                ActvMain.class,
//                EXTRA_TURN_ON_GPS, R.id.action_turn_on_gps);

        final PendingIntent pendingIntent = makePendingIntent(intent);

        showNotification(
                CHANNEL_ID_TRACKING,
                NotificationCompat.PRIORITY_DEFAULT,
                R.id.notif_ask_switch_to_gps,
                EProblem.SWITCH_TO_GPS,
                pendingIntent);
    }

    public void cancelAskSwitchToGps() {
        cancelNotification(R.id.notif_ask_switch_to_gps);
    }

    // =============================================================================================

    @NotNull
    private Intent makeIntentStartActivity(@NotNull Class<? extends BaseActivity> activityClass,
                                           @Nullable Integer extraValue) {
//    private Intent makeIntentStartActivity(@NotNull Class<? extends BaseActivity> activityClass,
//                                           @Nullable String extraId,
//                                           @Nullable Integer extraValue) {
//
//        assert (extraId == null) == (extraValue == null);

        final Intent intent = new Intent(main, activityClass);

        if (extraValue != null)
            intent.putExtra(String.valueOf(extraValue), extraValue);
//        if (extraId != null)
//            intent.putExtra(extraId, extraValue);

        // https://stackoverflow.com/questions/11551195/intent-from-notification-does-not-have-extras
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK
                | Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return intent;
    }

    private PendingIntent makePendingIntent(@NotNull Intent intent) {
        // https://stackoverflow.com/questions/11551195/intent-from-notification-does-not-have-extras
        return PendingIntent.getActivity(
                main, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT);
    }

    // TAP_click () {
    //     THIS.runProblemFix (problem);
    // }

    // SWIPE_swipe_out () {
    //     THIS.clearNotification (…type);
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // showNotification (Enum.PROBLEMS problem) {
    //     if not THIS.hasNotification (type)
    //         … register that such notification is showing now ?or Android provides tools to check it?;
    //     … set text: problem.notifTxt;
    //     … set tap action: problem.Fix;
    //     … show the notification;
    //     … showStatusIcon (NOTIFIC_ALERT);
    //     SOUND.playSound;
    // }

    // runProblemFix (problem) {
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_MSG_NEW;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_ORDER_NEW;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_PERMISSIONS_OFF;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_PERMIS_CAMERA_OFF;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_PERMIS_FILES_OFF;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_DATA_WIPED;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_RODO_MISSING;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_PHONE_MISSING;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_PASSWORD_MISSING;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_FIREBASE_MISSING;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_SERVER_OUT;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_SERVER_SMS_ONLY;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_SIGNAL_LOST;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_CONN_TIMEOUT;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_SERV_NOT_FOUND;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_SERV_INTERNAL_ERR;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_PHONE_UNKNOWN;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_ACTIV_WINDOW_EXPIRED;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_PASSWORD_REJECT;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_TRACKING_OFF;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_GPS_OFF;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_SWITCH_TO_GPS;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_NETWORK_OFF;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_GOOGLE_MISSING;
    //     … run problem.Fix_ …;
    //         Enum.PROBLEMS.Fix_GOOGLE_OFF;
    // }

    // clearNotification (type) {
    //     if THIS.hasNotification (type)
    //         … register that such notification is NOT showing now ?or Android provides tools to check it?;
    //     ... dismiss the notification;
    //     if … no notification is showing …
    //         … clearStatusIcon (NOTIFIC_ALERT);
    // }
}
