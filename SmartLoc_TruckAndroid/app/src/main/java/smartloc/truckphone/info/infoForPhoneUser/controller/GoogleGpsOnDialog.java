package smartloc.truckphone.info.infoForPhoneUser.controller;

import android.content.Context;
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

import javax.inject.Singleton;

import lombok.Setter;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.requirements.RequirementsProblems;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingLock;

import static smartloc.truckphone.test_helpers.waiting_counters.EWaiter.GoogleGps_CLICKED;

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
@Singleton
public class GoogleGpsOnDialog {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    public static final int REQUEST_CODE_ASK_GPS = 999;

    private final AppState appState;

    @Setter private Info info;
    @Setter private LocActivator locActivator;

    private int messageFixProblemsId;
    private int messageAllFixedId;
    private EShowAskTracking eShowProblems;


    public GoogleGpsOnDialog(@NotNull AppState appState) {
        this.appState = appState;
    }

    /**
     * It runs one or the other or both actions listed below, depending on problems preventing
     * tracking at the moment:
     * <ul>
     *     <li>if GPS is off - shows Google "Turn on GPS" dialog, giving the user button which will
     *     turn it on without going to phone Settings,</li>
     *     <li>once the dialog returned the result (asynchronously) it calls
     *     {@link Info#updateUiAll}</li>
     *     <li>that dialog, while preparing to show, calls {@link AppState#checkForLocatingNow()} and
     *     if any tracking problems are found - shows the {@link Dialogs#askFixLocating(boolean, int, Integer)}</li>
     * </ul>
     */
    public void googleAskGpsOn(int messageFixProblemsId,
                               int messageAllFixedId,
                               @NotNull EShowAskTracking eShowProblems) {

//        // stop ActvMain updating UI because GoogleGpsDialog will call it in a moment asynchronously
//        // in onGpsRequestResult(...)
//        ActvMain.skipUpdateUi++;


        this.messageFixProblemsId = messageFixProblemsId;
        this.messageAllFixedId = messageAllFixedId;
        this.eShowProblems = eShowProblems;

        final LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(5000);
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        final SettingsClient client = LocationServices.getSettingsClient(appState.getCurrActivity());

        final LocationSettingsRequest request = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)
                .setAlwaysShow(true)
                .build();

        // this runs prevents Dialogs.showNextAppDialog() run before GoogleGpsDialog finished.
        MyLog.d(TAG, "=====> googleAskGpsOn: SMARTLOC-THREAD -> 1");
//        info.startWaitForAppResume();

        final Task<LocationSettingsResponse> task = client.checkLocationSettings(request);
        MyLog.d(TAG, "=====> googleAskGpsOn: SMARTLOC-THREAD -> 2");

        task.addOnSuccessListener(e -> {
            info.showNextAppDialog();
        });

        task.addOnFailureListener(appState.getCurrActivity(), e -> {
            MyLog.d(TAG, "=====> googleAskGpsOn: SMARTLOC-THREAD -> 3");

            // GPS is off, but this can be fixed by showing the user a dialog.
            if (e instanceof ResolvableApiException) {
                MyLog.d(TAG, "=====> googleAskGpsOn: SMARTLOC-THREAD -> 4");

//                // we must only show dialog in UI thread
//                appState.getCurrActivity().runOnUiThread(
//                        () -> {
                            try {
                                MyLog.d(TAG, "=====> googleAskGpsOn: ANDROID-THREAD -> SHOW GOOGLE DIALOG");
                                // 2. async gets the result in BaseActivity.onActivityResult() where
                                //    calls onGpsRequestResult() here to update tracking status and
                                //    show tracking-problems-dialog if should
                                ((ResolvableApiException) e).startResolutionForResult(
                                        appState.getCurrActivity(),
                                        REQUEST_CODE_ASK_GPS);
                            } catch (IntentSender.SendIntentException sendEx) {
                                // Ignore the error.
                            }
//                        });
            }
        });
//        appState.getCurrActivity().runOnUiThread(
//                () -> {
//                    task.addOnFailureListener(appState.getCurrActivity(), e -> {
//                        if (e instanceof ResolvableApiException) {
//                            // GPS is off, but this can be fixed by showing the user a dialog.
//                            try {
//                                MyLog.d(TAG, "=====> googleAskGpsOn: SHOW GOOGLE DIALOG");
//                                // 2. async gets the result in BaseActivity.onActivityResult() where
//                                //    calls onGpsRequestResult() here to update tracking status and
//                                //    show tracking-problems-dialog if should
//                                ((ResolvableApiException) e).startResolutionForResult(
//                                        appState.getCurrActivity(),
//                                        REQUEST_CODE_ASK_GPS);
//                            } catch (IntentSender.SendIntentException sendEx) {
//                                // Ignore the error.
//                            }
//                        }
//                    });
//                });
    }

    /**
     * Only to be used in {@link BaseActivity#onActivityResult(int, int, Intent)}}
     */
    public void onGpsRequestResult(@NotNull Context context, int resultCode) {

        MyLog.d(TAG, "=====> onGpsRequestResult: ANDROID-THREAD -> ENTER METHOD");

        final RequirementsProblems allProblems = appState.checkAllRequirements();

//        if (!info.isCalledFromReminders())
//            new Handler(Looper.getMainLooper()).post(() -> {
                        MyLog.d(TAG, "=====> onGpsRequestResult: SMARTLOC-THREAD -> CALL Info.askFixTrackingLocating()");
                        info.askFixTrackingLocating(
//                        info.updateUiAll(
                                messageFixProblemsId,
                                messageAllFixedId,
                                allProblems,
                                eShowProblems);
//                    }
//            );

        if (appState.isLocatingAvailable(allProblems.locatingProblems))
            // TODO 9: if anything is to happen asynchronously from here to when LocTracker starts
            //  then pass null allProblems below instead of empty ProblemArr - to allow LocTracker
            //  update allProblems directly before trying to start (read the comment below)
            // We might pass null allProblems but that would trigger
            // - checking the allProblems again in startTaskLoop()
            // - and then again - since null would be returned there - in adjustEngineIfShould()
            // But if we pass non-null but empty ProblemArr none of the checks will be called.
            // What is harmless since we just checked there are no allProblems and creation of
            // ProblemArr is less costly than doing full check of all associated allProblems.
            locActivator.tryStartStopLocTracker(new ProblemArr());
        else
            // Tracking might be on but locating is unavailable - we turn it off here to
            // - keep isRunning=false for future
            // - save resources - unregister LocTrackerEngine in LocationManager
            locActivator.tryStartStopLocTracker(allProblems.locatingProblems);

//        MyLog.d(TAG, "=====> onGpsRequestResult: ANDROID-THREAD -> END METHOD");
        WaitingLock.unlock(TAG, "onGpsRequestResult", GoogleGps_CLICKED);
    }
}
