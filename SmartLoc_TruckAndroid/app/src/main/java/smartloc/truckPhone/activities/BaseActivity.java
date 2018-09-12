package smartloc.truckPhone.activities;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;

import smartloc.truckPhone.dialogs.AskPermissionsDialog;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Permissions;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public abstract class BaseActivity
        extends AppCompatActivity
        implements ActivityCompat.OnRequestPermissionsResultCallback {

    //Working vars
    private static BaseActivity currentActivity;

    //Constants
    private static final String LOG_TAG = "BaseActivity";


    // AppCompatActivity
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutID());
        Main.getInstance().onActivityCreated(this);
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
        currentActivity = null;
    }


    // ActivityCompat.OnRequestPermissionsResultCallback
    //==============================================================================================
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String permissions[],
            @NonNull int[] grantResults) {

//        if (!Permissions.checkGrantResults(requestCode, permissions, grantResults)) {
        if (!Permissions.checkGrantResults(grantResults)) {
            AskPermissionsDialog.newInstance(this).show();
//            MyLog.i(LOG_TAG, "Required permissions not granted. Stopping everything.");
//            Util.exit();
        }
        else
            Main.getInstance().setPermissionsGranted(true);
    }


    // PROTECTED
    //==============================================================================================
    protected abstract int getLayoutID();


    // GETTERS
    //==============================================================================================
    public static BaseActivity getCurrentActivity() {
        return currentActivity;
    }
}
