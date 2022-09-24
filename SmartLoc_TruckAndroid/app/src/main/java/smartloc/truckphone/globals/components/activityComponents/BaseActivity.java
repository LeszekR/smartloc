package smartloc.truckphone.globals.components.activityComponents;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import lombok.Getter;
import smartloc.truckphone.R;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.configuration.StringConstants;
import smartloc.truckphone.globals.utils.EPhoneSettings;
import smartloc.truckphone.globals.utils.ExitDoor;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.VisibilityChecker;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.testTools.DebugSettings;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog.REQUEST_CODE_ASK_GPS;


public abstract class BaseActivity
        extends AppCompatActivity
        implements ActivityCompat.OnRequestPermissionsResultCallback {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    @Inject protected Config config;
    @Inject protected AppState appState;
    @Inject protected Main main;
    @Inject protected ExitDoor exitDoor;
    @Inject protected Util util;
    @Inject protected Info info;
    @Inject protected VisibilityChecker visibilityChecker;
    @Inject protected LocActivator locActivator;
    @Inject protected GoogleGpsOnDialog googleGpsOnDialog;
    @Inject protected ReqsStorage reqsStorage;

    private Intent intent;

    @Nullable @Getter
    private static BaseActivity currentActivity;

    //Constants
    private static final String LOG_TAG = "BaseActivity";

    private boolean dontAskAgainChecked = false;


    // AppCompatActivity
    //=====================================================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(getLayoutID());
//        main.onActivityCreated(this, savedInstanceState);
        intent = getIntent();
    }

    @Override
    protected void onStart() {
        super.onStart();
//        main.onActivityStarted(this);
    }

    /**
     * When it is called:
     * <br>
     * https://developer.android.com/guide/components/activities/tasks-and-back-stack#IntentFlagsForTasks
     */
    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        MyLog.i(TAG, "=====>  onNewIntent");
        this.intent = intent;
    }

    @Override
    protected void onResume() {
        super.onResume();

        // TODO 1: replace currentActivity with visibilityChecker.activity wherever currentActivity
        //  is called - for now we leave this legacy solution
        currentActivity = this;
        visibilityChecker.startVisibility(this);

        /* Triggers showing all pending dialogs on coming back from background.
         * This may be necessary if some dialogs have been scheduled while the app was in background
         * (like {@link Reminders}) or some dialogs did not make it to front from
         * {@link Dialogs#dialogQueue} in time before the app went to background and now need to
         * be shown as soon as the app comes back.
         */
        if (appState.isComingFromBackground() && info.noDialogOnTop()) {
            DebugSettings.NO_PROBLEMS = false;
            info.showRestoredDialog();
        }

        MyLog.i(TAG, "=====>  runNotificationAction");
        boolean shouldShowNextAppDialog = runNotificationAction();

        // Here we show next dialog from Dialogs.dialogQueue if it is halted because Info has called
        // a screen from outside of the app, thus making us wait asynchronously for our app to come
        // back to front.
        if (shouldShowNextAppDialog)
            info.showNextAppDialog();
    }

    @Override
    protected void onPause() {
        super.onPause();
        currentActivity = null;
        visibilityChecker.stopVisibility(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
//        main.onActivityStopped(this);
    }


    // ActivityCompat.OnRequestPermissionsResultCallback
    //=====================================================================================================================
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == StringConstants.PERMISSIONS_REQUEST_CODE) {

            // if request for permissions has not been cancelled ...
            if (grantResults.length > 0) {

                // ... check if any permission was marked "Don't ask again"
                for (int i = 0; i < grantResults.length; i++) {
                    if (grantResults[i] == PackageManager.PERMISSION_DENIED) {
                        // TODO 9: replace with appState.isDontAskAgain(activity, permission)
                        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permissions[i]))
                            dontAskAgainChecked = false;
                        else {
                            dontAskAgainChecked = true;
                            break;
                        }
                    }
                }
            }

            // Release lock preventing opening more than one permissions dialog in Main.checkPermissions(..)
//            main.setWaitForPermissions(false);
        }


//        List<String> nonGrantedPermissions = new ArrayList<>();
//
//        if (requestCode == config.PERMISSIONS_REQUEST_CODE) {
//
//            // Get permission grant results
//            for (int i = 0; i < grantResults.length; i++) {
//
//                // Add only permissions that are not granted
//                if (grantResults[i] == PackageManager.PERMISSION_DENIED)
//                    nonGrantedPermissions.add(permissions[i]);
//            }
//
//            // Check if all permissions are granted
//            if (!nonGrantedPermissions.isEmpty()) {
//                for (String permission : nonGrantedPermissions) {
//                    if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
//                        dontAskAgainChecked = false;
//                        returnFromCallback = true;
//                    }
//                    else {
//                        dontAskAgainChecked = true;
//                        returnFromCallback = true;
//                        break;
//                    }
//                }
//            }
//        }
    }


    // ON ACTIVITY RESULT
    // =====================================================================================================================
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Part of solution showing "enable GPS" Google dialog to the user
        if (requestCode == REQUEST_CODE_ASK_GPS)
            googleGpsOnDialog.onGpsRequestResult(this, resultCode);

            // TODO 1: replace with new solution - observe exitWithLocationSave etc
        else if (requestCode == StringConstants.RODO_AGREEMENT_REQUEST_CODE) {
            if (data != null) {
                boolean isRodoAccepted = data.getBooleanExtra(StringConstants.RODO_RESPONSE, false);
                reqsStorage.setRodoAccepted(isRodoAccepted);

                if (isRodoAccepted) {
                    MyLog.d(LOG_TAG, "Rodo zaakceptowane");
                } else {
                    MyLog.d(LOG_TAG, "Rodo niezaakceptowane");
                    exitDoor.exitWithLocationSave();
                }
            }
        }
    }

    private boolean runNotificationAction() {
        if (intent == null || intent.getExtras() == null) {
            MyLog.v(LOG_TAG,
                    "....>> runNotificationAction(): intent = " + (intent == null ? "NULL" : "NOT NULL")
                            + (intent == null ? "" : ", getExtras() = NULL"));
            return true;
        }

        boolean showNextAppDialog = false;

        if (isIntentAction(R.id.action_show_reminders))
            info.actionNotifShowReminders();

            // We ignore TRACKING_OFF here since it gets its own notification.
        else if (isIntentAction(R.id.action_turn_on_gps))
            trackingInfoAndTryStart(DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF);

            // See comment to preceding if-case
        else if (isIntentAction(R.id.action_switch_to_gps))
            trackingInfoAndTryStart(DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF);

        else if (isIntentAction(R.id.action_turn_on_tracking))
            trackingInfoAndTryStart(DIALOG_IF_HAS_PROBLEMS);

        else if (isIntentAction(R.id.action_turn_on_network))
            info.openPhoneSettingsToFix(EPhoneSettings.MOBILE_DATA);

        else
            showNextAppDialog = true;

        intent = null;
        return showNextAppDialog;
    }

    private void trackingInfoAndTryStart(EShowAskTracking eShowAskTracking) {
        // We memorize if GoogleGpsDialog will show in a moment. The dialog will call
        // LocActivator.tryStartStopLocTracker() asynchronously on receiving user decision
        final boolean willStartTrackingAsynchronously = info.shouldShowGoogleGpsDialog();

//        // stop ActvMain updating UI because we're just calling it here
//        ActvMain.skipUpdateUi++;
        MyLog.i(TAG, "=====>  trackingInfoAndTryStart");

        // Info will check for itself whether it should show GoogleGpsDialog and will act accordingly
        info.askGpsAndProblemsFix(
                R.string.dialog_enable_tracking_from_notification_or_server_command,
                R.string.dialog_enable_tracking_now_fixed,
                eShowAskTracking);

        // App is visible and GPS is on - we need to call tryStartStopLocTracker synchronously here
        if (!willStartTrackingAsynchronously)
            locActivator.tryStartStopLocTracker(appState.checkForLocatingNow());
    }

    private boolean isIntentAction(int actionId) {
        return intent.getIntExtra(String.valueOf(actionId), -1) > 0;
    }


    // PROTECTED
    //=====================================================================================================================
    protected abstract int getLayoutID();


    // GETTERS
    //=====================================================================================================================
//    @Nullable
//    public static BaseActivity getCurrentActivity() {
//        return currentActivity;
//    }
//
//
//    public void setDontAskAgainChecked(boolean value) {
//        dontAskAgainChecked = value;
//    }
//
//    public boolean isDontAskAgainChecked() {
//        return dontAskAgainChecked;
//    }
}
