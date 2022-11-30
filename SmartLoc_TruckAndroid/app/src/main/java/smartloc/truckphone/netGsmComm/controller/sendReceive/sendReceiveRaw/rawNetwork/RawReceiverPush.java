package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.firebase.iid.InstanceIdResult;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.AuthenticationChecker;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.globals.configuration.StringConstants.COMPOSITE_PACKET_KEY;


public class RawReceiverPush extends FirebaseMessagingService {

    private static final String TAG = "RawReceiver_PUSH";

    @Inject
    public RawReceiverPush() {
    }


    // FIREBASE MESSAGING SERVICE
    //==============================================================================================
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {

        MyLog.d(TAG, "Received push message from: " + remoteMessage.getFrom());

        if (remoteMessage.getData().size() > 0) {
            Map<String, String> messageData = remoteMessage.getData();
            MyLog.d(TAG, "Push message data payload: " + messageData);

            if (messageData.containsKey(COMPOSITE_PACKET_KEY)) {
                String messageString = messageData.get(COMPOSITE_PACKET_KEY);
                MyLog.v(TAG, "Received push message: " + messageString);
                if (messageString != null)
                    getRawReceiver().received(messageString);
            } else
                MyLog.d(TAG, "Push message doesn't contain key " + COMPOSITE_PACKET_KEY);
        } else
            MyLog.d(TAG, "Push message is empty.");

        if (remoteMessage.getNotification() != null)
            MyLog.d(TAG, "Push message notification body: " + remoteMessage.getNotification().getBody());
    }

    @Override
    public void onNewToken(String token) {
        getAuthenticationChecker().setNewFirebaseId(token);
        // TODO 0: add sending new firebaseId to server here - is this called by Google withoult
        //  us asking for new token? Because we receive the new token also in firebaseNewTokenListener(..)
    }


    // REQUEST NEW FIREBASE TOKEN
    //==============================================================================================
    public void firebaseNewTokenListener(Task<InstanceIdResult> task) {
        if (!task.isSuccessful())
            Log.d(TAG, "Error while getting FIREBASE INSTANCE ID: " + task.getException());
        else
            getAuthenticationChecker().setNewFirebaseId(task);
    }


    //==============================================================================================
    private RawReceiver getRawReceiver() {
        return Main.getMainContext().appGraph.rawReceiver();
    }

    private AuthenticationChecker getAuthenticationChecker() {
        return Main.getMainContext().appGraph.authenticationChecker();
    }
}