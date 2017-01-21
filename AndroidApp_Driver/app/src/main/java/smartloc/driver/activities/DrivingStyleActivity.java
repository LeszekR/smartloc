package smartloc.driver.activities;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import smartloc.driver.R;

public class DrivingStyleActivity extends AppCompatActivity {
    //Constants
    private static final String LOG_TAG = "DrivingStyleActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driving_style);

        Log.v(LOG_TAG, "DrivingStyleActivity created.");
    }

    public void buttonSendCurrentPositionOnClick(View view) {
        // TODO
    }

    public void buttonSendFakeRouteOnClick(View view) {
        // TODO
    }
}
