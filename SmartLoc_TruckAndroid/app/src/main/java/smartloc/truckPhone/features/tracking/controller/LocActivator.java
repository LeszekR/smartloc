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
import lombok.Setter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.globals.components.activityComponents.BaseActivity;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskEnableParams;
import smartloc.truckPhone.info.infoForServer.EEventReport;
import smartloc.truckPhone.info.infoForServer.EventReport;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckPhone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckPhone.main.model.AppState;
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

    private Main main;
    private AppState appState;
    private LocTracker locTracker;
    private EventReport eventReport;
    private LocStorage locStorage;
    private Util util;

    @Setter private MainLoop mainLoop;

    
    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public LocActivator(
            @NonNull Main main,
            @NonNull AppState appState,
            @NonNull LocTracker locTracker,
            @NonNull EventReport eventReport,
            @NonNull LocStorage locStorage,
            @NonNull Util util) {
        
        this.main = main;
        this.appState = appState;
        this.locTracker = locTracker;
        this.eventReport = eventReport;
        this.locStorage = locStorage;
        this.util = util;
    }


    // PUBLIC
    //==============================================================================================
    public void enableTracking(ProblemArr problems) {
        MyLog.i(LOG_TAG, "Starting tracking.");
        
        if (problems == null)
            problems = appState.checkForTracking();

        locStorage.setTrackingEnabled(true);
        locTracker.startTaskLoop(problems);
        eventReport.sendEventPosition(EEventReport.TRACKING_ON);
        
        // TODO make sure updateTrackingButton and addTrackingStatusBarIcon are done in Info
//        // if ActvMain is on top now then update tracking button
//        updateTrackingButton();
//
//        // show status bar icon
//        addTrackingStatusBarIcon();
    }

    //----------------------------------------------------------------------------------------------
    public void disableTracking() {
        MyLog.i(LOG_TAG, "Stopping tracking.");

        locStorage.setTrackingEnabled(false);
        locTracker.stopTaskLoop();
        eventReport.sendEventPosition(EEventReport.TRACKING_OFF);

        TaskEnableParams params = new TaskEnableParams(false, 1, false);
        mainLoop.enableTask(EMainTask.AUTOSTART_TRACKING, params);

        // TODO add INFO - askTrackingUpdateStatus()? - other - clean-up info about tracking problems?
//        // if ActvMain is on top now then update tracking button
//        updateTrackingButton();
//
//        // remove status bar icon
//        ((NotificationManager) main.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION_ID);
    }


    // PRIVATE
    //==============================================================================================
    // Adds status bar icon
    private void addTrackingStatusBarIcon() {
        
        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(main)
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setContentTitle(util.translate(R.string.app_name));
        Intent resultIntent = new Intent(main, main.getClass());
        PendingIntent resultPendingIntent = PendingIntent.getActivity(
                main,
                0,
                resultIntent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        mBuilder.setContentIntent(resultPendingIntent);
        Notification notification = mBuilder.build();
        notification.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;
        NotificationManager mNotifyMgr = (NotificationManager) main.getSystemService(Context.NOTIFICATION_SERVICE);
        mNotifyMgr.notify(NOTIFICATION_ID, notification);
    }

    //----------------------------------------------------------------------------------------------
    private void updateTrackingButton() {
        BaseActivity currentActivity = BaseActivity.getCurrentActivity();
        if (currentActivity instanceof ActvMain)
            ((ActvMain)currentActivity).updateTrackingButton();
    }
}
