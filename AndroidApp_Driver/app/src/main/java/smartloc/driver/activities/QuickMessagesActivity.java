package smartloc.driver.activities;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.textMessages.TextMessageUtility;

public class QuickMessagesActivity extends BaseActivity {
    //Constants
    private static final String LOG_TAG = "QuickMessagesActivity";

    @Override
    protected int getLayoutID() {
        return R.layout.activity_quick_messages;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.v(LOG_TAG, "QuickMessagesActivity created.");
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
        TextMessageUtility.sendAndRegister(Util.translate(str));
        finish();
    }
}
