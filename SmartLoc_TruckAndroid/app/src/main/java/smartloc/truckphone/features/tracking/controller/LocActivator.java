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

import org.jetbrains.annotations.NotNull;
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
import smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking;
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
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_NEVER;

/**
 * Starts and stops tracking locations and updates TrackingButton accordingly.
 */
@Singleton
public class LocActivator {

    private static final int REQUEST_CODE_ASK_GPS = 999;

    private final Config config;
    private final AppState appState;
    private final UtilsTime utilsTime;
    private final LocTracker locTracker;
    private final EventReport eventReport;
    private final LocStorage locStorage;
    private final Info info;

    @Setter private MainLoop mainLoop;
    @Setter private ActvMain actvMain;


    public LocActivator(
            @NonNull Config config, 
            @NonNull AppState appState,
            @NonNull UtilsTime utilsTime,
            @NonNull LocTracker locTracker,
            @NonNull EventReport eventReport,
            @NonNull LocStorage locStorage,
            @NonNull Info info) {

        this.config = config;
        this.appState = appState;
        this.utilsTime = utilsTime;
        this.locTracker = locTracker;
        this.eventReport = eventReport;
        this.locStorage = locStorage;
        this.info = info;
    }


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
        // send event first, before you stop LocTracker
        eventReport.sendEventPosition(EEventReport.TRACKING_OFF);

        // Stop LocTracker before setting it disabled in LocStorage.
        // Here any packets waiting for position will be released with best obtainable location.
        locTracker.stop();

        // Set tracking disabled ONLY after sendEventPosition() and stop() - otherwise LocTracker
        // will always release waiting packets with NULL position, because it only provides real one
        // when tracking is enabled.
        locStorage.setTrackingEnabled(false);

        mainLoop.enableTaskSingleRun(EMainTask.AUTOSTART_TRACKING, false, false);

        info.askTrackingUpdateStatus(
                R.string.dialog_enable_tracking_locactivator_disable,
                R.string.dialog_enable_tracking_will_work_when_starts,
                appState.checkForTracking(),
                DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF);
    }

    /**
     * Records the period of time after which the tracking will automatically startTracking again.
     */
    public void activateAfter(int days, int hours, int minutes) {

        Date activateDate = new Date();

        activateDate.setTime(utilsTime.nowMillis()
                + days * config.ONE_DAY
                + hours * config.ONE_HOUR
                + minutes * config.ONE_MINUTE
        );

        locStorage.setTrackingAutoActivateDate(activateDate);
    }

    public void tryActivateTracking() {
        if (locStorage.getTrackingAutoActivateDate() <= utilsTime.nowMillis())
            enableTracking(null);
    }

    /**
     * Disables this tracking auto-activation while the user chooses new tracking auto-startTracking time.
     */
    public void disableAutoActivation() {
        locStorage.setTrackingAutoActivateDate(null);
    }

    // TU PRZERWAŁEM
    // TODO 0: plan tests for all cases - check:
    //  - dialogs show when needed
    //  - with correct messages
    //  - dialogs show only once

    /**
     * If devices GPS is off will show dialog where the user can turn it on immediately
     * <br><br>
     * Sources:
     * <br>https: *stackoverflow.com/questions/4721449/how-can-i-enable-or-disable-the-gps-programmatically-on-android
     * <br>https: *www.youtube.com/watch?v=iz0mnhhcthg
     * <br>https: *developers.google.com/android/reference/com/google/android/gms/location/LocationRequest
     * <br>https: *stackoverflow.com/questions/31235564/locationsettingsrequest-dialog-to-enable-gps-onactivityresult-skipped
     * <br>https: *developers.google.com/android/reference/com/google/android/gms/location/SettingsApi
     * <br>https: *developers.google.com/android/reference/com/google/android/gms/location/LocationSettingsRequest.Builder
     * <br>https: *developers.google.com/android/reference/com/google/android/gms/location/LocationSettingsResult#getLocationSettingsStates()
     */
    public void askGpsOnNoDialog() {
        askGpsOn(0, null, DIALOG_NEVER);
    }

    public void askGpsOn(int messageFixProblemsId,
                         @Nullable Integer messageAllFixedId,
                         @NotNull EShowAskTracking eShowProblems) {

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

        // TODO 0: test this:
        //  - with some dialog in dialogQueue the dialog is shown immediately after askGpsOn dialog
        //  - toggle GPS changes color of ActvMain toggle-tracking button
        task.addOnSuccessListener(
                actvMain,
                locationSettingsResponse -> {
                    ProblemArr problems = appState.checkForTracking();
                    info.askTrackingUpdateStatus(messageFixProblemsId, messageAllFixedId, problems, eShowProblems);
                });

        task.addOnFailureListener(actvMain, e -> {
            info.updateButtonTracking();
            if (e instanceof ResolvableApiException) {
                // GPS is off, but this can be fixed by showing the user a dialog.
                try {
                    // Show the dialog by calling startResolutionForResult() and check the result
                    // in onActivityResult().
                    ((ResolvableApiException) e).startResolutionForResult(actvMain, REQUEST_CODE_ASK_GPS);
                } catch (IntentSender.SendIntentException sendEx) {
                    // Ignore the error.
                }
            }
        });
    }

    /**
     * Part of solution showing "enable GPS" Google dialog to the user.
     * <br>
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
