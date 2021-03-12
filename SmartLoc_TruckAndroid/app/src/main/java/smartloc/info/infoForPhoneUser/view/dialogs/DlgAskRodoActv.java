package smartloc.info.infoForPhoneUser.view.dialogs;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;

import javax.inject.Inject;

import androidx.fragment.app.FragmentActivity;
import smartloc.globals.configuration.Config;
import smartloc.globals.configuration.StringConstants;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;


public class DlgAskRodoActv extends FragmentActivity {

    private static final String DIALOG_TAG = "RODO_NOTIFICATION_TAG";
    private static final String LOG_TAG = "RODO_ACTIVITY";

    private CheckBox checkBox;
    private Button buttonOk;

    @Inject protected Config config;
    @Inject protected AppState appState;
    @Inject protected Dialogs dialogs;


    // ACTIVITY CALLBACKS
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main)getApplicationContext()).appGraph.inject(this);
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
                DlgAskRodoActv.this.finish();
//                Main.getInstance().setWaitForInput(false);
            }
            else {
                Log.d(LOG_TAG, "RODO checkbox is not checked");
//                DialogFragFactory dialogFragment = createNotificationDialog();
//                dialogFragment.show(getSupportFragmentManager(), DIALOG_TAG);
                dialogs.askRodo(appState.hasPhoneNo());
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    public void onBackPressed() {
        Log.d(LOG_TAG, "ON_BACK_PRESSED()");
    }



    // PRIVATE
    //==============================================================================================
//    private DialogFragFactory createNotificationDialog() {
//
//        DialogFragFactory fragment = dialogFragm.newInstance(
//                getResources().getString(R.string.rodo_notification_message),
//                getResources().getString(R.string.buton_back_to_rodo),
//                getResources().getString(R.string.button_quit_smartloc)
//        );
//
////        fragment.setCancelable(false);
////        fragment.setNegativeButtonListener((v) -> {
////            Log.d(LOG_TAG, "RODO notification Back clicked");
////            fragment.dismiss();
////        });
//
//        fragment.setPositiveButtonListener((v) -> {
//            Log.d(LOG_TAG, "RODO notification Quit SmartLoc clicked");
//            fragment.dismiss();
//            sendResponse(false);
//            DlgAskRodoActv.this.finish();
////            Util.exitWithLocationSave();
//        });
//
//        return fragment;
//    }

    private void sendResponse(boolean isRodoAccepted) {
        Intent intent = new Intent();
        intent.putExtra(StringConstants.RODO_RESPONSE, isRodoAccepted);
        setResult(StringConstants.RODO_AGREEMENT_REQUEST_CODE, intent);
    }
}
