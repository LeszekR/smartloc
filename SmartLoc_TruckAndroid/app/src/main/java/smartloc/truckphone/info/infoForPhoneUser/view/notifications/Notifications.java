package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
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
import smartloc.truckphone.globals.utils.UtilStatic;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.main.view.ActvMain;
import smartloc.truckphone.testTools.MyLog;

import static android.content.Context.NOTIFICATION_SERVICE;
import static androidx.core.content.ContextCompat.getSystemService;

@Singleton
public class Notifications {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final Context context;

    public static final String CHANNEL_ID_REQUIREMENTS = "smartloc.requirements";
    public static final String CHANNEL_ID_MSG = "smartloc.message";
    public static final String CHANNEL_ID_ORDER = "smartloc.order";
    public static final String CHANNEL_ID_TRACKING = "smartloc.tracking";

    // TODO 2:
    //  - CONSIDER:
    //        - separate notifications for single-fix problems (as in Dialogs) - ?
    //        - cancel such notification and replace with remindersDialog-notivication when others join and remindersDialog should be called - ?
    //  - learn how to open Settings of the app (not general settings)

    // TODO 3: set proper SmartLoc notification icon

    // TODO 3: implement time-sensitive new-msg and new-order notifications
    //  https://developer.android.com/training/notify-user/time-sensitive

    // TODO 4:
    //  https://material.io/design/platform-guidance/android-notifications.html#settings
    //  - use sound for new message and new order notifications
    //  - use predefined categories

    // TODO 4: - from ver 7 group message notifications and order notifications
    //  https://developer.android.com/training/notify-user/group


    public Notifications(@NonNull Context context) {
        this.context = context;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            createChannels();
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
                context.getString(channelNameId),
                channelImportance);

        channel.setDescription(context.getString(channelDescriptionId));

        // Register the channel with the system;
        // You can't change the importance or other notification behaviors after this (the user can)
        Objects.requireNonNull(getSystemService(context, NotificationManager.class))
                .createNotificationChannel(channel);
    }

    private void cancelNotification(int notifId) {
        ((NotificationManager) context.getSystemService(NOTIFICATION_SERVICE))
                .cancel(notifId);
    }

    private void makeAndShowNotification(@NotNull String channelId,
                                         int priority,
                                         int notifId,
                                         @NotNull Class<? extends BaseActivity> activityClass,
                                         @NotNull EProblem problem,
                                         @Nullable Integer actionId) {

        assert problem.notifTitle != null;
        assert problem.notifTxt != null;

        makeAndShowNotification(
                channelId,
                priority,
                notifId,
                activityClass,
                problem.notifTitle,
                problem.notifTxt,
                actionId
        );
    }

    private void makeAndShowNotification(@NotNull String channelId,
                                         int priority,
                                         int notifId,
                                         @NotNull Class<? extends BaseActivity> activityClass,
                                         int titleId,
                                         int textId,
                                         @Nullable Integer actionId) {

        final Intent intent = makeIntentForActivity(
                activityClass,
                actionId);

        // Unique request-code makes OS use separate PendingIntent for each notification. Without
        // it, when multiple notifications are created and the user taps them - only the oldest
        // PendingIntent is reused for each one - resulting in all notifications calling the same
        // action on opening the app, instead of calling various reactions, depending on which
        // notification was tapped.
        // https://github.com/wix/react-native-notifications/issues/66
        //
        // Here we use notifId as our request-code. Notifications of the
        // same sort will have the same request-code, therefore OS notification filters should
        // never add another notification of the same sort but reuse or replace one if one exists
        // already.
        //
//        if (requestCode == null)
//            requestCode  = (int) (System.currentTimeMillis() & 0xfffffff);

        // https://stackoverflow.com/questions/11551195/intent-from-notification-does-not-have-extras
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (UtilStatic.isSdkVersionMin(31))
            flags |= PendingIntent.FLAG_IMMUTABLE;

        PendingIntent pendingIntent = PendingIntent.getActivity(context, notifId, intent, flags);

        showNotification(
                channelId, priority, notifId,
                titleId, textId,
                pendingIntent);
    }

    @NotNull
    protected Intent makeIntentForActivity(@NotNull Class<? extends BaseActivity> activityClass,
                                           @Nullable Integer actionId) {

        final Intent intent = new Intent(context, activityClass);

        if (actionId != null)
            intent.putExtra(String.valueOf(actionId), actionId);

        // https://developer.android.com/guide/components/activities/tasks-and-back-stack
        // https://stackoverflow.com/questions/11551195/intent-from-notification-does-not-have-extras
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK
//                | Intent.FLAG_ACTIVITY_NEW_TASK
//                | Intent.FLAG_ACTIVITY_CLEAR_TOP
//                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        return intent;
    }

    private void showNotification(@NotNull String channelId,
                                  int priority,
                                  int notifId,
                                  @Nullable Integer titleId,
                                  @Nullable Integer textId,
                                  @Nullable PendingIntent pendingIntent,
                                  int... specialFlags) {

        //Define sound URI
        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder notifBuilder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setPriority(priority)
                .setAutoCancel(true)
                .setSound(soundUri);

        if (titleId != null)
            notifBuilder.setContentTitle(context.getString(titleId));

        if (textId != null) {
            final String text = context.getString(textId);
            notifBuilder.setContentText(text);
            notifBuilder.setStyle(new NotificationCompat.BigTextStyle().bigText(text));
        }

        if (pendingIntent != null)
            notifBuilder.setContentIntent(pendingIntent);

        Notification notification = notifBuilder.build();

        notification.flags |= Notification.FLAG_NO_CLEAR;
        for (int flag : specialFlags)
            notification.flags |= flag;

        ((NotificationManager) context.getSystemService(NOTIFICATION_SERVICE))
                .notify(notifId, notification);

    }


    /**
     * SPECIFIC NOTIFICATION SHOW / CANCEL CALLS
     */
    // =============================================================================================
    // TODO 9: create notification for foreground service SmartLoc use FLAG_FOREGROUND_SERVICE

    /**
     * REQUIREMENTS (MAINLOOP_REMINDERS)
     */
    public void showAskReminders() {
        makeAndShowNotification(
                CHANNEL_ID_REQUIREMENTS,
                NotificationCompat.PRIORITY_DEFAULT,
                R.id.notif_ask_requirements,
                ActvMain.class,
                R.string.notif_reminders_title,
                R.string.notif_reminders_text,
                R.id.action_show_reminders);
    }

    public void cancelAskReminders() {
        MyLog.d(TAG, "-----> cancelAskReminders");
        cancelNotification(R.id.notif_ask_requirements);
    }

    /**
     * NEW MESSAGE, NEW ORDER
     */
    // ...........................................................
    // From ver 5 heads-up notifications interrupt UI if priority HIGH or higher
    // https://developer.android.com/guide/topics/ui/notifiers/notifications
    public void showNewMessage() {
        makeAndShowNotification(
                CHANNEL_ID_MSG,
                NotificationCompat.PRIORITY_MAX,       // should show heads-up
                R.id.notif_new_msg,
                ActvMessages.class,
                EProblem.MESSAGE_NEW,
                null);
    }

    public void cancelNewMessage() {
        cancelNotification(R.id.notif_new_msg);
    }

    // ...........................................................
    // From ver 5 heads-up notifications interrupt UI if priority HIGH or higher
    // https://developer.android.com/guide/topics/ui/notifiers/notifications
    public void showNewOrder() {
        makeAndShowNotification(
                CHANNEL_ID_ORDER,
                NotificationCompat.PRIORITY_MAX,       // should show heads-up
                R.id.notif_new_order,
                ActvOrdersAll.class,
                EProblem.ORDER_NEW,
                null
                // should show heads-up
        );
    }

    public void cancelNewOrder() {
        cancelNotification(R.id.notif_new_order);
    }


    /**
     * TRACKING
     */
    // ...........................................................
    public void showAskTracking() {
        makeAndShowNotification(
                CHANNEL_ID_TRACKING,
                NotificationCompat.PRIORITY_DEFAULT,
                R.id.notif_ask_tracking,
                ActvMain.class,
                EProblem.TRACKING_OFF,
                R.id.action_turn_on_tracking);
    }

    public void cancelAskTracking() {
        cancelNotification(R.id.notif_ask_tracking);
    }

    /**
     * GPS
     */
    // ...........................................................
    public void showAskGps() {
        makeAndShowNotification(
                CHANNEL_ID_TRACKING,
                NotificationCompat.PRIORITY_DEFAULT,
                R.id.notif_ask_gps,
                ActvMain.class,
                EProblem.GPS_OFF,
                R.id.action_turn_on_gps);
    }

    public void cancelAskGps() {
        cancelNotification(R.id.notif_ask_gps);
    }

    // ...........................................................
//    public void showAskSwitchToGps() {
////        new Intent(android.provider.Settings.ACTION_SETTINGS)
//        makeAndShowNotification(
//                CHANNEL_ID_TRACKING,
//                NotificationCompat.PRIORITY_DEFAULT,
//                R.id.notif_ask_switch_to_gps,
//                ActvMain.class,
//                EProblem.SWITCH_TO_GPS,
//                R.id.action_switch_to_gps);
//    }
//
//    public void cancelAskSwitchToGps() {
//        cancelNotification(R.id.notif_ask_switch_to_gps);
//    }

    /**
     * GPS
     */
    // ...........................................................
    public void showAskNetwork() {
        makeAndShowNotification(
                CHANNEL_ID_TRACKING,
                NotificationCompat.PRIORITY_DEFAULT,
                R.id.notif_ask_network,
                ActvMain.class,
                EProblem.NETWORK_OFF,
                R.id.action_turn_on_network);
    }

    public void cancelAskNetwork() {
        cancelNotification(R.id.notif_ask_network);
    }
}
