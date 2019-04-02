package smartloc.truckPhone.activities;

import android.content.Intent;
import android.support.annotation.Nullable;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;

import smartloc.truckPhone.R;

import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.dialogs.NotificationDialogFragment;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public class RodoActivity extends FragmentActivity {

    private static final String DIALOG_TAG = "RODO_NOTIFICATION_TAG";
    private static final String LOG_TAG = "RODO_ACTIVITY";

    private CheckBox checkBox;
    private Button buttonOk;


    // ACTIVITY CALLBACKS
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(LOG_TAG, "ON_CREATE()");

        setContentView(R.layout.activity_rodo);

        checkBox = findViewById(R.id.rodo_check_box);
        buttonOk = findViewById(R.id.rodo_ok_button);

        // This flag ensures that activity cannot be cancelled
        setFinishOnTouchOutside(false);

        // Adding click listener to buttonOk
        buttonOk.setOnClickListener((v) -> {
            if (checkBox.isChecked()) {
                Log.d(LOG_TAG,"RODO checkbox is checked");
                sendResponse(true);
                RodoActivity.this.finish();
//                Main.getInstance().setWaitForInput(false);
            }
            else {
                Log.d(LOG_TAG, "RODO checkbox is not checked");
                NotificationDialogFragment dialogFragment = createNotificationDialog();
                dialogFragment.show(getSupportFragmentManager(), DIALOG_TAG);
            }
        });
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onStop() {
        super.onStop();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onBackPressed() {
        Log.d(LOG_TAG, "ON_BACK_PRESSED()");
    }



    // PRIVATE
    //==============================================================================================
    private NotificationDialogFragment createNotificationDialog() {

        NotificationDialogFragment fragment = NotificationDialogFragment.newInstance(
                getResources().getString(R.string.rodo_notification_title),
                getResources().getString(R.string.rodo_notification_message),
                getResources().getString(R.string.buton_back_to_rodo),
                getResources().getString(R.string.button_quit_smartloc)
        );

        fragment.setCancelable(false);

        fragment.setNegativeButtonListener((v) -> {
            Log.d(LOG_TAG, "RODO notification Back clicked");
            fragment.dismiss();
        });

        fragment.setPositiveButtonListener((v) -> {
            Log.d(LOG_TAG, "RODO notification Quit SmartLoc clicked");
            fragment.dismiss();
            sendResponse(false);
            RodoActivity.this.finish();
//            Util.exitWithLocationSave();
        });

        return fragment;
    }

    //----------------------------------------------------------------------------------------------
    private void sendResponse(boolean isRodoAccepted) {
        Intent intent = new Intent();
        intent.putExtra(Config.RODO_RESPONSE, isRodoAccepted);
        setResult(Config.RODO_AGREEMENT_REQUEST_CODE, intent);
    }
}
