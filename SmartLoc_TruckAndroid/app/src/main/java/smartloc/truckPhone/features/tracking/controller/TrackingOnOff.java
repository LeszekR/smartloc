package smartloc.truckPhone.features.tracking.controller;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.support.v4.app.NotificationCompat;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.debugTools.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.main.view.ActvMain;
//import smartloc.truckPhone.features.tracking.trackingService.LocationReadSave_service;
//import smartloc.truckPhone.features.tracking.trackingService.LocationSend_service;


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
    public static void enableTracking() {
        MyLog.i(LOG_TAG, "Starting tracking.");

        // activate receiving fresh locations and keeping last one available
        Main.getInstance().getLocTracker().start();

        // Save current decision of the user for future launches
        Main.getInstance().getStorageTrack().setTrackingEnabled(true);

        // if ActvMain is on top now then update tracking button
        updateTrackingButton();

        // show status bar icon
        addTrackingStatusBarIcon();
    }

    //----------------------------------------------------------------------------------------------
    public static void disableTracking() {
        MyLog.i(LOG_TAG, "Stopping tracking.");

        // stop receiving fresh locations
        Main.getInstance().getLocTracker().stop();

        // activate recording receiving fresh locations
        Main.getInstance().getStorageTrack().setTrackingEnabled(false);

        // if ActvMain is on top now then update tracking button
        updateTrackingButton();

        // remove status bar icon
        Context context = Main.getInstance();
        ((NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION_ID);
    }


    // PRIVATE
    //==============================================================================================
    // Adds status bar icon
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

    //----------------------------------------------------------------------------------------------
    private static void updateTrackingButton() {
        BaseActivity currentActivity = BaseActivity.getCurrentActivity();
        if (currentActivity instanceof ActvMain)
            ((ActvMain)currentActivity).updateTrackingButton();
    }
}
