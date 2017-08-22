package smartloc.driver.activities;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import java.util.Locale;

import smartloc.driver.DebugSettings;
import smartloc.driver.LanguageCodes;
import smartloc.driver.Main;
import smartloc.driver.Permissions;
import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.dialogs.ConfirmExitDialog;
import smartloc.driver.dialogs.NetworkErrorDialog;
import smartloc.driver.dialogs.PhoneNumberDialog;
import smartloc.driver.dialogs.TurnOnTrackingTimeDialog;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.tracking.LocationSender;
import smartloc.driver.tracking.TrackingUtility;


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

        Log.v(LOG_TAG, "MainActivity created.");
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
        final Button trackingButton = (Button) findViewById(R.id.button_tracking);

        if (Main.getInstance().getPersistentData().trackingEnabled()) {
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
    private void toggleTracking() {
        PersistentData data = Main.getInstance().getPersistentData();

        if (data.trackingEnabled()) {
            LocationSender.sendCurrentLocationNow(); // send current position while we still can, TODO: this should be a special message
            TrackingUtility.stopTracking();

            Dialog dialog = TurnOnTrackingTimeDialog.newInstance(this);
            dialog.show();
        }
        else {
            TrackingUtility.startTracking();
            Main.getInstance().getTrackingAutoActivator().disable();
            Util.askToTurnOnGpsIfShould(this);
        }
    }


    //----------------------------------------------------------------------------------------------
    private void initLayout() {
        addDebugButton();
        updateTrackingButton();
    }


    //----------------------------------------------------------------------------------------------
    private void addDebugButton() {
        if (!DebugSettings.ADD_DEBUG_BUTTON)
            return;

        final MainActivity activity = this;

        Button button = (Button) findViewById(R.id.button_exit);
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
