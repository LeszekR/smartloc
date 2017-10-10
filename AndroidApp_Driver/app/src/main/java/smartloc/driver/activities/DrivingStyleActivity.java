package smartloc.driver.activities;

import android.os.Bundle;
import android.util.Log;

import smartloc.driver.R;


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

        Log.v(LOG_TAG, "DrivingStyleActivity created.");
    }
}
