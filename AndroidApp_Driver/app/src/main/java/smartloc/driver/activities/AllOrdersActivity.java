package smartloc.driver.activities;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;

import smartloc.driver.Main;
import smartloc.driver.R;

public class AllOrdersActivity extends AppCompatActivity {
    //Constants
    private static final String LOG_TAG = "AllOrdersActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_orders);

        Log.v(LOG_TAG, "AllOrdersActivity created.");

        // TEST:
        Main.getInstance().getProtocols().sendPosition(0f, 0f);
    }
}
