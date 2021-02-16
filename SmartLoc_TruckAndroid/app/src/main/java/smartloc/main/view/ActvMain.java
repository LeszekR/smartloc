package smartloc.main.view;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import javax.inject.Inject;

import smartloc.features.drivingStyle.view.ActvDrivingStyle;
import smartloc.features.messages.controller.MessageUIUtility;
import smartloc.features.messages.view.ActvMessagesQuick;
import smartloc.features.orders.view.ActvOrderCurrent;
import smartloc.features.orders.view.ActvOrdersAll;
import smartloc.features.tracking.controller.LocActivator;
import smartloc.features.tracking.controller.TrackingAutoActivator;
import smartloc.main.controller.main.AppState;
import smartloc.truckPhone.R;
import smartloc.globals.components.activityComponents.BaseActivity;
import smartloc.info.infoForPhoneUser.view.dialogs.DlgLocTrackerStartFrag;
import smartloc.info.infoForPhoneUser.view.dialogs.DlgNotificationFragment;
import smartloc.main.controller.language.LanguageCodes;
import smartloc.main.controller.main.Main;
import smartloc.globals.utils.Util;
import smartloc.utils.debugTools.ActvDebug;
import smartloc.utils.debugTools.DebugSettings;
import smartloc.utils.debugTools.MyLog;


public class ActvMain extends BaseActivity {

    //Constants
    private static final String LOG_TAG = "ActvMain";
    private static final String EXIT_DIALOG_TAG = "EXIT_DIALOG";
    private static final String TRACKING_DIALOG_TAG = "tracking_time_dialog_fragment";
    private static final String DIALOG_TURN_TRACKING_ON_TAG = "dialog_turn_tracking_on";
    private DlgLocTrackerStartFrag trackingDialogFragment;

    @Override
    protected int getLayoutID() {
        return R.layout.activity_main;
    }

    @Inject
    AppState appState;
    @Inject
    LocActivator locActivator;
    @Inject
    TrackingAutoActivator trackingAutoActivator;
    @Inject
    MessageUIUtility messageUIUtility;
    @Inject Util util;
    @Inject DebugSettings debugSettings;



    // ACTIVITY LIFE CYCLE
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main)getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);
        addDebugButton();
        MyLog.v(LOG_TAG, "ActvMain created.");
    }

    @Override
    protected void onStart() {
        super.onStart();
        updateTrackingButton();
    }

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

    public void buttonEnOnClick(View view) {
        setLocale(LanguageCodes.ENGLISH);
    }

    public void buttonFrOnClick(View view) {
        setLocale(LanguageCodes.FRENCH);
    }

    public void buttonDeOnClick(View view) {
        setLocale(LanguageCodes.GERMAN);
    }


    // MAIN BUTTONS ONCLICK
    //==============================================================================================
    public void buttonCurrentOrderOnClick(View view) {
        startActivity(new Intent(this, ActvOrderCurrent.class));
    }

    public void buttonAllOrdersOnClick(View view) {
        startActivity(new Intent(this, ActvOrdersAll.class));
    }

    public void buttonMessagesOnClick(View view) {
        messageUIUtility.tryStartTextMessagesActivity(this);
    }

    public void buttonQuickMessagesOnClick(View view) {
        startActivity(new Intent(this, ActvMessagesQuick.class));
    }

    public void buttonDrivingStyleOnClick(View view) {
        startActivity(new Intent(this, ActvDrivingStyle.class));
    }

    public void buttonTrackingOnClick(View view) {
        toggleTracking();
    }

    public void buttonExitOnClick(View view) {

        DlgNotificationFragment exitDialog = DlgNotificationFragment.newInstance(
                getResources().getString(R.string.dialog_really_quit_title),
                getResources().getString(R.string.dialog_really_quit),
                getResources().getString(R.string.button_back),
                getResources().getString(R.string.button_quit_smartloc)
        );

        exitDialog.setCancelable(false);

        exitDialog.setNegativeButtonListener(v -> exitDialog.dismiss());

        exitDialog.setPositiveButtonListener(v -> {
            main.exitWithLocationSave(this);
        });

        exitDialog.show(getSupportFragmentManager(), EXIT_DIALOG_TAG);
    }


    // PUBLIC
    //==============================================================================================
    public void updateTrackingButton() {
        final Button trackingButton = findViewById(R.id.button_tracking);

        if (appState.isTrackingOn()) {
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
        if (util.getLocale().equals(lang))
            return;

        util.setLocale(lang);
        util.refreshActivity(this, R.id.main_content, R.layout.activity_main);
        updateTrackingButton();
    }

    private void toggleTracking() {
        if (appState.isTrackingOn()) {
            trackingDialogFragment = new DlgLocTrackerStartFrag();
            trackingDialogFragment.setCancelable(false);
            trackingDialogFragment.setActivity(this);
            trackingDialogFragment.setRetainInstance(true);
            trackingDialogFragment.show(getSupportFragmentManager(), TRACKING_DIALOG_TAG);
        }
        else {
            DlgNotificationFragment msgBox = DlgNotificationFragment.newInstance(
                    getResources().getString(R.string.dialog_tracking_on_title),
                    getResources().getString(R.string.dialog_tracking_on_prompt),
                    getResources().getString(R.string.button_no),
                    getResources().getString(R.string.button_yes));
            msgBox.setPositiveButtonListener(v -> {
                        trackingAutoActivator.disable();
                        locActivator.enableTracking(null);
                        msgBox.dismiss();
                    }
            );
            msgBox.setNegativeButtonListener(v -> msgBox.dismiss());
            msgBox.show(getSupportFragmentManager(), DIALOG_TURN_TRACKING_ON_TAG);
        }
    }

    private void addDebugButton() {
        if (!debugSettings.ADD_DEBUG_BUTTON)
            return;

        final ActvMain activity = this;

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
