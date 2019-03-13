package smartloc.truckPhone.utils;

import com.google.firebase.iid.FirebaseInstanceId;

import java.util.Set;

import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.communication.packet.Packet;
import smartloc.truckPhone.communication.packet.PacketTypeToServer;
import smartloc.truckPhone.persistentData.PersistentData;


//==================================================================================================
public class AuthenticationChecker {

    //Data
    private int msUntilCheckPassword;

    //Constants
    private static final String LOG_TAG = "AuthenticationChecker";
// private static final int CHECK_PASSWORD_INTERVAL_MS = 1000;


    // PUBLIC
    //==============================================================================================
    public void update() {
        msUntilCheckPassword -= Config.UPDATE_INTERVAL_MS;

        if (msUntilCheckPassword <= 0) {
            checkPassword();
            msUntilCheckPassword = Config.CHECK_PASSWORD_INTERVAL_MS;
        }
    }

    //----------------------------------------------------------------------------------------------
    public static Packet passwordRequestPacketQueued() {

        PersistentData persistentData = Main.getInstance().getPersistentData();
        Set<Packet> packetsToSend = persistentData.getPacketsToSend();

        for (Packet packet : packetsToSend) {
            if (packet.getPacketTypeToServer() == PacketTypeToServer.ACTIVATE)
                return packet;
        }

        return null;
    }


    // PRIVATE
    //==============================================================================================
    private void checkPassword() {

        PersistentData persistentData = Main.getInstance().getPersistentData();

//        // Password request msg includes current position. If it is still not available
//        // then wait until it is. (It may be unavailable when the user has not yet accepted
//        // permissions necessary for the app).
//        if (!Main.getInstance().getLocationTracker().hasLocation())
//            return;

        if (persistentData.getPassword() == null) {

            if (passwordRequestPacketQueued() != null)
                return;

            if (!Util.isGooglePlayServicesAvailable()) {
                MyLog.e(LOG_TAG, "Can't send Firebase ID because google play services are not available.");
                return;
            }

            if (Util.getPhoneNumber() == null)
                return;

            // TODO zaktualizować obsługę firebase: https://firebase.google.com/docs/cloud-messaging/android/client
            // TODO: https://firebase.google.com/docs/reference/android/com/google/firebase/messaging/FirebaseMessagingService
            // TODO: https://firebase.google.com/docs/reference/android/com/google/firebase/iid/package-summary
            String firebaseId = FirebaseInstanceId.getInstance().getToken();
            // *******************************************
            // TODO zastąpić prawdziwym firebaseId
            firebaseId = "mock_firebase_id";
            // *******************************************

            if (firebaseId == null) {
                MyLog.e(LOG_TAG, "Can't send Firebase ID because it's null.");
                return;
            }

            Main.getInstance().getScheduler().schedPasswordRequest(firebaseId);
            MyLog.d(LOG_TAG, "Sent password request.");
        }
    }
}
