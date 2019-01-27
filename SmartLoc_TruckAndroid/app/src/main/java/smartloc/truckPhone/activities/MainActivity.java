package smartloc.truckPhone.activities;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.textMessages.TextMessageUIUtility;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.LanguageCodes;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.dialogs.ConfirmExitDialog;
import smartloc.truckPhone.dialogs.TurnOnTrackingTimeDialog;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.tracking.LocationReadSave;
import smartloc.truckPhone.tracking.TrackingOnOff;


//==================================================================================================
public class MainActivity extends BaseActivity {

    //Constants
    private static final String LOG_TAG = "MainActivity";

    @Override
    protected int getLayoutID() {
        return R.layout.activity_main;
    }


    // PUBLIC
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initLayout();

        MyLog.v(LOG_TAG, "MainActivity created.");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == Config.RODO_AGREEMENT_REQUEST_CODE) {
            if (data != null) {
                boolean flag = data.getBooleanExtra(Config.RODO_RESPONSE, false);

                if (flag) {
                    Log.d(LOG_TAG, "Rodo zaakceptowane");
                    Main.getInstance().getPersistentData().setRodoAccepted(flag);
                }
                else {
                    Log.d(LOG_TAG, "Rodo niezaakceptowane");
                    Main.getInstance().getPersistentData().setRodoAccepted(flag);
                    this.finish();
                    Util.exit();
                }
            }
        }
    }

    public void startRodoActivity() {
        Intent intent = new Intent(this, RodoActivity.class);
        startActivityForResult(intent, Config.RODO_AGREEMENT_REQUEST_CODE);
    }


    // BUTTONS ONCLICK
    //==============================================================================================
    public void buttonPLOnClick(View view) {
        setLocale(LanguageCodes.POLISH);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonEnOnClick(View view) {
        setLocale(LanguageCodes.ENGLISH);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonFrOnClick(View view) {
        setLocale(LanguageCodes.FRENCH);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonDeOnClick(View view) {
        setLocale(LanguageCodes.GERMAN);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonCurrentOrderOnClick(View view) {
        startActivity(new Intent(this, CurrentOrderActivity.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonAllOrdersOnClick(View view) {
        startActivity(new Intent(this, AllOrdersActivity.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonMessagesOnClick(View view) {
        TextMessageUIUtility.tryStartTextMessagesActivity(this);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonQuickMessagesOnClick(View view) {
        startActivity(new Intent(this, QuickMessagesActivity.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonDrivingStyleOnClick(View view) {
        startActivity(new Intent(this, DrivingStyleActivity.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonTrackingOnClick(View view) {
        toggleTracking();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonExitOnClick(View view) {
        AlertDialog confirm = ConfirmExitDialog.newInstance(this);
        confirm.show();
    }

    //----------------------------------------------------------------------------------------------
    public void updateTrackingButton() {
        final Button trackingButton = findViewById(R.id.button_tracking);

        if (Main.getInstance().getPersistentData().isTrackingEnabled()) {
            trackingButton.setText(R.string.button_tracking_disable);
            trackingButton.getBackground().setColorFilter(Color.argb(255, 220, 255, 220), PorterDuff.Mode.MULTIPLY);
        }
        else {
            trackingButton.setText(R.string.button_tracking_enable);
            trackingButton.getBackground().setColorFilter(Color.argb(255, 255, 220, 220), PorterDuff.Mode.MULTIPLY);
        }
    }


    // PRIVATE
    //==============================================================================================
    private void setLocale(String lang) {
        if (Util.getLocale().equals(lang))
            return;

        Util.setLocale(lang);
        Util.refreshActivity(this, R.id.main_content, R.layout.activity_main);
        initLayout();
    }

    //----------------------------------------------------------------------------------------------
    private void initLayout() {
        addDebugButton();
        updateTrackingButton();
    }

    //----------------------------------------------------------------------------------------------
    private void toggleTracking() {
        PersistentData data = Main.getInstance().getPersistentData();

        if (data.isTrackingEnabled()) {
            LocationReadSave.saveCurrentLocation(); // send current position while we still can, TODO: this should be a special message
            TrackingOnOff.stopTracking();

            Dialog dialog = TurnOnTrackingTimeDialog.newInstance(this);
            dialog.show();
        }
        else {
            TrackingOnOff.startTracking();
            Main.getInstance().getTrackingAutoActivator().disable();
            Util.askToTurnOnGpsIfShould(this);
        }
    }

    //----------------------------------------------------------------------------------------------
    private void addDebugButton() {
        if (!DebugSettings.ADD_DEBUG_BUTTON)
            return;

        final MainActivity activity = this;

        Button button = findViewById(R.id.button_exit);
        button.setOnLongClickListener(new View.OnLongClickListener() {

                                          @Override
                                          public boolean onLongClick(View view) {
                                              startActivity(new Intent(activity, DebugActivity.class));
                                              return false;
                                          }
                                      }
        );
    }
}
