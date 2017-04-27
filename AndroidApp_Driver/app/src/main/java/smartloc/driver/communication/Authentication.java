package smartloc.driver.communication;

import android.util.Log;

import com.google.firebase.iid.FirebaseInstanceId;

import smartloc.driver.Main;

public class Authentication {
    private static final String LOG_TAG = "Authentication";

    public static void checkPassword(String password) {
        if (password == null) {
            Main.getInstance().getSender()
                    .sendPasswordRequest(FirebaseInstanceId.getInstance().getToken());
            Log.d(LOG_TAG, "Sent password request.");
        } else
            Log.d(LOG_TAG, "Password already set.");
    }
}
