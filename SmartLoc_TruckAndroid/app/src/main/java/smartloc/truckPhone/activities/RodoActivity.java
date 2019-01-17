package smartloc.truckPhone.activities;

import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;

import smartloc.truckPhone.R;


public class RodoActivity extends FragmentActivity {

    private static final String DIALOG_TAG = "RODO_NOTIFICATION_TAG";
    private static final String LOG_TAG = "RODO_ACTIVITY";

    private CheckBox checkBox;
    private Button button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(LOG_TAG, "ON_CREATE()");

        setContentView(R.layout.activity_rodo);

        checkBox = findViewById(R.id.rodo_check_box);
        button = findViewById(R.id.rodo_ok_button);

        // This flag ensures that activity cannot be cancelled
        setFinishOnTouchOutside(false);

        // Adding click listener to button
        button.setOnClickListener((v) -> {

            if (checkBox.isChecked()) {
                Log.d(LOG_TAG, "Checkbox is checked");
                // TODO Implementing positive response
                
                RodoActivity.this.finish();
            }
            else {
                Log.d(LOG_TAG, "Checkbox is not checked");
                // TODO Show notification dialog
            }
        });
    }

    @Override
    public void onBackPressed() {
        Log.d(LOG_TAG, "ON_BACK_PRESSED()");
    }
}
