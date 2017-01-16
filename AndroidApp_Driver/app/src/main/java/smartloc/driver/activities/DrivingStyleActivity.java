package smartloc.driver.activities;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;

import smartloc.driver.R;

public class DrivingStyleActivity extends AppCompatActivity {
    //Constants
    private static final String LogTag = "DrivingStyleActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driving_style);

        Log.v(LogTag, "DrivingStyleActivity created.");
    }
}
