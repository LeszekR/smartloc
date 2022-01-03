package smartloc.truckphone.features.tracking.controller;

import android.content.Intent;
import android.content.IntentSender;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.Task;

import org.jetbrains.annotations.Nullable;

import java.util.Date;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.view.ActvMain;

import static android.app.Activity.RESULT_CANCELED;
import static android.app.Activity.RESULT_OK;
import static smartloc.truckphone.globals.utils.UtilStatic.showToast;
import static smartloc.truckphone.info.infoForPhoneUser.controller.Info.EShowAskEnableTracking.DIALOG_IF_HAS_PROBLEMS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.Info.EShowAskEnableTracking.DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKINGOFF;

/**
 * Starts and stops tracking locations and updates TrackingButton accordingly.
 */
@Singleton
public class LocActivator {

    private static final int REQUEST_CODE_ASK_GPS = 999;

    private final AppState appState;
    private final UtilsTime utilsTime;
    private final LocTracker locTracker;
    private final EventReport eventReport;
    private final LocStorage locStorage;
    private final Info info;

    @Setter private MainLoop mainLoop;
    @Setter private ActvMain actvMain;


    public LocActivator(
            @NonNull AppState appState,
            @NonNull UtilsTime utilsTime,
            @NonNull LocTracker locTracker,
            @NonNull EventReport eventReport,
            @NonNull LocStorage locStorage,
            @NonNull Info info) {

        this.appState = appState;
        this.utilsTime = utilsTime;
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

        // Info will not show dialog if problems == null
        info.askTrackingUpdateStatus(
                R.string.dialog_enable_tracking_locactivator_enable,
                R.string.dialog_enable_tracking_all_fixed,
                problems,
                DIALOG_IF_HAS_PROBLEMS);
    }

    public void disableTracking() {
        locTracker.releaseWaitingPacketsOnTrackingStop();
        locTracker.stop();
        locStorage.setTrackingEnabled(false);
        mainLoop.enableTaskSingleRun(EMainTask.AUTOSTART_TRACKING, false, false);
        eventReport.sendEventPosition(EEventReport.TRACKING_OFF);

//        ProblemArr problems = appState.checkForTracking();
//        if (problems != null)
//            problems.remove(EProblem.TRACKING_OFF);

//        if (problems != null && !problems.isEmpty())
        info.askTrackingUpdateStatus(
                R.string.dialog_enable_tracking_locactivator_disable,
                R.string.dialog_enable_tracking_all_fixed,
                appState.checkForTracking(),
                DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKINGOFF);
    }

//    /** Starts tracking if the period of waiting expired. */
//    public void update() {
//
//        // TODO 9: rebuild / remove class with new implementation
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
////                    ((ActvMain)currentActivity).updateButtonTracking();
//            }
//        }
//    }

    /**
     * Records the period of time after which the tracking will automatically startTracking again.
     */
    public void activateAfter(int days, int hours, int minutes) {

        Date activateDate = new Date();

        activateDate.setTime(utilsTime.nowMillis()
                + days * Config.ONE_DAY
                + hours * Config.ONE_HOUR
                + minutes * Config.ONE_MINUTE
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
//        // TODO 9: make it WORK - now only temp mock/fix/totally untested, necessary for LocTrackerStop Dialog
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


    // Sources:
    // https://stackoverflow.com/questions/4721449/how-can-i-enable-or-disable-the-gps-programmatically-on-android
    // https://www.youtube.com/watch?v=iz0mnhhcthg
    // https://developers.google.com/android/reference/com/google/android/gms/location/LocationRequest
    // https://stackoverflow.com/questions/31235564/locationsettingsrequest-dialog-to-enable-gps-onactivityresult-skipped
    // https://developers.google.com/android/reference/com/google/android/gms/location/SettingsApi
    // https://developers.google.com/android/reference/com/google/android/gms/location/LocationSettingsRequest.Builder
    // https://developers.google.com/android/reference/com/google/android/gms/location/LocationSettingsResult#getLocationSettingsStates()


    /**
     * If devices GPS is off will show dialog where the user can turn it on immediately
     */
    public void askGpsOn() {
        final LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(5000);
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        final SettingsClient client = LocationServices.getSettingsClient(actvMain);

        final LocationSettingsRequest request = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)
                .setAlwaysShow(true)
                .build();

        final Task<LocationSettingsResponse> task = client.checkLocationSettings(request);

        // TODO 3: test this:
        //  - toggle GPS changes color of ActvMain toggle-tracking button
        //  - with some dialog in dialogQueue the dialog is shown immediately after askGpsOn dialog
        task.addOnSuccessListener(
                actvMain,
                locationSettingsResponse -> {
                    info.updateButtonTracking();
                    showToast(actvMain, actvMain.getString(R.string.toast_gps_on));
                });

        task.addOnFailureListener(actvMain, e -> {
            info.updateButtonTracking();
            if (e instanceof ResolvableApiException) {
                // GPS is off, but this can be fixed by showing the user a dialog.
                try {
                    // Show the dialog by calling startResolutionForResult(),
                    // and check the result in onActivityResult().
                    ((ResolvableApiException) e).startResolutionForResult(actvMain, REQUEST_CODE_ASK_GPS);
                } catch (IntentSender.SendIntentException sendEx) {
                    // Ignore the error.
                }
            }
        });
    }

    /**
     * Only to be called in {@link ActvMain#onActivityResult(int, int, android.content.Intent)}
     */
    public void onGpsRequestResult(int requestCode, int resultCode, @Nullable Intent data) {
        info.updateButtonTracking();
        if (requestCode == REQUEST_CODE_ASK_GPS) {
            if (resultCode == RESULT_OK)
                showToast(actvMain, actvMain.getString(R.string.toast_gps_on));
            else if (resultCode == RESULT_CANCELED)
                showToast(actvMain, actvMain.getString(R.string.toast_gps_refused));
        }
    }

}
