package smartloc.driver.activities;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;

import smartloc.driver.R;

public class MessagesActivity extends AppCompatActivity {
    //Constants
    private static final String LOG_TAG = "MessagesActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        Log.v(LOG_TAG, "MessagesActivity created.");
    }
}
