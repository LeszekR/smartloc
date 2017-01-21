package smartloc.driver.tracking;

import android.util.Log;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import smartloc.driver.Main;
import smartloc.server.ServerValues;

public class MessagingService extends FirebaseMessagingService {
    private static final String LOG_TAG = "MyMessagingService";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.d(LOG_TAG, "From: " + remoteMessage.getFrom());
        if (remoteMessage.getData().size() > 0) {
            Map<String, String> messageData = remoteMessage.getData();
            Log.d(LOG_TAG, "Message data payload: " + messageData);

            if (messageData.containsKey(ServerValues.MESSAGE_KEY_TO_HANDLE))
                Main.getInstance().getProtocols().receivedMessage(messageData.get(ServerValues.MESSAGE_KEY_TO_HANDLE));
        }

        if (remoteMessage.getNotification() != null)
            Log.d(LOG_TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
    }
}
