package smartloc.truckPhone.main;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import smartloc.truckPhone.activityComponents.BaseActivity;
import smartloc.truckPhone.orders.ActvOrdersAll;
import smartloc.truckPhone.utils.debugTools.ActvDebug;
import smartloc.truckPhone.drivingStyle.DrivingStyleActivity;
import smartloc.truckPhone.dialogs.NotificationDialogFragment;
import smartloc.truckPhone.dialogs.TrackingTimeDialogFragment;
import smartloc.truckPhone.messages.ActvMessageQuick;
import smartloc.truckPhone.messages.TextMessageUIUtility;
import smartloc.truckPhone.orders.ActvOrderCurrent;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.LanguageCodes;
import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;

import smartloc.truckPhone.tracking.TrackingOnOff;


//==================================================================================================
public class MainActivity extends BaseActivity {

    //Constants
    private static final String LOG_TAG = "MainActivity";
    private static final String EXIT_DIALOG_TAG = "EXIT_DIALOG";
    private static final String TRACKING_DIALOG_TAG = "tracking_time_dialog_fragment";
    private static final String DIALOG_TURN_TRACKING_ON_TAG = "dialog_turn_tracking_on";
    private TrackingTimeDialogFragment trackingDialogFragment;

    @Override
    protected int getLayoutID() {
        return R.layout.activity_main;
    }


    // ACTIVITY LIFE CYCLE
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addDebugButton();
        MyLog.v(LOG_TAG, "MainActivity created.");
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onStart() {
        super.onStart();
        updateTrackingButton();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onPause() {
        if (trackingDialogFragment != null) {
            trackingDialogFragment.dismiss();
            trackingDialogFragment = null;
        }
        super.onPause();
    }


    // LANGUAGE BUTTONS ONCLICK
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


    // MAIN BUTTONS ONCLICK
    //==============================================================================================
    public void buttonCurrentOrderOnClick(View view) {
        startActivity(new Intent(this, ActvOrderCurrent.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonAllOrdersOnClick(View view) {
        startActivity(new Intent(this, ActvOrdersAll.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonMessagesOnClick(View view) {
        TextMessageUIUtility.tryStartTextMessagesActivity(this);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonQuickMessagesOnClick(View view) {
        startActivity(new Intent(this, ActvMessageQuick.class));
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

        NotificationDialogFragment exitDialog = NotificationDialogFragment.newInstance(
                getResources().getString(R.string.dialog_really_quit_title),
                getResources().getString(R.string.dialog_really_quit),
                getResources().getString(R.string.button_back),
                getResources().getString(R.string.button_quit_smartloc)
        );

        exitDialog.setCancelable(false);

        exitDialog.setNegativeButtonListener(v -> exitDialog.dismiss());

        exitDialog.setPositiveButtonListener(v -> {
//            LocationReadSave.saveCurrentLocation();
//            this.finish();
            Util.exitWithLocationSave(this);
        });

        exitDialog.show(getSupportFragmentManager(), EXIT_DIALOG_TAG);
    }


    // PUBLIC
    //==============================================================================================
    public void updateTrackingButton() {
        final Button trackingButton = findViewById(R.id.button_tracking);

        if (Main.getInstance().getStorage().isTrackingEnabled()) {
            trackingButton.setText(R.string.button_tracking_disable);
            trackingButton.getBackground().setColorFilter(Color.argb(255, 220, 255, 220), PorterDuff.Mode.MULTIPLY);
        } else {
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
        updateTrackingButton();
    }

    //----------------------------------------------------------------------------------------------
    private void toggleTracking() {
        if (Main.getInstance().getStorage().isTrackingEnabled()) {
            trackingDialogFragment = new TrackingTimeDialogFragment();
            trackingDialogFragment.setCancelable(false);
            trackingDialogFragment.setActivity(this);
            trackingDialogFragment.setRetainInstance(true);
            trackingDialogFragment.show(getSupportFragmentManager(), TRACKING_DIALOG_TAG);
        }
        else {
            NotificationDialogFragment msgBox = NotificationDialogFragment.newInstance(
                    getResources().getString(R.string.dialog_tracking_on_title),
                    getResources().getString(R.string.dialog_tracking_on_prompt),
                    getResources().getString(R.string.button_no),
                    getResources().getString(R.string.button_yes));
            msgBox.setPositiveButtonListener(v -> {
                        Main.getInstance().getTrackingAutoActivator().disable();
                        TrackingOnOff.enableTracking();
                        msgBox.dismiss();
                    }
            );
            msgBox.setNegativeButtonListener(v -> msgBox.dismiss());
            msgBox.show(getSupportFragmentManager(), DIALOG_TURN_TRACKING_ON_TAG);
        }
    }

    //----------------------------------------------------------------------------------------------
    private void addDebugButton() {
        if (!DebugSettings.ADD_DEBUG_BUTTON)
            return;

        final MainActivity activity = this;

        Button button = findViewById(R.id.button_exit);
        button.setOnLongClickListener(
                new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View view) {
                        startActivity(new Intent(activity, ActvDebug.class));
                        return false;
                    }
                }
        );
    }
}
