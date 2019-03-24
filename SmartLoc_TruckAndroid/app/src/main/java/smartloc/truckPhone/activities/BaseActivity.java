package smartloc.truckPhone.activities;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.utils.Permissions;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.DebugSettings;


//==================================================================================================
public abstract class BaseActivity
        extends AppCompatActivity
        implements ActivityCompat.OnRequestPermissionsResultCallback {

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
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(getLayoutID());
        Main.getInstance().onActivityCreated(this);
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onStart() {
        super.onStart();
        Main.getInstance().onActivityStarted(this);
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onResume() {
        super.onResume();
        currentActivity = this;
        Main.getInstance().onActivityResumed(this);
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onPause() {
        super.onPause();
        Main.getInstance().onActivityPaused(this);
        currentActivity = null;
    }


    // ActivityCompat.OnRequestPermissionsResultCallback
    //==============================================================================================
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == Config.PERMISSIONS_REQUEST_CODE) {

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
            Main.getInstance().setWaitForPermissions(false);
        }


//        List<String> nonGrantedPermissions = new ArrayList<>();
//
//        if (requestCode == Config.PERMISSIONS_REQUEST_CODE) {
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


    // Activity.onActivityResult
    // =============================================================================================
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == Config.RODO_AGREEMENT_REQUEST_CODE) {
            if (data != null) {
                boolean isRodoAccepted = data.getBooleanExtra(Config.RODO_RESPONSE, false);
                Main.getInstance().getPersistentData().setRodoAccepted(isRodoAccepted);

                if (isRodoAccepted) {
                    Log.d(LOG_TAG, "Rodo zaakceptowane");
//                    Main.getInstance().getPersistentData().setRodoAccepted(true);
//                    DebugSettings.doDebugLateInit();
                } else {
                    Log.d(LOG_TAG, "Rodo niezaakceptowane");
//                    Main.getInstance().getPersistentData().setRodoAccepted(false);
//                    this.finish();
                    Util.exit(this);
                }
            }
        }
    }


    // PUBLIC
    //==============================================================================================
    public void startRodoActivity() {
        Intent intent = new Intent(this, RodoActivity.class);
        startActivityForResult(intent, Config.RODO_AGREEMENT_REQUEST_CODE);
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
    public void setReturnFromCallback(boolean returnFromCallback) {
        this.returnFromCallback = returnFromCallback;
    }
//    //----------------------------------------------------------------------------------------------
//    public boolean isReturnFromCallback() {
//        return returnFromCallback;
//    }


    //----------------------------------------------------------------------------------------------
    public void setReturnFromSettings(boolean value) {
        returnFromSettings = value;
    }

    //----------------------------------------------------------------------------------------------
    public boolean isReturnFromSettings() {
        return returnFromSettings;
    }


    //----------------------------------------------------------------------------------------------
    public void setDontAskAgainChecked(boolean value) {
        dontAskAgainChecked = value;
    }

    //----------------------------------------------------------------------------------------------
    public boolean isDontAskAgainChecked() {
        return dontAskAgainChecked;
    }
}
