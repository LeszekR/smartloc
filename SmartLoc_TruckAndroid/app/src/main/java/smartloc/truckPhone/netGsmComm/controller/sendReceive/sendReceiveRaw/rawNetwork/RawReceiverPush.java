package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
public class RawReceiverPush extends FirebaseMessagingService {

    //Constants
    private static final String TAG = "RawReceiver_PUSH";

    private ReqsStorage reqsStorage;
    private RawReceiver rawReceiver;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public RawReceiverPush(
            @NonNull ReqsStorage reqsStorage,
            @NonNull RawReceiver rawReceiver) {

        this.reqsStorage = reqsStorage;
        this.rawReceiver = rawReceiver;
    }


    // FIREBASE MESSAGING SERVICE
    //==============================================================================================
    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "New Instance ID token: " + token);
        reqsStorage.setFirebaseId(token);
        Log.d(TAG, "FIREBASE INSTANCE ID FROM SHARED PREFERENCES: " + reqsStorage.getFirebaseId());
        // TODO add sending new firebaseId to server here
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {

        MyLog.d(TAG, "Received push message from: " + remoteMessage.getFrom());

        if (remoteMessage.getData().size() > 0) {
            Map<String, String> messageData = remoteMessage.getData();
            MyLog.d(TAG, "Push message data payload: " + messageData);

            if (messageData.containsKey(Config.COMPOSITE_PACKET_KEY)) {
                String messageString = messageData.get(Config.COMPOSITE_PACKET_KEY);
                MyLog.v(TAG, "Received push message: " + messageString);
                rawReceiver.received(messageString);
            } else
                MyLog.d(TAG, "Push message doesn't contain key " + Config.COMPOSITE_PACKET_KEY);
        } else
            MyLog.d(TAG, "Push message is empty.");

        if (remoteMessage.getNotification() != null)
            MyLog.d(TAG, "Push message notification body: " + remoteMessage.getNotification().getBody());
    }

    //----------------------------------------------------------------------------------------------
    public String getCurrentFirebaseInstanceId() {
        FirebaseInstanceId.getInstance().getInstanceId()
                .addOnCompleteListener((Task<InstanceIdResult> task) -> {
                    if (!task.isSuccessful())
                        Log.d(TAG, "Error while getting FIREBASE INSTANCE ID: " + task.getException());

                    String token = task.getResult().getToken();

                    if (token != null && !reqsStorage.getFirebaseId().equals(token))
                        // TODO add sending new firebaseId to server here
                        reqsStorage.setFirebaseId(token);
                });
        return reqsStorage.getFirebaseId();
    }
}
