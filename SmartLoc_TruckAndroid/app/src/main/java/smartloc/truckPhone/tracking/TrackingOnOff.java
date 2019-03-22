package smartloc.truckPhone.tracking;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.support.v4.app.NotificationCompat;

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.activities.BaseActivity;
import smartloc.truckPhone.activities.MainActivity;
//import smartloc.truckPhone.tracking.trackingService.LocationReadSave_service;
//import smartloc.truckPhone.tracking.trackingService.LocationSend_service;


/**
 * Starts and stops tracking locations and updates TrackingButton accordingly.
 */
//==================================================================================================
public class TrackingOnOff {

    //Constants
    private static final String LOG_TAG = "TrackingOnOff";
    private static final int NOTIFICATION_ID = 1;


    // PUBLIC
    //==============================================================================================
    public static void enableTrackingInPersistent() {
        MyLog.i(LOG_TAG, "Starting tracking.");

        // activate tracking
        Main.getInstance().getPersistentData().setTrackingEnabled(true);

        // show status bar icon
        addTrackingStatusBarIcon();
    }

    //----------------------------------------------------------------------------------------------
    public static void disableTrackingInPersistent() {
        MyLog.i(LOG_TAG, "Stopping tracking.");

        // stop tracking
        Main.getInstance().getPersistentData().setTrackingEnabled(false);

        // remove status bar icon
        Context context = Main.getInstance();
        ((NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION_ID);
    }


    // PRIVATE
    //==============================================================================================
    /**
     * Adds status bar icon
     */
    private static void addTrackingStatusBarIcon() {
        Context context = Main.getInstance();
        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(context)
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setContentTitle(Util.translate(R.string.app_name));
        Intent resultIntent = new Intent(context, context.getClass());
        PendingIntent resultPendingIntent = PendingIntent.getActivity(
                context,
                0,
                resultIntent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        mBuilder.setContentIntent(resultPendingIntent);
        Notification notification = mBuilder.build();
        notification.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;
        NotificationManager mNotifyMgr = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        mNotifyMgr.notify(NOTIFICATION_ID, notification);
    }
}
