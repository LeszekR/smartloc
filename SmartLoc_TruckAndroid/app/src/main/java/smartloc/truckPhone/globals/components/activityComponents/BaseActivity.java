package smartloc.truckPhone.globals.components.activityComponents;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgAskRodoActv;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.utils.Util;

import static smartloc.truckPhone.globals.configuration.StringConstants.PERMISSIONS_REQUEST_CODE;
import static smartloc.truckPhone.globals.configuration.StringConstants.RODO_AGREEMENT_REQUEST_CODE;
import static smartloc.truckPhone.globals.configuration.StringConstants.RODO_RESPONSE;


//==================================================================================================
public abstract class BaseActivity
        extends AppCompatActivity
        implements ActivityCompat.OnRequestPermissionsResultCallback {

    @Inject protected Config config;
    @Inject protected Main main;
    @Inject protected Util util;
    @Inject protected ReqsStorage reqsStorage;

    //Working vars
    @Nullable
    private static BaseActivity currentActivity;

    //Constants
    private static final String LOG_TAG = "BaseActivity";
    private static final String DIALOG_TAG = "notification_dialog";

    private boolean returnFromCallback = false;
    private boolean dontAskAgainChecked = false;
    private boolean returnFromSettings = false;


    // AppCompatActivity
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
//        ((Main)getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(getLayoutID());
        main.onActivityCreated(this, savedInstanceState);
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onStart() {
        super.onStart();
        main.onActivityStarted(this);
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onResume() {
        super.onResume();
        currentActivity = this;
        main.onActivityResumed(this);
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onPause() {
        super.onPause();
        main.onActivityPaused(this);
        currentActivity = null;
    }

    @Override
    protected void onStop() {
        super.onStop();
        main.onActivityStopped(this);
    }


    // ActivityCompat.OnRequestPermissionsResultCallback
    //==============================================================================================
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSIONS_REQUEST_CODE) {

            // if request for permissions has not been cancelled ...
            if (grantResults.length > 0) {

                // ... check if any permission was marked "Don't ask again"
                for (int i = 0; i < grantResults.length; i++) {
                    if (grantResults[i] == PackageManager.PERMISSION_DENIED) {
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
    // =============================================================================================
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RODO_AGREEMENT_REQUEST_CODE) {
            if (data != null) {
                boolean isRodoAccepted = data.getBooleanExtra(RODO_RESPONSE, false);
                reqsStorage.setRodoAccepted(isRodoAccepted);

                if (isRodoAccepted) {
                    Log.d(LOG_TAG, "Rodo zaakceptowane");
                } else {
                    Log.d(LOG_TAG, "Rodo niezaakceptowane");
//                    this.finish();
                    main.exitWithLocationSave(this);
//                    util.exitWithLocationSave(this);
                }
            }
        }
    }


    // PUBLIC
    //==============================================================================================
    public void startRodoActivity() {
        Intent intent = new Intent(this, DlgAskRodoActv.class);
        startActivityForResult(intent, RODO_AGREEMENT_REQUEST_CODE);
    }


    // PROTECTED
    //==============================================================================================
    protected abstract int getLayoutID();


    // GETTERS
    //==============================================================================================
    @Nullable
    public static BaseActivity getCurrentActivity() {
        return currentActivity;
    }


    //----------------------------------------------------------------------------------------------
    public void setDontAskAgainChecked(boolean value) {
        dontAskAgainChecked = value;
    }

    //----------------------------------------------------------------------------------------------
    public boolean isDontAskAgainChecked() {
        return dontAskAgainChecked;
    }


//    //----------------------------------------------------------------------------------------------
//    public void setReturnFromCallback(boolean returnFromCallback) {
//        this.returnFromCallback = returnFromCallback;
//    }
//    //----------------------------------------------------------------------------------------------
//    public boolean isReturnFromCallback() {
//        return returnFromCallback;
//    }
//
//
//    //----------------------------------------------------------------------------------------------
//    public void setReturnFromSettings(boolean value) {
//        returnFromSettings = value;
//    }
//    //----------------------------------------------------------------------------------------------
//    public boolean isReturnFromSettings() {
//        return returnFromSettings;
//    }
}
