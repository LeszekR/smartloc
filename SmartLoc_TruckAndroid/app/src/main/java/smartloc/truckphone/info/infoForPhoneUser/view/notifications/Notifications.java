package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.notification.StatusBarNotification;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import smartloc.truckphone.R;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.Main;

import static android.content.Context.NOTIFICATION_SERVICE;
import static androidx.core.content.ContextCompat.getSystemService;

@Singleton
public class Notifications {

    private final Main main;

    public static final String CHANNEL_ID_REQUIREMENTS = "smartloc.requirements";
    public static final String CHANNEL_ID_TRACKING = "smartloc.tracking";
    public static final String CHANNEL_ID_MSG = "smartloc.message";
    public static final String CHANNEL_ID_ORDER = "smartloc.order";

    // TODO 1 implement fix-problem and receive-msg-order actions for the notifications
    //  https://developer.android.com/training/notify-user/navigation
    //  https://developer.android.com/reference/android/app/PendingIntent

    // TODO 2 implement time-sensitive new-msg and new-order notifications
    //  https://developer.android.com/training/notify-user/time-sensitive

    // TODO 3
    //  https://material.io/design/platform-guidance/android-notifications.html#settings
    //  - use sound for new message and new order notifications
    //  - use predefined categories

    // TODO 3 - from ver 7 group message notifications and order notifications
    //  https://developer.android.com/training/notify-user/group

    // TODO 3 - from ver 5 use heads-up notifications for new msg, new order
    //  https://developer.android.com/guide/topics/ui/notifiers/notifications


    public Notifications(@NonNull Main main) {
        this.main = main;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            createChannels();
    }

    private void showNotification(@NotNull String channelId,
                                  int priority,
                                  int notifId,
                                  @Nullable Integer titleId,
                                  @Nullable Integer textId,
                                  int... specialFlags) {

        // this is redundand, docs:
        // "If a notification with the same id has already been posted by your application and has
        // not yet been canceled, it will be replaced by the updated information."
        // https://developer.android.com/reference/android/app/NotificationManager#notify(int,%20android.app.Notification)
//        if (isShowing(notifId))
//            return;

        final String title = titleId == null ? null : main.getString(titleId);
        final String text =  textId == null ? null : main.getString(textId);

        PendingIntent resultPendingIntent = PendingIntent.getActivity(
                main,
                0,
                new Intent(main, main.getClass()),
                PendingIntent.FLAG_UPDATE_CURRENT);

        Notification notification = new NotificationCompat.Builder(main, channelId)
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(resultPendingIntent)
                .setPriority(priority)
                .setAutoCancel(false)
                .build();

        notification.flags |= Notification.FLAG_NO_CLEAR /*| Notification.FLAG_ONGOING_EVENT*/;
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
                NotificationManager.IMPORTANCE_HIGH);

        createNotificationChannel(
                CHANNEL_ID_ORDER,
                R.string.channel_name_order,
                R.string.channel_description_order,
                NotificationManager.IMPORTANCE_HIGH);

        createNotificationChannel(
                CHANNEL_ID_TRACKING,
                R.string.channel_name_tracking,
                R.string.channel_description_tracking,
                NotificationManager.IMPORTANCE_DEFAULT);
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private void createNotificationChannel(@NotNull final String channelId,
                                           final int channelNameId,
                                           final int channelDescriptionId,
                                           final int channelImportance) {

        // source: https://developer.android.com/training/notify-user/build-notification#java
        // Create the NotificationChannel, but only on API 26+ because the NotificationChannel class
        // is new and not in the support library
        NotificationChannel channel = new NotificationChannel(
                channelId,
                main.getString(channelNameId),
                channelImportance);

        channel.setDescription(main.getString(channelDescriptionId));

        // Register the channel with the system; you can't change the importance or other
        // notification behaviors after this
        Objects.requireNonNull(getSystemService(main, NotificationManager.class))
                .createNotificationChannel(channel);
    }


    public void showAskTracking() {
        showNotification(
                CHANNEL_ID_TRACKING,
                NotificationCompat.PRIORITY_HIGH,
                R.id.notif_ask_tracking,
                R.string.app_name,
                EProblem.TRACKING_OFF.notifTxt,
                Notification.FLAG_ONGOING_EVENT);
    }

    public void cancelAskTracking() {
        cancelNotification(R.id.notif_ask_tracking);
    }


//    private void addNotification(int messageId, int notifId) {
//        if (isShowing(notifId))
//            return;
//
//        PendingIntent resultPendingIntent = PendingIntent.getActivity(
//                main,
//                0,
//                new Intent(main, main.getClass()),
//                PendingIntent.FLAG_UPDATE_CURRENT);
//
//        Notification notification = new NotificationCompat.Builder(main, CHANNEL_ID)
//                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
//                .setContentTitle(main.getString(messageId))
//                .setContentIntent(resultPendingIntent)
//                .build();
//
//        notification.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;
//
//        ((NotificationManager) main.getSystemService(NOTIFICATION_SERVICE)).notify(R.id.notif_tracking_on, notification);
//    }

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


    // this is redundand, docs:
    // "If a notification with the same id has already been posted by your application and has
    // not yet been canceled, it will be replaced by the updated information."
    // https://developer.android.com/reference/android/app/NotificationManager#notify(int,%20android.app.Notification)
    // TODO INFO: solve isShowing for lower build versions
    @RequiresApi(api = Build.VERSION_CODES.M)
    public boolean isShowing(Integer notifId) {
        assert notifId != null;
//        NotificationManagerCompat notificationManager = (NotificationManagerCompat) getSystemService(main, NotificationManagerCompat.class);
        NotificationManager notificationManager = (NotificationManager) getSystemService(main, NotificationManager.class);
        StatusBarNotification[] notifications = notificationManager.getActiveNotifications();
        for (StatusBarNotification notification : notifications)
            if (notification.getId() == notifId)
                return true;
        return false;
    }

}
