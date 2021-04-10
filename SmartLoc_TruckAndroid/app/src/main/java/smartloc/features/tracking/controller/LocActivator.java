package smartloc.features.tracking.controller;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.Date;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import lombok.Setter;
import smartloc.features.tracking.model.LocStorage;
import smartloc.globals.components.activityComponents.BaseActivity;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.utils.Util;
import smartloc.info.infoForServer.EEventReport;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.controller.main.mainLoop.EMainTask;
import smartloc.main.controller.main.mainLoop.MainLoop;
import smartloc.main.view.ActvMain;
import smartloc.truckPhone.R;

/**
 * Starts and stops tracking locations and updates TrackingButton accordingly.
 */
@Singleton
public class LocActivator {

    private final String LOG_TAG = "LocActivator";
    private final int NOTIFICATION_ID = 1;

    private final Main main;
    private final AppState appState;
    private final LocTracker locTracker;
    private final EventReport eventReport;
    private final LocStorage locStorage;
    private final Util util;

    @Setter private MainLoop mainLoop;

    
//    @Inject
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

    public void disableTracking() {
        locStorage.setTrackingEnabled(false);
        locTracker.stopTaskLoop();
        eventReport.sendEventPosition(EEventReport.TRACKING_OFF);

        mainLoop.enableTaskSingleRun(EMainTask.AUTOSTART_TRACKING, false, false);

        // TODO add INFO - askTrackingUpdateStatus()? - other - clean-up info about tracking problems?
//        // if ActvMain is on top now then update tracking button
//        updateTrackingButton();
//
//        // remove status bar icon
//        ((NotificationManager) main.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION_ID);
    }

    /** Starts tracking if the period of waiting expired. */
    public void update() {

        // TODO rebuild / remove class with new implementation
        if  (true) return;

        Date activateDate = locStorage.getTrackingAutoActivateDate();

        if( activateDate != null ) {

            Date now = new Date();

            if( activateDate.before(now) ) {
                enableTracking(null);
                disableAutoActivation();
//
//                // update tracking state_list_button_main
//                BaseActivity currentActivity = BaseActivity.getCurrentActivity();
//                if (currentActivity instanceof ActvMain)
//                    ((ActvMain)currentActivity).updateTrackingButton();
            }
        }
    }

    /**
     * Records the period of time after which the tracking will automatically startTracking again.
     */
    public void activateAfter(int days, int hours, int minutes) {
        Date activateDate = new Date();

        activateDate.setTime(activateDate.getTime()
                + days * 24 * 60 * 60 * 1000
                + hours * 60 * 60 * 1000
                + minutes * 60 * 1000
        );

        locStorage.setTrackingAutoActivateDate(activateDate);
    }

//    public void deactivateAfter(int hours, int minutes) {
//        Date activateDate = new Date();
//
//        activateDate.setTime(activateDate.getTime()
//                + days * 24 * 60 * 60 * 1000
//            + hours * 60 * 60 * 1000
//            + minutes * 60 * 1000
//            );
//
//        // TODO make it WORK - now only temp mock/fix/totally untested, necessary for LocTrackerStop Dialog
//        locStorage.setTrackingAutoDeactivatorDate(activateDate);
//    }

    /**
     * Disables this tracking auto-activation while the user chooses new tracking auto-startTracking time.
     */
    public void disableAutoActivation() {
        locStorage.setTrackingAutoActivateDate(null);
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

    private void updateTrackingButton() {
        BaseActivity currentActivity = BaseActivity.getCurrentActivity();
        if (currentActivity instanceof ActvMain)
            ((ActvMain)currentActivity).updateTrackingButton();
    }


}
