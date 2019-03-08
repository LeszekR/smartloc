package smartloc.truckPhone.communication.firebase;

import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.FirebaseInstanceIdService;

import smartloc.truckPhone.utils.MyLog;

// TODO zaktualizować obsługę firebase: https://firebase.google.com/docs/cloud-messaging/android/client
// TODO: https://firebase.google.com/docs/reference/android/com/google/firebase/messaging/FirebaseMessagingService
// TODO: https://firebase.google.com/docs/reference/android/com/google/firebase/iid/package-summary


//==================================================================================================
public class InstanceIDService extends FirebaseInstanceIdService {
    private static final String LOG_TAG = "MyInstanceIDService";

    @Override
    public void onTokenRefresh() {
        String refreshedToken = FirebaseInstanceId.getInstance().getToken();
        MyLog.d(LOG_TAG, "Refreshed token: " + refreshedToken);
        //TODO: Register to server providing phone number and token.
    }
}
