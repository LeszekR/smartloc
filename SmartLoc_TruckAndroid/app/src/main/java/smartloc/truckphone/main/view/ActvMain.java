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
import androidx.lifecycle.ViewModelProvider;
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
import smartloc.truckphone.main.controller.language.LanguageCodes;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.testTools.ActvDebug;
import smartloc.truckphone.testTools.DebugSettings;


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
    @Inject protected Info info;
    @Inject protected MainLoop mainLoop;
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

        ActvMainViewModel viewModel = new ViewModelProvider(this).get(ActvMainViewModel.class);
        info.setActvMainViewModel(viewModel);

        viewModel.getButtonTrackingLiveData().observe(
                this,
                dataButtonTracking -> setButtonTextAndColor(
                        findViewById(R.id.button_tracking),
                        dataButtonTracking.getTextId(),
                        dataButtonTracking.getColorId()
                )
        );
        viewModel.getButtonServerLiveData().observe(
                this,
                dataButtonServer -> setButtonIconAndColor(
                        findViewById(R.id.but_server),
                        dataButtonServer.getIconId(),
                        dataButtonServer.getColorId()
                )
        );

        addDebugButton();
    }

    @Override
    public void onResume() {
        super.onResume();

        // Those must be checked here since they depend on settings which can be changed by the user
        // or else out of the app - hence ViewModel.LiveDatas can hold stale data at the moment
        info.updateButtonTracking();
        info.updateButtonServer();

        // TODO 1: uncomment when appState hasNewMessage() and hasNewOrder() are implemented
//        updateButtonMessages();
//        updateButtonOrdersAll();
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
    // TODO 9: - add dialog asking to enable net if server is on sms only
    public void buttonServerOnClick(View view) {
        info.showServerStatus(appState.checkForServer());
    }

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
        info.askDoExit();
    }


    // PUBLIC
    //==============================================================================================
    // TODO 1: refactor to LiveData - updateButtonMessages
    // TODO 1: TEST updateButtonMessages()
    public void updateButtonMessages() {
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

    // TODO 1: refactor to LiveData - updateButtonOrdersAll
    // TODO 1: TEST updateButtonOrdersAll()
    public void updateButtonOrdersAll() {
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

    private void setButtonTextAndColor(@NotNull Button button,
                                       @NotNull Integer stringId,
                                       @Nullable Integer colorId) {
        button.setText(stringId);
        setViewColor(button, colorId);
    }

    private void setButtonIconAndColor(@NotNull ImageButton button,
                                       @Nullable Integer iconId,
                                       @Nullable Integer colorId) {

        button.setImageDrawable(iconId == null ? null : getResources().getDrawable(iconId));
        setViewColor(button, colorId);
    }

    private void setViewColor(@NotNull View button, @Nullable Integer colorId) {
        if (colorId != null)
            button.getBackground().setColorFilter(
                    ContextCompat.getColor(main, colorId),
                    PorterDuff.Mode.MULTIPLY);
        else
            button.getBackground().setColorFilter(null);
    }

//    private void setViewColor(@NotNull Button button, @Nullable Integer colorId) {
//        if (colorId != null)
//            button.getBackground().setColorFilter(
//                    ContextCompat.getColor(main, colorId),
//                    PorterDuff.Mode.MULTIPLY);
//        else
//            button.getBackground().setColorFilter(null);
//    }
//
//    private void setViewColor(@NotNull ImageButton button, @Nullable Integer colorId) {
//        if (colorId != null)
//            button.getBackground().setColorFilter(
//                    ContextCompat.getColor(main, colorId),
//                    PorterDuff.Mode.MULTIPLY);
//        else
//            button.getBackground().setColorFilter(null);
//    }


    // PRIVATE
    //==============================================================================================
    private void setLocale(String lang) {
        if (util.getLocale().equals(lang))
            return;

        util.setLocale(lang);
        util.refreshActivity(this, R.id.activity_main, R.layout.activity_main);
    }

    private void toggleTracking() {
        if (appState.isTrackingOn())
            info.askLocTrackerStop();
        else
            info.askLocTrackerStart();
    }

    private void addDebugButton() {
        if (!debugSettings.ADD_DEBUG_BUTTON)
            return;

        final ActvMain activity = this;

        Button button = findViewById(R.id.button_exit);
        button.setOnLongClickListener(
                view -> {
                    startActivity(new Intent(activity, ActvDebug.class));
                    return false;
                }
        );
    }
}
