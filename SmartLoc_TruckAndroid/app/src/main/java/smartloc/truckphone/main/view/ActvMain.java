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
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.language.LanguageCodes;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.utils.debugTools.ActvDebug;
import smartloc.truckphone.utils.debugTools.DebugSettings;
import smartloc.truckphone.utils.debugTools.MyLog;

import static smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications.EXTRA_SHOW_REMINDERS;
import static smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications.EXTRA_TURN_ON_GPS;


public class ActvMain extends BaseActivity {

    //Constants
    private static final String LOG_TAG = "ActvMain";
    private static final String EXIT_DIALOG_TAG = "EXIT_DIALOG";
    private static final String TRACKING_DIALOG_TAG = "tracking_time_dialog_fragment";
    private static final String DIALOG_TURN_TRACKING_ON_TAG = "dialog_turn_tracking_on";
//    private DlgLocTrackerStartFrag trackingDialogFragment;

    @Override
    protected int getLayoutID() {
        return R.layout.activity_main;
    }

    @Inject protected AppState appState;
    @Inject protected MainLoop mainLoop;
    @Inject protected Dialogs dialogs;
    @Inject protected LocActivator locActivator;
    @Inject protected MessageUIUtility messageUIUtility;
    @Inject protected Util util;
    @Inject protected DebugSettings debugSettings;


    // ACTIVITY LIFE CYCLE
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main) getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);
        locActivator.setActvMain(this);
        addDebugButton();
        MyLog.v(LOG_TAG, "....>> ON_CREATE() -> runIntentAction()");
        runIntentAction(getIntent());
    }

//    @Override
//    protected void onStart() {
//        super.onStart();
//        updateTrackingButton();
//    }

    @Override
    public void onResume() {
        super.onResume();
        updateTrackingButton();
    }

    @Override
    public void onNewIntent(Intent intent){
        super.onNewIntent(intent);
        MyLog.v(LOG_TAG, "....>> ON_NEW_INTENT() -> runIntentAction()");
        runIntentAction(intent);
    }

    private void runIntentAction(Intent intent) {
        if (intent.getIntExtra(EXTRA_SHOW_REMINDERS, -1) == R.id.action_show_reminders) {
            MyLog.v(LOG_TAG, "....>> runIntentAction() -> EXTRA_SHOW_REMINDERS");
            mainLoop.enableTaskRepsUnlimited(EMainTask.REMINDERS, true, true);
        }
        else if (intent.getIntExtra(EXTRA_TURN_ON_GPS, -1) == R.id.action_turn_on_gps) {
            MyLog.v(LOG_TAG, "....>> runIntentAction() -> EXTRA_TURN_ON_GPS");
            locActivator.askGpsOn();
        }
        else if (intent.getIntExtra("EXTRA_SHOW_REMINDERS", -1) == 1) {
            MyLog.v(LOG_TAG, "....>> runIntentAction() -> EXTRA_TURN_ON_GPS");
            locActivator.askGpsOn();
        }
    }

//    @Override
//    protected void onPause() {
////        if (trackingDialogFragment != null) {
////            trackingDialogFragment.dismiss();
////            trackingDialogFragment = null;
////        }
//        super.onPause();
//    }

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
