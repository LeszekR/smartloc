package smartloc.truckPhone.features.tracking.controller;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import smartloc.truckPhone.R;
import smartloc.truckPhone.globals.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.view.ActvMain;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;
//import smartloc.truckPhone.features.tracking.trackingService.LocationReadSave_service;
//import smartloc.truckPhone.features.tracking.trackingService.LocationSend_service;


/**
 * Starts and stops tracking locations and updates TrackingButton accordingly.
 */
//==================================================================================================
@Singleton
public class LocActivator {

    private final String LOG_TAG = "LocActivator";
    private final int NOTIFICATION_ID = 1;

    private Main context;
    private LocStorage locStorage;
    private Util util;
    
    
    
    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public LocActivator(
            @NonNull Main main,
            @NonNull LocStorage locStorage,
            @NonNull Util util) {
        
        this.context = main;
        this.locStorage = locStorage;
        this.util = util;
    }


    // PUBLIC
    //==============================================================================================
    public void enableTracking() {
        MyLog.i(LOG_TAG, "Starting tracking.");

        // activate receiving fresh locations and keeping last one available
        // TODO implement properly
//        Main.getInstance().getLocTracker().start();

        // Save current decision of the user for future launches
        locStorage.setTrackingEnabled(true);

        // if ActvMain is on top now then update tracking button
        updateTrackingButton();

        // show status bar icon
        addTrackingStatusBarIcon();
    }

    //----------------------------------------------------------------------------------------------
    public void disableTracking() {
        MyLog.i(LOG_TAG, "Stopping tracking.");

        // stopTracking receiving fresh locations
        // TODO uncomment and / or fix after proper implementation of LocActivator and LocTracker
//        Main.getInstance().getLocTracker().stopLocProvider();

        // activate recording receiving fresh locations
        // TODO implement properly
//        locStorage.setTrackingEnabled(false);

        // if ActvMain is on top now then update tracking button
        updateTrackingButton();

        // remove status bar icon
        ((NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION_ID);
    }


    // PRIVATE
    //==============================================================================================
    // Adds status bar icon
    private void addTrackingStatusBarIcon() {
        
        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(context)
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setContentTitle(util.translate(R.string.app_name));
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
    private void updateTrackingButton() {
        BaseActivity currentActivity = BaseActivity.getCurrentActivity();
        if (currentActivity instanceof ActvMain)
            ((ActvMain)currentActivity).updateTrackingButton();
    }
}
