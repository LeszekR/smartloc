package smartloc.truckphone.features.tracking.controller;

import java.util.Date;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import lombok.Setter;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.view.ActvMain;

/**
 * Starts and stops tracking locations and updates TrackingButton accordingly.
 */
@Singleton
public class LocActivator {

    private final int NOTIFICATION_ID = 1;

    private final Main main;
    private final AppState appState;
    private final LocTracker locTracker;
    private final EventReport eventReport;
    private final LocStorage locStorage;
    private final Info info;

    @Setter private MainLoop mainLoop;
//    @Setter private Info info;

    
    public LocActivator(
            @NonNull Main main,
            @NonNull AppState appState,
            @NonNull LocTracker locTracker,
            @NonNull EventReport eventReport,
            @NonNull LocStorage locStorage,
            @NonNull Info info) {
        
        this.main = main;
        this.appState = appState;
        this.locTracker = locTracker;
        this.eventReport = eventReport;
        this.locStorage = locStorage;
        this.info = info;
    }


    // PUBLIC
    //==============================================================================================
    public void enableTracking(ProblemArr problems) {
        if (problems == null)
            problems = appState.checkForTracking();
        locStorage.setTrackingEnabled(true);
        locTracker.startTaskLoop(problems);
        eventReport.sendEventPosition(EEventReport.TRACKING_ON);

        // TODO only mock args!! - replace with proper ones
        info.askTrackingUpdateStatus("", null, false);
    }

    public void disableTracking() {
        locTracker.stopTaskLoop();
        locStorage.setTrackingEnabled(false);
        mainLoop.enableTaskSingleRun(EMainTask.AUTOSTART_TRACKING, false, false);
        eventReport.sendEventPosition(EEventReport.TRACKING_OFF);

        // TODO only mock args!! - replace with proper ones
        info.askTrackingUpdateStatus("", null, false);
    }

//    /** Starts tracking if the period of waiting expired. */
//    public void update() {
//
//        // TODO rebuild / remove class with new implementation
//        if  (true) return;
//
//        Date activateDate = locStorage.getTrackingAutoActivateDate();
//
//        if( activateDate != null ) {
//
//            Date now = new Date();
//
//            if( activateDate.before(now) ) {
//                enableTracking(null);
//                disableAutoActivation();
////
////                // update tracking state_list_button_main
////                BaseActivity currentActivity = BaseActivity.getCurrentActivity();
////                if (currentActivity instanceof ActvMain)
////                    ((ActvMain)currentActivity).updateTrackingButton();
//            }
//        }
//    }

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
//    // Adds status bar icon
//    private void addTrackingStatusBarIcon() {
//
//        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(main)
//                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
//                .setContentTitle(main.getString(R.string.app_name));
//        Intent resultIntent = new Intent(main, main.getClass());
//        PendingIntent resultPendingIntent = PendingIntent.getActivity(
//                main,
//                0,
//                resultIntent,
//                PendingIntent.FLAG_UPDATE_CURRENT);
//        mBuilder.setContentIntent(resultPendingIntent);
//        Notification notification = mBuilder.build();
//        notification.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;
//        NotificationManager mNotifyMgr = (NotificationManager) main.getSystemService(Context.NOTIFICATION_SERVICE);
//        mNotifyMgr.notify(NOTIFICATION_ID, notification);
//    }

    private void updateTrackingButton() {
        if (appState.isMainActvVisible())
            ((ActvMain)appState.getCurrActivity()).updateTrackingButton();
//        BaseActivity currentActivity = BaseActivity.getCurrentActivity();
//        if (currentActivity instanceof ActvMain)
//            ((ActvMain)currentActivity).updateTrackingButton();
    }
}
