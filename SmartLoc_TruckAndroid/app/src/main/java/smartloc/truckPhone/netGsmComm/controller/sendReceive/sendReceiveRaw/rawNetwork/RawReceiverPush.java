package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;
import java.util.Objects;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckPhone.utils.debugTools.MyLog;

import static smartloc.truckPhone.globals.configuration.StringConstants.COMPOSITE_PACKET_KEY;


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
        setNewFirebaseId(token);
    }

    //----------------------------------------------------------------------------------------------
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
                    rawReceiver.received(messageString);
            } else
                MyLog.d(TAG, "Push message doesn't contain key " + COMPOSITE_PACKET_KEY);
        } else
            MyLog.d(TAG, "Push message is empty.");

        if (remoteMessage.getNotification() != null)
            MyLog.d(TAG, "Push message notification body: " + remoteMessage.getNotification().getBody());
    }

    //----------------------------------------------------------------------------------------------
    public String getCurrentFirebaseInstanceId() {
        // TODO this is async? move it to proper place - possibly MainLoop checkReqs?
        requestFirebaseIdFromGoogle();

        // TODO move it from here directly to AuthenticationChecker
        return reqsStorage.getFirebaseId();
    }


    // PRIVATE
    //==============================================================================================
    private void requestFirebaseIdFromGoogle() {
        FirebaseInstanceId
                .getInstance()
                .getInstanceId()
                .addOnCompleteListener(this::firebaseListener);
//                .addOnCompleteListener((Task<InstanceIdResult> task) -> {
//                    if (!task.isSuccessful())
//                        Log.d(TAG, "Error while getting FIREBASE INSTANCE ID: " + task.getException());
//                    firebaseIdReceived(task);
//                });
    }

    // ---------------------------------------------------------------------------------------------
    private void firebaseListener(Task<InstanceIdResult> task) {
        if (!task.isSuccessful())
            Log.d(TAG, "Error while getting FIREBASE INSTANCE ID: " + task.getException());
        firebaseIdReceived(task);
    }

    // ---------------------------------------------------------------------------------------------
    private void firebaseIdReceived(Task<InstanceIdResult> task) {
        String newToken = getNewToken(task);
        String oldToken = reqsStorage.getFirebaseId();

        if (isFirebaseIdNew(newToken, oldToken))
            setNewFirebaseId(newToken);
    }

    // ---------------------------------------------------------------------------------------------
    private String getNewToken(Task<InstanceIdResult> task) {
        String newToken = null;
        try {
            newToken = Objects.requireNonNull(task.getResult()).getToken();
        } catch (Exception e) {
            // no op
        }
        return newToken;
    }

    // ---------------------------------------------------------------------------------------------
    private boolean isFirebaseIdNew(String newToken, String oldToken) {
        if (newToken == null)
            return false;
        if (oldToken == null)
            return true;
        return oldToken.equals(newToken);
    }

    // ---------------------------------------------------------------------------------------------
    private void setNewFirebaseId(String token) {
        Log.d(TAG, "New Instance ID token: " + token);
        // TODO add sending new firebaseId to server here
        reqsStorage.setFirebaseId(token);
        Log.d(TAG, "FIREBASE INSTANCE ID FROM SHARED PREFERENCES: " + reqsStorage.getFirebaseId());
    }
}
