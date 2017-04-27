package smartloc.driver.activities;

import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.tracking.LocationSender;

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
        LocationSender.sendLocation(getApplicationContext());
    }

    public void buttonSendFakeRouteOnClick(View view) {
        // TODO
    }

    public void buttonRemoveAllMessagesOnClick(View view) {
        PersistentData data = Main.getInstance().getPersistentData();

        Set<TextMessage> messages = data.getTextMessages();
        messages.clear();
        data.setTextMessages(messages);
    }
}
