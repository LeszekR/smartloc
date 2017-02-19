package smartloc.driver.communication.raw.internet;

import android.util.Log;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import smartloc.driver.Main;
import smartloc.driver.communication.raw.RawSender;

public class RawReceiver_Push extends FirebaseMessagingService {
    //Constants
    private static final String LOG_TAG = "RawReceiver_Push";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.d(LOG_TAG, "Received push message from: " + remoteMessage.getFrom());

        if (remoteMessage.getData().size() > 0) {
            Map<String, String> messageData = remoteMessage.getData();
            Log.d(LOG_TAG, "Push message data payload: " + messageData);

            if (messageData.containsKey(RawSender.PARAM_KEY_TO_HANDLE)) {
                String messageString = messageData.get(RawSender.PARAM_KEY_TO_HANDLE);
                Log.v(LOG_TAG, "Received push message: " + messageString);
                Main.getInstance().getSender().getRawSender().handleMessageFromServer(messageString);
            }
            else
                Log.d(LOG_TAG, "Push message doesn't contain key " + RawSender.PARAM_KEY_TO_HANDLE);
        }
        else
            Log.d(LOG_TAG, "Push message is empty.");

        if (remoteMessage.getNotification() != null)
            Log.d(LOG_TAG, "Push message notification body: " + remoteMessage.getNotification().getBody());
    }
}
