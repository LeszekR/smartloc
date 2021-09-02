package smartloc.truckphone.features.messages.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import javax.inject.Inject;

import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.features.messages.controller.Messages;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.view.ActvMain;
import smartloc.truckphone.utils.debugTools.MyLog;
import smartloc.truckphone.globals.utils.Util;


public class ActvMessagesQuick extends BaseActivity {

    // TODO 1: introduce with ViewModel here

    //Constants
    private static final String LOG_TAG = "ActvMessagesQuick";

    @Inject
    Messages messages;
    @Inject Util util;

    @Override
    protected int getLayoutID() {
        return R.layout.activity_quick_messages;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main)getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);

        MyLog.v(LOG_TAG, "ActvMessagesQuick created.");
    }

    public void buttonHome(View view) {
        startActivity(new Intent(this, ActvMain.class));
    }

    public void buttonLoadingInProgressOnClick(View view) {
        sendAndGoBack(R.string.button_loading_in_progress);
    }

    public void buttonLoadingCompletedOnClick(View view) {
        sendAndGoBack(R.string.button_loading_completed);
    }

    public void buttonUnloadingInProgressOnClick(View view) {
        sendAndGoBack(R.string.button_unloading_in_progress);
    }

    public void buttonUnloadingNotCompletedOnClick(View view) {
        sendAndGoBack(R.string.button_unloading_not_completed);
    }

    public void buttonContactMeNowOnClick(View view) {
        sendAndGoBack(R.string.button_contact_me_now);
    }

    private void sendAndGoBack(int str) {
        messages.sendAndRegister(util.translate(str));
        finish();
    }
}
