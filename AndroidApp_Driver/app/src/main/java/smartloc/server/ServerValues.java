package smartloc.server;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

public class ServerValues {
    private static final String LOG_TAG = "ServerValues";
    public static final String SERVER_IP = "31.179.162.230";
    public static final String MESSAGE_KEY_TO_HANDLE = "m";

    static public boolean isNetworkConnected(Context context) {
        ConnectivityManager connMan = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }
}
