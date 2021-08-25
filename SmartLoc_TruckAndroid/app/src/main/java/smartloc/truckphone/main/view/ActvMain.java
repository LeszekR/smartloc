package smartloc.truckphone.main.view;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import org.jetbrains.annotations.NotNull;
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
import smartloc.truckphone.globals.utils.EPhoneSettings;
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
        intent = getIntent();
    }

    @Override
    public void onResume() {
        super.onResume();
        runIntentAction();
        updateTrackingButton();
        updateServerButton(false);
        // TODO 0: uncomment when appState hasNewMessage() and hasNewOrder() are implemented
//        updateMessagesButton();
//        updateOrdersAllButton();
    }

    /**
     * When it is called:
     * https://developer.android.com/guide/components/activities/tasks-and-back-stack#IntentFlagsForTasks
     */
    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        this.intent = intent;
    }

    private void runIntentAction() {
        if (intent == null || intent.getExtras() == null) {
            MyLog.v(LOG_TAG,
                    "....>> runIntentAction(): intent = " + (intent == null ? "NULL" : "NOT NULL")
                            + (intent == null ? "" : ", getExtras() = " + (intent.getExtras() == null ? "NULL" : "NOT NULL")));
            return;
        }

        if (isIntentAction(R.id.action_show_reminders))
            info.notifShowReminder();

        else if (isIntentAction(R.id.action_turn_on_gps))
            locActivator.askGpsOn();

        else if (isIntentAction(R.id.action_turn_on_tracking))
            dialogs.locTrackerStart();

        else if (isIntentAction(R.id.action_turn_on_network))
            util.openPhoneSettings(EPhoneSettings.MOBILE_DATA);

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
                    R.color.background_button_main_alarm);

        else if (!appState.isGpsOn())
            setButtonTextAndColor(trackingButton,
                    R.string.button_tracking_disable,
                    R.color.background_button_main_warning);

        else
            setButtonTextAndColor(trackingButton,
                    R.string.button_tracking_disable,
                    R.color.background_button_main_ok);
    }

    public void updateMessagesButton() {
        final Button messagesButton = findViewById(R.id.button_messages_main);

        if (appState.hasNewMsg())
            setButtonTextAndColor(messagesButton,
                    R.string.button_main_messages_new,
                    R.color.background_button_main_warning);
        else
            setButtonTextAndColor(messagesButton,
                    R.string.button_main_messages,
                    R.color.background_button_main_ok);
    }

    public void updateOrdersAllButton() {
        final Button ordersButton = findViewById(R.id.button_all_orders);

        if (appState.hasNewMsg())
            setButtonTextAndColor(ordersButton,
                    R.string.button_main_all_orders_new,
                    R.color.background_button_main_warning);
        else
            setButtonTextAndColor(ordersButton,
                    R.string.button_main_all_orders,
                    R.color.background_button_main_ok);
    }

    // ****************************8
    // TODO 0: remove after manual test
    private boolean serverOk;
    public void buttonServerOnClick(View view) {
        serverOk = !serverOk;
        ((ActvMain) appState.getCurrActivity()).updateServerButton(serverOk);
    }
    // ****************************

    public void updateServerButton(boolean serverOk) {
        final ImageButton serverButton = findViewById(R.id.but_server);

        if (serverOk)
            setButtonIconAndColor(serverButton,
                    R.drawable.icons8_online_48,
                    R.color.background_button_main_ok);

        else
            setButtonIconAndColor(serverButton,
                    R.drawable.icons8_offline_48,
                    R.color.background_button_main_alarm);
    }

    private void setButtonIconAndColor(@NotNull ImageButton button, int iconId, @Nullable Integer colorId) {
        button.setImageDrawable(getResources().getDrawable(iconId));
        setButtonColor(button, colorId);
    }

    private void setButtonColor(@NotNull Button button, @Nullable Integer colorId) {
        button.getBackground().setColorFilter(
                ContextCompat.getColor(main, colorId),
                PorterDuff.Mode.MULTIPLY);
    }

    private void setButtonTextAndColor(@NotNull Button button, int stringId, @Nullable Integer colorId) {
        button.setText(stringId);
        setButtonColor(button, colorId);
    }

    private void setButtonColor(@NotNull ImageButton button, @Nullable Integer colorId) {
        if (colorId != null)
            button.getBackground().setColorFilter(
                    ContextCompat.getColor(main, colorId),
                    PorterDuff.Mode.MULTIPLY);
        else
            button.getBackground().setColorFilter(null);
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
