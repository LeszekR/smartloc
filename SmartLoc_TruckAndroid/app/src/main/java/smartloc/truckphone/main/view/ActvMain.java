package smartloc.truckphone.main.view;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import org.jetbrains.annotations.Nullable;

import javax.inject.Inject;

import androidx.core.content.ContextCompat;
import smartloc.truckphone.R;
import smartloc.truckphone.features.drivingStyle.view.ActvDrivingStyle;
import smartloc.truckphone.features.messages.controller.MessageUIUtility;
import smartloc.truckphone.features.messages.view.ActvMessagesQuick;
import smartloc.truckphone.features.orders.view.ActvOrderCurrent;
import smartloc.truckphone.features.orders.view.ActvOrdersAll;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.language.LanguageCodes;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.utils.debugTools.ActvDebug;
import smartloc.truckphone.utils.debugTools.DebugSettings;
import smartloc.truckphone.utils.debugTools.MyLog;


public class ActvMain extends BaseActivity {

    //Constants
    private static final String LOG_TAG = "ActvMain";
    private static final String EXIT_DIALOG_TAG = "EXIT_DIALOG";
    private static final String TRACKING_DIALOG_TAG = "tracking_time_dialog_fragment";
    private static final String DIALOG_TURN_TRACKING_ON_TAG = "dialog_turn_tracking_on";

    @Override
    protected int getLayoutID() {
        return R.layout.activity_main;
    }

    @Inject protected AppState appState;
    @Inject protected MainLoop mainLoop;
    @Inject protected Dialogs dialogs;
    @Inject protected LocActivator locActivator;
    @Inject protected Info info;
    @Inject protected MessageUIUtility messageUIUtility;
    @Inject protected Util util;
    @Inject protected DebugSettings debugSettings;

    private Intent intent;


    // ACTIVITY LIFE CYCLE
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main) getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);
        locActivator.setActvMain(this);
        addDebugButton();
        MyLog.v(LOG_TAG, "....>> ON_CREATE() -> intent = getIntent()");
        intent = getIntent();
    }

    @Override
    public void onResume() {
        super.onResume();
        runIntentAction();
        updateTrackingButton();
    }

    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        MyLog.v(LOG_TAG, "....>> ON_NEW_INTENT() -> this.intent = intent");
        this.intent = intent;
    }

    private void runIntentAction() {
        MyLog.v(LOG_TAG, "....>> runIntentAction()");
        if (intent == null || intent.getExtras() == null) {
            MyLog.v(LOG_TAG,
                    "....>> runIntentAction(): intent is NULL = " + (intent == null)
                    + (intent == null ? "" : ", intent.getExtras() is NULL = " + (intent.getExtras() == null)));
            return;
        }

        MyLog.v(LOG_TAG, "....>> runIntentAction(): intent.getExtras() is NULL = " + (intent.getExtras() == null));

        if (isIntentAction(R.id.action_show_reminders))
//        if (intent.getIntExtra(EXTRA_SHOW_REMINDERS, -1) == R.id.action_show_reminders)
            info.checkShowReminder();

        else if (isIntentAction(R.id.action_turn_on_gps))
//        else if (intent.getIntExtra(EXTRA_TURN_ON_GPS, -1) == R.id.action_turn_on_gps)
            locActivator.askGpsOn();

        else if (isIntentAction(R.id.action_turn_on_tracking)) {
            // TODO 0: show locTrackerStart dialog from notification
            MyLog.v(LOG_TAG, "....>> runIntentAction() -> ACTION_TURN_ON_TRACKING");
            dialogs.locTrackerStart();
//            dialogs.askEnableTracking(
//                    true,
//                    R.string.dialog_enable_tracking_smartloc_needs_location,
//                    R.string.dialog_enable_tracking_all_fixed);
        }
        intent = null;
    }

    private boolean isIntentAction(int actionId) {
        return intent.getIntExtra(String.valueOf(actionId), -1) > 0;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        locActivator.onGpsRequestResult(requestCode, resultCode, data);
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
        dialogs.askDoExit();
    }


    // PUBLIC
    //==============================================================================================
    public void updateTrackingButton() {
        final Button trackingButton = findViewById(R.id.button_tracking);

        if (!appState.isTrackingOn())
            setButtonTextAndColor(trackingButton,
                    R.string.button_main_tracking_enable,
                    R.color.background_button_tracking_off);

        else if (!appState.isGpsOn())
            setButtonTextAndColor(trackingButton,
                    R.string.button_tracking_disable,
                    R.color.background_button_tracking_on_gps_off);

        else
            setButtonTextAndColor(trackingButton,
                    R.string.button_tracking_disable,
                    R.color.background_button_tracking_on_gps_on);
    }

    private void setButtonTextAndColor(Button trackingButton, int p, int p2) {
        trackingButton.setText(p);
        trackingButton.getBackground().setColorFilter(
                ContextCompat.getColor(main, p2),
                PorterDuff.Mode.MULTIPLY);
    }


    // PRIVATE
    //==============================================================================================
    private void setLocale(String lang) {
        if (util.getLocale().equals(lang))
            return;

        util.setLocale(lang);
        util.refreshActivity(this, R.id.main_content, R.layout.activity_main);
    }

    private void toggleTracking() {
        if (appState.isTrackingOn())
            dialogs.locTrackerStop();
        else
            dialogs.locTrackerStart();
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
