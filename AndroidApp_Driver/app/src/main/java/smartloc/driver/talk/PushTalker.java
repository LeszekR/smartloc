package smartloc.driver.talk;

import android.util.Log;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import smartloc.driver.Main;
import smartloc.server.ServerValues;

public class PushTalker extends FirebaseMessagingService {
    //Constants
    private static final String LOG_TAG = "PushTalker";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.d(LOG_TAG, "Received push message from: " + remoteMessage.getFrom());

        if (remoteMessage.getData().size() > 0) {
            Map<String, String> messageData = remoteMessage.getData();
            Log.d(LOG_TAG, "Push message data payload: " + messageData);

            if (messageData.containsKey(ServerValues.MESSAGE_KEY_TO_HANDLE)) {
                String messageString = messageData.get(ServerValues.MESSAGE_KEY_TO_HANDLE);
                Log.v(LOG_TAG, "Received push message: " + messageString);
                Main.getInstance().getTalker().handleMessageFromServer(messageString);
            }
            else
                Log.d(LOG_TAG, "Push message doesn't contain key " + ServerValues.MESSAGE_KEY_TO_HANDLE);
        }
        else
            Log.d(LOG_TAG, "Push message is empty.");

        if (remoteMessage.getNotification() != null)
            Log.d(LOG_TAG, "Push message notification body: " + remoteMessage.getNotification().getBody());
    }
}
