package smartloc.driver.activities;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;

import smartloc.driver.main.Main;
import smartloc.driver.utils.MyLog;
import smartloc.driver.utils.Permissions;
import smartloc.driver.utils.Util;


//==================================================================================================
public abstract class BaseActivity
        extends AppCompatActivity
        implements ActivityCompat.OnRequestPermissionsResultCallback {

    //Working vars
    private static BaseActivity currentActivity;

    //Constants
    private static final String LOG_TAG = "BaseActivity";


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

    //----------------------------------------------------------------------------------------------
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String permissions[], @NonNull int[] grantResults) {
        if (!Permissions.onRequestPermissionsResult(requestCode, permissions, grantResults)) {
            MyLog.i(LOG_TAG, "Required permissions not granted. Stopping everything.");
            Util.exit();
        }
    }


    //----------------------------------------------------------------------------------------------
    protected abstract int getLayoutID();


    //Getters
    //==============================================================================================
    public static BaseActivity getCurrentActivity() {
        return currentActivity;
    }
}
