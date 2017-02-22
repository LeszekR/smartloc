package smartloc.driver.tracking;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.support.v4.app.NotificationCompat;
import android.util.Log;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.Util;

public class TrackingUtility {
    //Constants
    private static final String LOG_TAG = "TrackingUtility";
    private static final int NOTIFICATION_ID = 1;

    public static void startTracking(Activity activity) {
        Log.i(LOG_TAG, "Starting tracking.");

        Intent intentService = new Intent(activity, MonitorService.class);
        activity.startService(intentService);

        // add status bar icon
        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(activity)
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setContentTitle(Util.translate(R.string.app_name));
        Intent resultIntent = new Intent(activity, activity.getClass());
        PendingIntent resultPendingIntent = PendingIntent.getActivity(
                activity,
                0,
                resultIntent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        mBuilder.setContentIntent(resultPendingIntent);
        Notification notification = mBuilder.build();
        notification.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;
        NotificationManager mNotifyMgr = (NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE);
        mNotifyMgr.notify(NOTIFICATION_ID, notification);

        Main.getInstance().getPersistentData().setTrackingEnabled(true);
    }

    public static void stopTracking(Activity activity) {
        Log.i(LOG_TAG, "Stopping tracking.");

        AlarmManager alarmManager = (AlarmManager) activity.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(LocationSender.ACTION_PULSE_SERVER_ALARM);
        PendingIntent alarmIntent = PendingIntent.getBroadcast(activity, 0, intent, 0);
        alarmManager.cancel(alarmIntent);
        Intent intentService = new Intent(activity, MonitorService.class);
        activity.stopService(intentService);

        // remove status bar icon
        ((NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION_ID);

        Main.getInstance().getPersistentData().setTrackingEnabled(false);
    }
}
