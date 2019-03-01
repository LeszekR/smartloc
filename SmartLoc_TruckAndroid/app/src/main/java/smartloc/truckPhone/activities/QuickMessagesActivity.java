package smartloc.truckPhone.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.textMessages.TextMessageUtility;


//==================================================================================================
public class QuickMessagesActivity extends BaseActivity {
    //Constants
    private static final String LOG_TAG = "QuickMessagesActivity";

    //----------------------------------------------------------------------------------------------
    @Override
    protected int getLayoutID() {
        return R.layout.activity_quick_messages;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MyLog.v(LOG_TAG, "QuickMessagesActivity created.");
    }

    //----------------------------------------------------------------------------------------------
    public void buttonHome(View view) {
        startActivity(new Intent(this, MainActivity.class));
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
        TextMessageUtility.sendAndRegister(Util.translate(str));
        finish();
    }
}
