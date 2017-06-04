package smartloc.driver.activities;

import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.iid.FirebaseInstanceId;

import java.util.HashSet;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.communication.Packet;
import smartloc.driver.order.Order;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.tracking.LocationSender;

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
