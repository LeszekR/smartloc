package smartloc.truckPhone.main.controller.requirements;

import java.util.Set;

import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.sendReceive.sendReceiveRaw.rawNetwork.RawReceiver_Push;
import smartloc.truckPhone.netGsmComm.packet.Packet;
import smartloc.truckPhone.netGsmComm.packet.PacketTypeToServer;
import smartloc.truckPhone.main.model.appState.AppState;
import smartloc.truckPhone.main.model.storage.Storage;
import smartloc.truckPhone.utils.debugTools.MyLog;
import smartloc.truckPhone.utils.Util;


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

        Storage storage = Main.getInstance().getStorage();
        Set<Packet> packetsToSend = storage.getPacketsToSend();

        for (Packet packet : packetsToSend) {
            if (packet.getPacketTypeToServer() == PacketTypeToServer.ACTIVATE)
                return packet;
        }

        return null;
    }


    // PRIVATE
    //==============================================================================================
    private void checkPassword() {

        Storage storage = Main.getInstance().getStorage();

//        // Password request msg includes current position. If it is still not available
//        // then wait until it is. (It may be unavailable when the user has not yet accepted
//        // permissions necessary for the app).
//        if (!Main.getInstance().getLocTracker().hasLocation())
//            return;

        if (storage.getPassword() == null) {

            if (passwordRequestPacketQueued() != null)
                return;

            if (!AppState.isGooglePlayServicesAvailable()) {
                MyLog.e(LOG_TAG, "Can't send Firebase ID because google play services are not available.");
                return;
            }

            if (Util.getPhoneNumber() == null)
                return;

            String firebaseId = RawReceiver_Push.getCurrentFirebaseInstanceId();

            if (firebaseId == null) {
                MyLog.e(LOG_TAG, "Can't send Firebase ID because it's null.");
                return;
            }

            Main.getInstance().getScheduler().schedPasswordRequest(firebaseId);
            MyLog.d(LOG_TAG, "Sent password request.");
        }
    }
}
