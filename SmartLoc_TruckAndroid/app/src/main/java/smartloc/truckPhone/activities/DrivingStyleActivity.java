package smartloc.truckPhone.activities;

import android.os.Bundle;
import android.util.Log;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.MyLog;


public class DrivingStyleActivity extends BaseActivity {
    //Constants
    private static final String LOG_TAG = "DrivingStyleActivity";

    @Override
    protected int getLayoutID() {
        return R.layout.activity_driving_style;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MyLog.v(LOG_TAG, "DrivingStyleActivity created.");
    }
}
