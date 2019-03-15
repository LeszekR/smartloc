package smartloc.truckPhone.main;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.provider.Settings;
import android.support.annotation.NonNull;

import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import java.net.HttpURLConnection;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activities.BaseActivity;
import smartloc.truckPhone.activities.MainActivity;
import smartloc.truckPhone.activities.RodoActivity;
import smartloc.truckPhone.communication.sendReceive.rawNetwork.LastNetworkRequestStatus;
import smartloc.truckPhone.communication.sendReceive.sendReceive.Receiver;
import smartloc.truckPhone.communication.sendReceive.sendReceive.Scheduler;
import smartloc.truckPhone.communication.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.dialogs.NotificationDialogFragment;
import smartloc.truckPhone.dialogs.PhoneDialogFragment;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.tracking.LocationReadSave;
import smartloc.truckPhone.tracking.LocationTracker;
import smartloc.truckPhone.tracking.TrackingAutoActivator;
import smartloc.truckPhone.tracking.TrackingOnOff;
import smartloc.truckPhone.utils.AuthenticationChecker;
import smartloc.truckPhone.utils.GlobalJavascriptInterface;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Permissions;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.DebugSettings;


//==================================================================================================
public class Main extends Application {

    private static final String LOG_TAG = "Main";
    private static final String DIALOG_TAG = "notification_dialog_fragment";

    //Instance
    private static Main instance;

    //Data
    @NonNull
    private Sender sender = new Sender();
    @NonNull
    private Scheduler scheduler = new Scheduler();
    @NonNull
    private Receiver receiver = new Receiver();
    @NonNull
    private GlobalJavascriptInterface javascriptInterface = new GlobalJavascriptInterface();
    @NonNull
    private AuthenticationChecker authenticationChecker = new AuthenticationChecker();
    @NonNull
    private TrackingAutoActivator trackingAutoActivator = new TrackingAutoActivator();
    @NonNull
    private LocationReadSave locationRecorder = new LocationReadSave();
//    private boolean permissionsGranted = false;

    // late-created
    private boolean lateInitDone;
    private PersistentData persistentData;
    private LocationTracker locationTracker;
    private NotificationDialogFragment dialogFragment;
    private PhoneDialogFragment phoneDialogFragment;


    // APP START
    //==============================================================================================
    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        init();
        MyLog.i(LOG_TAG, "Application instance created.");
    }


    // PUBLIC
    //==============================================================================================
    public void onActivityCreated(@NonNull Activity activity) {

//        if (!setPermisRodoPhoneGoogle(activity)) {
//            TrackingOnOff.stopTracking();
//            return;
//        }
//
//        // start tracking if possible
//        if (persistentData.isTrackingEnabled()) {
//            TrackingOnOff.startTracking();
//            Util.askTurnOnGpsIfShould(activity);
//        }
//        // or stop tracking
//        else
//            TrackingOnOff.stopTracking();
    }

    //----------------------------------------------------------------------------------------------
    public void onActivityStarted(Activity activity) {

        BaseActivity baseActivity = (BaseActivity) activity;

        if (baseActivity.isReturnFromSettings()) {
            if (!Permissions.checkIfAllPermissionsAreGranted(activity))
                baseActivity.setReturnFromCallback(true);
            else
                baseActivity.setReturnFromCallback(false);
        }
    }

    //----------------------------------------------------------------------------------------------
    public void onActivityResumed(Activity activity) {

//        if (!checkPermissionsAccepted(activity))
//            return;
//
//        if (!persistentData.isRodoAccepted())
//            return;
//
//        if (Main.getInstance().getPersistentData().getPhoneNumber() == null)
//            askForPhoneNo((MainActivity) activity);
//
//        ensureGooglePlayServicesAvailable(activity);

        if (!checkPermissionsAccepted(activity)) {
            TrackingOnOff.stopTracking();
            return;
        }

        if (!(activity instanceof RodoActivity) && !persistentData.isRodoAccepted())
            ((BaseActivity) activity).startRodoActivity();

        if (!persistentData.isRodoAccepted()) {
            // TODO dialog that RODO must be accepted with buttons: Exit, Return to RODO
            TrackingOnOff.stopTracking();
            return;
        }

        if (Main.getInstance().getPersistentData().getPhoneNumber() == null)
            askForPhoneNo((MainActivity) activity);

        // start tracking if possible
        if (persistentData.isTrackingEnabled()) {
            TrackingOnOff.startTracking();
            Util.askTurnOnGpsIfShould(activity);
        }
        // or stop tracking
        else
            TrackingOnOff.stopTracking();

        ensureGooglePlayServicesAvailable(activity);

        showLastNetworkError(activity);
    }

    //----------------------------------------------------------------------------------------------
    public void onActivityPaused(Activity activity) {
        if (dialogFragment != null) {
            dialogFragment.dismiss();
            dialogFragment = null;
        }
        if (phoneDialogFragment != null) {
            phoneDialogFragment.dismiss();
            phoneDialogFragment = null;
        }
    }


    // PRIVATE
    //==============================================================================================
    private void init() {

        // instantiate late-created components
        persistentData = new PersistentData();
        locationTracker = new LocationTracker(this);

        // debug init
        DebugSettings.doDebugInit();

        MyLog.v(LOG_TAG, "Initializing.");

        // init everything that depends on google play services
        tryInitEverythingWhichDependsOnGooglePlayServices();

        // Start the loop of regular sending data, requests, turning on activities, etc.
        // - everything that will be done in regular intervals, set in time-interval variables
        // associated with each of corresponding activities.
        startUpdateTimerLoop();
    }

//    //----------------------------------------------------------------------------------------------
//    private void checkLateInit(@NonNull Activity activity) {
//
//        if (lateInitDone)
//            return;
//
//        lateInitDone = true;
//
//        MyLog.v(LOG_TAG, "Late init.");
//
////        // Display RODO dialog
////        if (persistentData.isFirstRun()) {
////            ((BaseActivity) activity).startRodoActivity();
////            persistentData.setFirstRun(false);
////        }
////
////        // If application is launched second time, check RODO agreement, if refused, show info
////        // and close up
////        else if (!persistentData.isRodoAccepted()) {
////            NotificationDialogFragment fragment = NotificationDialogFragment.newInstance(
////                    getResources().getString(R.string.rodo_notification_title),
////                    getResources().getString(R.string.rodo_notification_message),
////                    "",
////                    getResources().getString(R.string.button_quit_smartloc)
////            );
////            fragment.setCancelable(false);
////            fragment.setPositiveButtonListener(v -> {
////                fragment.dismiss();
////                activity.finish();
////                Util.exit();
////            });
////            fragment.show(((BaseActivity) activity).getSupportFragmentManager(), "REJECT_TAG");
////        }
//
//        setPermisRodoPhoneGoogle(activity);
//    }

//    //----------------------------------------------------------------------------------------------
//    private boolean setPermisRodoPhoneGoogle(@NonNull Activity activity) {
//        if (!checkPermissionsAccepted(activity))
//            return false;
//
//        if (!persistentData.isRodoAccepted())
//            ((BaseActivity) activity).startRodoActivity();
//
//        if (!persistentData.isRodoAccepted())
//            // TODO dialog that RODO must be accepted with buttons: Exit, Return to RODO
//            return false;
//
//        if (Main.getInstance().getPersistentData().getPhoneNumber() == null)
//            askForPhoneNo((MainActivity) activity);
//
//        ensureGooglePlayServicesAvailable(activity);
//
//        return true;
//    }

    //----------------------------------------------------------------------------------------------

    /**
     * Starts timer which will regularly try to send all pending requests and turn on all switched
     * off activities  - by calling <code>triggerUpdateOfEverything()</code> on the controllers of those.
     * Each controller checks first if the time for its job has come by comparing present system
     * time with its internal counter (based on its variable which sets the job repetition interval).
     * <br><br>
     * The timer's interval is short and set in variable: <code>Main.UPDATE_INTERVAL_MS</code>.
     * The controllers' intervals can be longer and then their jobs will be triggered only on those
     * runs of this timer, on which their internal counters instruct to do so.
     */
    private void startUpdateTimerLoop() {

        final Handler updateHandler = new Handler();

        updateHandler.postDelayed(new Runnable() {


            // MAIN LOOP OF THE APPLICATION
            // *********************************************
            public void run() {
                try {
                    triggerUpdateOfEverything();
                } catch (Exception e) {
                    MyLog.e(LOG_TAG, "Unhandled exception in triggerUpdateOfEverything(): " + Util.exceptionToString(e));
                } finally {
                    updateHandler.postDelayed(this, Config.UPDATE_INTERVAL_MS);
                }
            }
            // *********************************************


        }, Config.UPDATE_INTERVAL_MS);
    }

    //----------------------------------------------------------------------------------------------

    /**
     * Tries to send all pending requests, do all periodically repeated jobs and turn on all
     * switched off activities - by calling <code>update()</code> on the controllers of those.
     * Each controller checks first if the time for its job has come by comparing present system time
     * with its internal counter (based on its variable which sets the job repetition interval).
     * <br><br>
     * It is triggered by timer activated in <code>Main.init()</code>. The timer loops itself into
     * regular call to <code>Main.triggerUpdateOfEverything()</code> here. The timer's interval is set in variable:
     * <code>Main.UPDATE_INTERVAL_MS</code>.
     */
    private void triggerUpdateOfEverything() {

//        // The app must be granted all required permissions. Otherwise its operation is useless.
//        if (!permissionsGranted)
//            return;

        // locationTracker may be stopped if the user has not accepted permissions.
        // If so - here it is started when the permissions are granted.
        // Starts tracker of the geographic position of the telephone - it will  record positions
        // if the user clicks "start tracking", until the user clicks "stop tracking"
        if (!locationTracker.isRunning())
            locationTracker.start();

        // GPS tracking and recording of subsequent positions is described in javadoc
        // for <code>LocationTracker</code>.
        if (locationTracker.isRunning())
            locationRecorder.update();

        // Checks if the period of tracking  to remain inactive has passed (period chosen by the user),
        // if yes - activates tracking.
        trackingAutoActivator.update();

        // Checks if we have server-access password; if not - requests a new one from the server.
        // First however checks if enough time passed from the last try.
        authenticationChecker.update();

        // If there are any packets waiting for sending in PersistentData - tries to send them all.
        // First however checks if enough time passed from the last try.
        sender.update();
    }

    //----------------------------------------------------------------------------------------------
    private void ensureGooglePlayServicesAvailable(Activity activity) {

        if (Util.isGooglePlayServicesAvailable())
            return;

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();

        googleApiAvailability.makeGooglePlayServicesAvailable(activity)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(Task<Void> task) {
                        if (task.isSuccessful())
                            tryInitEverythingWhichDependsOnGooglePlayServices();
                        else
                            Util.exit();
                    }
                });
    }

    //----------------------------------------------------------------------------------------------
    private void tryInitEverythingWhichDependsOnGooglePlayServices() {

        if (!Util.isGooglePlayServicesAvailable())
            return;

        // init firebase
        FirebaseMessaging.getInstance().subscribeToTopic("deliveries");
    }

    //----------------------------------------------------------------------------------------------
    private boolean checkPermissionsAccepted(Activity activity) {

        BaseActivity baseActivity = (BaseActivity) activity;

        // PERMISSIONS accepted
        // .............................................................
        // Set default values for permissions to enable checking them in other activities or when
        // user disables any
        if (Permissions.checkIfAllPermissionsAreGranted(activity)) {
            baseActivity.setReturnFromSettings(false);
            baseActivity.setReturnFromCallback(false);
            baseActivity.setDontAskAgainChecked(false);
            persistentData.setFirstTimeAskingPermissions(true);
            return true;
        }

        // FIRST RUN and not all PERMISSIONS accepted
        // .............................................................
        else if (persistentData.isFirsTimeAskingPermissions()) {
            persistentData.setFirstTimeAskingPermissions(false);
            Permissions.grantPermissions(activity, Permissions.getUngrantedPermissions(activity));
            return false;
        }

        // STILL not all PERMISSIONS accepted, asking for them is still allowed
        // .............................................................
//        if (baseActivity.isReturnFromCallback() && !baseActivity.isDontAskAgainChecked()) {
        else if (!baseActivity.isDontAskAgainChecked()) {
            dialogFragment = NotificationDialogFragment.newInstance(
                    getResources().getString(R.string.permissions_explanation_dialog_title),
                    getResources().getString(R.string.permissions_explanation_dialog_message),
                    getResources().getString(R.string.button_quit_smartloc),
                    getResources().getString(R.string.permissions_explanation_dialog_positive_button_text)
            );
            dialogFragment.setPositiveButtonListener(v -> {
                baseActivity.setReturnFromCallback(false);
                dialogFragment.dismiss();
                Permissions.grantPermissions(activity, Permissions.getUngrantedPermissions(activity));
            });
            dialogFragment.setNegativeButtonListener(v -> Util.exit());

            dialogFragment.setCancelable(false);
            dialogFragment.show(baseActivity.getSupportFragmentManager(), DIALOG_TAG);
            return false;
        }

        // STILL not all PERMISSIONS accepted but asking for them not possible now
        // .............................................................
//        if (baseActivity.isReturnFromCallback() && baseActivity.isDontAskAgainChecked()) {
        else {
            dialogFragment = NotificationDialogFragment.newInstance(
                    getResources().getString(R.string.disabled_permission_dialog_titile),
                    getResources().getString(R.string.disabled_permission_dialog_message),
                    getResources().getString(R.string.button_quit_smartloc),
                    getResources().getString(R.string.disabled_permission_positive_button_text)
            );
            dialogFragment.setPositiveButtonListener(v -> {
                baseActivity.setReturnFromSettings(true);
                dialogFragment.dismiss();
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", getPackageName(), null));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            });
            dialogFragment.setNegativeButtonListener(v -> Util.exit());

            dialogFragment.setCancelable(false);
            dialogFragment.show(baseActivity.getSupportFragmentManager(), DIALOG_TAG);
            return false;
        }
    }

    //----------------------------------------------------------------------------------------------
    private void askForPhoneNo(MainActivity activity) {
//        if (activity instanceof MainActivity) {
        phoneDialogFragment = new PhoneDialogFragment();
        phoneDialogFragment.setCancelable(false);
        //phoneDialogFragment.setRetainInstance(true);
        phoneDialogFragment.show(activity.getSupportFragmentManager(), "PHONE_DIALOG");
//    }
    }

    //----------------------------------------------------------------------------------------------
    private void showLastNetworkError(Activity activity) {
        LastNetworkRequestStatus lastNetworkRequestStatus = persistentData.getLastNetworkRequestStatus();

        if (lastNetworkRequestStatus != null && lastNetworkRequestStatus.getStatusCode() != HttpURLConnection.HTTP_OK) {

            int statusCode = lastNetworkRequestStatus.getStatusCode();

            // if it's HTTP_UNAUTHORIZED, then show the dialog only if the password we used
            // is the same we have now (it could change in the meantime)
//            boolean unauthorized = statusCode != HttpURLConnection.HTTP_UNAUTHORIZED;
            boolean unauthorized = (statusCode == HttpURLConnection.HTTP_UNAUTHORIZED);

            String persistentPassword = persistentData.getPassword();
            String lastUsedPassword = lastNetworkRequestStatus.getUsedPassword();
            boolean samePassword = Util.stringsSame(persistentPassword, lastUsedPassword);

            if (unauthorized || samePassword) {
                // set password to null because it's invalid
                persistentData.setPassword(null);
                NotificationDialogFragment networkErrorDialog = Util.createNetworkErrorDialog(
                        activity, statusCode, lastNetworkRequestStatus.getResponse());
                networkErrorDialog.setPositiveButtonListener(v -> networkErrorDialog.dismiss());
                networkErrorDialog.show(((BaseActivity) activity).getSupportFragmentManager(),
                        "NETWORK_ERROR_DIALOG");
            }
            persistentData.setLastNetworkRequestStatus(null); // Assume now everything will be =button_ok
        }
    }


    //GETTERS
    //==============================================================================================
    public static Main getInstance() {
        return instance;
    }

    public PersistentData getPersistentData() {
        return persistentData;
    }

    @NonNull
    public Scheduler getScheduler() {
        return scheduler;
    }

    @NonNull
    public Sender getSender() {
        return sender;
    }

    @NonNull
    public Receiver getReceiver() {
        return receiver;
    }

    public LocationTracker getLocationTracker() {
        return locationTracker;
    }

    @NonNull
    public GlobalJavascriptInterface getJavascriptInterface() {
        return javascriptInterface;
    }

    @NonNull
    public TrackingAutoActivator getTrackingAutoActivator() {
        return trackingAutoActivator;
    }


//    // SETTERS
//    //==============================================================================================
//    public void setPermissionsGranted(boolean permissionsGranted) {
//        this.permissionsGranted = permissionsGranted;
//    }
}
