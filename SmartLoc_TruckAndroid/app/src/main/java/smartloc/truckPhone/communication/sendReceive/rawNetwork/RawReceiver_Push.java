package smartloc.truckPhone.communication.sendReceive.rawNetwork;

import android.support.annotation.NonNull;
import android.util.Log;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.utils.MyLog;


//==================================================================================================
public class RawReceiver_Push extends FirebaseMessagingService {

    //Constants
    private static final String LOG_TAG = "RawReceiver_PUSH";


    // FIREBASE MESSAGING SERVICE
    //==============================================================================================
    @Override
    public void onNewToken(String token) {
        Log.d(LOG_TAG, "New Instance ID token: " + token);
        Main.getInstance().getPersistentData().setFirebaseInstanceId(token);
        Log.d(LOG_TAG, "FIREBASE INSTANCE ID FROM SHARED PREFERENCES: " + Main.getInstance().getPersistentData().getFirebaseInstanceId());
    }

    //----------------------------------------------------------------------------------------------
    public static String getCurrentFirebaseInstanceId() {
        FirebaseInstanceId.getInstance().getInstanceId()
                .addOnCompleteListener((Task<InstanceIdResult> task) -> {
                    if (!task.isSuccessful()) {
                        Log.d(LOG_TAG, "Error while getting FIREBASE INSTANCE ID: " + task.getException());
                    }

                    String token = task.getResult().getToken();

                    if ((Main.getInstance().getPersistentData().getFirebaseInstanceId() != token) && token != null) {
                        Main.getInstance().getPersistentData().setFirebaseInstanceId(token);
                    }
                });
        return Main.getInstance().getPersistentData().getFirebaseInstanceId();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {

        MyLog.d(LOG_TAG, "Received push message from: " + remoteMessage.getFrom());

        if (remoteMessage.getData().size() > 0) {
            Map<String, String> messageData = remoteMessage.getData();
            MyLog.d(LOG_TAG, "Push message data payload: " + messageData);

            if (messageData.containsKey(Config.COMPOSITE_PACKET_KEY)) {
                String messageString = messageData.get(Config.COMPOSITE_PACKET_KEY);
                MyLog.v(LOG_TAG, "Received push message: " + messageString);
                Main.getInstance().getReceiver().getRawReceiver().received(messageString);
            } else
                MyLog.d(LOG_TAG, "Push message doesn't contain key " + Config.COMPOSITE_PACKET_KEY);
        } else
            MyLog.d(LOG_TAG, "Push message is empty.");

        if (remoteMessage.getNotification() != null)
            MyLog.d(LOG_TAG, "Push message notification body: " + remoteMessage.getNotification().getBody());
    }
}
