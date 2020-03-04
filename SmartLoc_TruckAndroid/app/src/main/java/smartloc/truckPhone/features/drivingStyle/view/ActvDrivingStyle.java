package smartloc.truckPhone.features.drivingStyle.view;

import android.os.Bundle;

import smartloc.truckPhone.R;
import smartloc.truckPhone.globals.components.activityComponents.BaseActivity;
import smartloc.truckPhone.utils.debugTools.MyLog;


public class ActvDrivingStyle extends BaseActivity {
    //Constants
    private static final String LOG_TAG = "ActvDrivingStyle";

    @Override
    protected int getLayoutID() {
        return R.layout.activity_driving_style;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MyLog.v(LOG_TAG, "ActvDrivingStyle created.");
    }
}
