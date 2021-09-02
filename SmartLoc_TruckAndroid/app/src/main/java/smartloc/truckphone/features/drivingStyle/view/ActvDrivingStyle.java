package smartloc.truckphone.features.drivingStyle.view;

import android.os.Bundle;

import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.R;
import smartloc.truckphone.utils.debugTools.MyLog;

//import smartloc.truckphone.R;


public class ActvDrivingStyle extends BaseActivity {

    // TODO 9: introduce with ViewModel here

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
