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

//    @Nullable
//    @Getter
//    private static BaseActivity currentActivity;

    private boolean dontAskAgainChecked = false;

    // ABSTRACT
    // =============================================================================================
    protected abstract int getLayoutID();


    // AppCompatActivity
    //=====================================================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(getLayoutID());
        intent = getIntent();
    }

//    @Override
//    protected void onStart() {
//        super.onStart();
//    }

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

//        currentActivity = this;
        visibilityChecker.startVisibility(this);

        // Coming back to front from notification - we give priority to the notification action.
        // If any dialog did not make it to front from {@link Dialogs#dialogQueue} in time before
        // the app went to background - it is scraped here.
        if (!(intent == null || intent.getExtras() == null)) {
            MyLog.i(TAG, "=====>  showDialogCalledFromNotification");
            // We are opening from notification - scrap any dialog open while closing the app
            reqsStorage.setDialogId(null);
            showDialogCalledFromNotification();
        }

        // Coming back to front while waiting for app resume, what means that some problems-dialog
        // started OS screen which we need to wait for ansynchronously. So we do nothing until
        // we are waiting for the app to resume after the OS screen was dismissed
        else if (!info.isWaitForAppResume()) {
//            info.showRestoredOrNextDialog();
            MyLog.i(TAG, "=====>  showNextAppDialog");
            info.showNextAppDialog();
        }

        // ...some dialog has been scheduled while the app was in background (like {@link Reminders})
        // or some dialogs did not make it to front from {@link Dialogs#dialogQueue} in time before
        // the app went to background and now need to be shown as soon as the app comes back.
//        else if (appState.isComingFromBackground() && info.noDialogOnTop()) {
//        else if (reqsStorage.getDialogId() != null) {
//            MyLog.i(TAG, "=====>  showRestoredOrNextDialog");
//            DebugSettings.NO_PROBLEMS = false;
//            info.showRestoredOrNextDialog();
//        }
//
//        // none of the above - so we show the first dialog waiting in Dialogs.dialogQueue or none
//        // if the queue is empty
//        else {
//            MyLog.i(TAG, "=====>  showNextAppDialog");
//            info.showNextAppDialog();
//        }
    }

    @Override
    protected void onPause() {
        super.onPause();
//        currentActivity = null;
        visibilityChecker.stopVisibility(this);
    }

//    @Override
//    protected void onStop() {
//        super.onStop();
//    }

    // =============================================================================================
    private void showDialogCalledFromNotification() {
        if (isIntentAction(R.id.action_show_reminders))
            info.actionNotifShowReminders();

        else if (isIntentAction(R.id.action_turn_on_gps))
            // We ignore TRACKING_OFF here since it gets its own notification.
            trackingInfoAndTryStart(DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF);

        else if (isIntentAction(R.id.action_switch_to_gps))
            // See comment to preceding if-case
            trackingInfoAndTryStart(DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF);

        else if (isIntentAction(R.id.action_turn_on_tracking))
            trackingInfoAndTryStart(DIALOG_IF_HAS_PROBLEMS);

        else if (isIntentAction(R.id.action_turn_on_network))
            info.openPhoneSettingsToFix(EPhoneSettings.MOBILE_DATA);

        intent = null;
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

//        else if (requestCode == StringConstants.RODO_AGREEMENT_REQUEST_CODE) {
//            if (data != null) {
//                boolean isRodoAccepted = data.getBooleanExtra(StringConstants.RODO_RESPONSE, false);
//                reqsStorage.setRodoAccepted(isRodoAccepted);
//
//                if (isRodoAccepted) {
//                    MyLog.d(TAG, "Rodo zaakceptowane");
//                } else {
//                    MyLog.d(TAG, "Rodo niezaakceptowane");
//                    exitDoor.exitWithLocationSave();
//                }
//            }
//        }
    }
//
//    // GETTERS
//    //=====================================================================================================================
//    public void setDontAskAgainChecked(boolean value) {
//        dontAskAgainChecked = value;
//    }
//
//    public boolean isDontAskAgainChecked() {
//        return dontAskAgainChecked;
//    }
}
