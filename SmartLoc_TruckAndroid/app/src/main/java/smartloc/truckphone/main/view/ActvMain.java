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

    private static final String TAG = "ActvMain";

//    public static int skipUpdateUi;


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
        observeViewModel();
        addDebugButton();
    }

    private void observeViewModel() {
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
        viewModel.getButtonMessagesLiveData().observe(
                this,
                dataButtonMessages -> setButtonTextAndColor(
                        findViewById(R.id.button_messages_main),
                        dataButtonMessages.getTextId(),
                        dataButtonMessages.getColorId()
                )
        );
        viewModel.getButtonOrdersLiveData().observe(
                this,
                dataButtonOrders -> setButtonTextAndColor(
                        findViewById(R.id.button_all_orders),
                        dataButtonOrders.getTextId(),
                        dataButtonOrders.getColorId()
                )
        );
    }

    @Override
    public void onResume() {
        super.onResume();

//        // skipUpdateUi counts calls from other threads to prevent multiple calls to
//        // Info.updateUiNoDialog() when ActvMain.skipUpdateUi is set in other threads multiple times
//        // BEFORE ActvMain.onResume() is called asynchronously by OS
//        if (skipUpdateUi == 0)
//            // AppState.checkAllRequirements() must be checked here since they depend on settings
//            // which can be changed by the user or other (out of the app) - hence
//            // ActvMainViewModel.LiveData may be holding stale data at the moment
//            info.updateUiAll(appState.checkAllRequirements());
//
//        else if (skipUpdateUi > 0)
//            skipUpdateUi--;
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


    // PRIVATE
    //==============================================================================================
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
            info.askLocTrackerStart(false);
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
