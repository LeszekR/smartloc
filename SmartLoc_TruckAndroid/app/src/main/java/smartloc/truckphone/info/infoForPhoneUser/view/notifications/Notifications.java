package smartloc.truckphone.info.infoForPhoneUser.view.notifications;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.notification.StatusBarNotification;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.R;

import static android.content.Context.NOTIFICATION_SERVICE;
import static androidx.core.content.ContextCompat.getSystemService;

@Singleton
public class Notifications {

    private final Main main;


    // TODO INFO: solve isShowing for lower build versions
    @RequiresApi(api = Build.VERSION_CODES.M)
    public boolean isShowing(int notifId) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(main, NotificationManager.class);
        StatusBarNotification[] notifications = notificationManager.getActiveNotifications();
        for (StatusBarNotification notification : notifications)
            if (notification.getId() == notifId)
                return true;
        return false;
    }

    public Notifications(@NonNull Main main) {
        this.main = main;
    }

    public void showTrackingOn() {
        addNotification(R.string.app_name, R.id.notif_tracking_on);
    }

    public void cancelTrackingOn() {
        cancelNotification(R.id.notif_tracking_on);
    }


    private void cancelNotification(int notifId) {
        String ns = NOTIFICATION_SERVICE;
        NotificationManager nMgr = (NotificationManager) main.getSystemService(ns);
        nMgr.cancel(notifId);
    }

    private void addNotification(int messageId, int notifId) {
        if (isShowing(notifId))
            return;

        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(main)
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setContentTitle(main.getString(messageId));
        Intent resultIntent = new Intent(main, main.getClass());
        PendingIntent resultPendingIntent = PendingIntent.getActivity(
                main,
                0,
                resultIntent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        mBuilder.setContentIntent(resultPendingIntent);
        Notification notification = mBuilder.build();
        notification.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;
        NotificationManager mNotifyMgr = (NotificationManager) main.getSystemService(NOTIFICATION_SERVICE);
        mNotifyMgr.notify(R.id.notif_tracking_on, notification);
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
