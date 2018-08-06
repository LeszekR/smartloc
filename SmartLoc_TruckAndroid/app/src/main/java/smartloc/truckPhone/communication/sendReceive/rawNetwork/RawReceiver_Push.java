package smartloc.truckPhone.communication.sendReceive.rawNetwork;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.communication.sendReceive.raw.RawSender;
import smartloc.truckPhone.utils.MyLog;


//==================================================================================================
public class RawReceiver_Push extends FirebaseMessagingService {

    //Constants
    private static final String LOG_TAG = "RawReceiver_PUSH";


    // FIREBASE MESSAGING SERVICE
    //==============================================================================================
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {

        MyLog.d(LOG_TAG, "Received push message from: " + remoteMessage.getFrom());

        if (remoteMessage.getData().size() > 0) {
            Map<String, String> messageData = remoteMessage.getData();
            MyLog.d(LOG_TAG, "Push message data payload: " + messageData);

            if (messageData.containsKey(Config.COMPOSITE_PACKET_KEY)) {
                String messageString = messageData.get(Config.COMPOSITE_PACKET_KEY);
                MyLog.v(LOG_TAG, "Received push message: " + messageString);
                Main.getInstance().getReceiver().getRawReceiver().received(messageString);
            }
            else
                MyLog.d(LOG_TAG, "Push message doesn't contain key " + Config.COMPOSITE_PACKET_KEY);
        }
        else
            MyLog.d(LOG_TAG, "Push message is empty.");

        if (remoteMessage.getNotification() != null)
            MyLog.d(LOG_TAG, "Push message notification body: " + remoteMessage.getNotification().getBody());
    }
}
