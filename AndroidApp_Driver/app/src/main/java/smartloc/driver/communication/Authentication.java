package smartloc.driver.communication;

import android.util.Log;

import com.google.firebase.iid.FirebaseInstanceId;

import smartloc.driver.Main;

public class Authentication {
    private static final String LOG_TAG = "Authentication";

    public static void checkPassword(String password) {
        if (password == null) {
            String firebaseId = FirebaseInstanceId.getInstance().getToken();

            if( firebaseId != null ) {
                Main.getInstance().getSender().sendPasswordRequest(firebaseId);
                Log.d(LOG_TAG, "Sent password request.");
            }
            else
                Log.e(LOG_TAG, "Can't send Firebase ID because it's null.");
        } else
            Log.d(LOG_TAG, "Password already set.");
    }
}
