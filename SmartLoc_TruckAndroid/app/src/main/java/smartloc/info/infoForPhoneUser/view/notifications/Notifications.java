package smartloc.info.infoForPhoneUser.view.notifications;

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
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static android.content.Context.NOTIFICATION_SERVICE;
import static androidx.core.content.ContextCompat.getSystemService;

@Singleton
public class Notifications {

    private final Main main;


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
}
