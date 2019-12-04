package smartloc.truckPhone.utils.debugTools;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.text.Html;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activityComponents.WebViewActivity;
import smartloc.truckPhone.utils.MyLog;


//==================================================================================================
public class ActvLog extends WebViewActivity {

    //Constants
    private static final String LOG_TAG = "ActvLog";


    // WEB VIEW ACTIVITY
    //==============================================================================================
    @Override
    protected int getLayoutID() {
        return R.layout.dbg_log;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected int getWebViewId() {
        return R.id.web_view_log;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected boolean scrollToBottomInitially() {
        return true;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MyLog.v(LOG_TAG, "ActvLog created.");
    }

    //----------------------------------------------------------------------------------------------
    @NonNull
    @Override
    protected String getWebViewContents() {
        StringBuilder sb = new StringBuilder();

        sb.append("<body style='margin: 0; font-size: 10pt;'>");
        sb.append("<div style='overflow-x: hidden;'>");
        {
            sb.append(getLogHtml());
        }
        sb.append("</div>");
        sb.append("</body>");

        return sb.toString();
    }


    // PRIVATE
    //==============================================================================================
    private String getLogHtml() {

        StringBuilder sb = new StringBuilder();

        String processId = Integer.toString(android.os.Process.myPid());

        try {
            String[] command = new String[] { "logcat", "-d", "-v", "threadtime" };

            Process process = Runtime.getRuntime().exec(command);

            BufferedReader bufferedReader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));

            String line;
            while ((line = bufferedReader.readLine()) != null) {
                if (line.contains(processId)) {
                    sb.append(Html.fromHtml(line).toString());
                    sb.append("<br/><br/>");
                }
            }
        } catch (IOException e) {
            MyLog.e(LOG_TAG, "Could not get log.", e);
        }

        return sb.toString();
    }
}
