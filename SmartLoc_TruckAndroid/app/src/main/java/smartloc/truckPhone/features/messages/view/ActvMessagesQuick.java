package smartloc.truckPhone.features.messages.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import javax.inject.Inject;

import smartloc.truckPhone.R;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.view.ActvMain;
import smartloc.truckPhone.features.messages.controller.MessageUtility;
import smartloc.truckPhone.utils.debugTools.MyLog;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public class ActvMessagesQuick extends BaseActivity {

    //Constants
    private static final String LOG_TAG = "ActvMessagesQuick";

    @Inject MessageUtility messageUtility;
    @Inject Util util;

    //----------------------------------------------------------------------------------------------
    @Override
    protected int getLayoutID() {
        return R.layout.activity_quick_messages;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main)getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);

        MyLog.v(LOG_TAG, "ActvMessagesQuick created.");
    }

    //----------------------------------------------------------------------------------------------
    public void buttonHome(View view) {
        startActivity(new Intent(this, ActvMain.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonLoadingInProgressOnClick(View view) {
        sendAndGoBack(R.string.button_loading_in_progress);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonLoadingCompletedOnClick(View view) {
        sendAndGoBack(R.string.button_loading_completed);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonUnloadingInProgressOnClick(View view) {
        sendAndGoBack(R.string.button_unloading_in_progress);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonUnloadingNotCompletedOnClick(View view) {
        sendAndGoBack(R.string.button_unloading_not_completed);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonContactMeNowOnClick(View view) {
        sendAndGoBack(R.string.button_contact_me_now);
    }

    //----------------------------------------------------------------------------------------------
    private void sendAndGoBack(int str) {
        messageUtility.sendAndRegister(util.translate(str));
        finish();
    }
}
