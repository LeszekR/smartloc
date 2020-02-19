package smartloc.truckPhone.main.controller.requirements;

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawReceiverPush;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketTypeToServer;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class AuthenticationChecker {

    private int msUntilCheckPassword;

    private static final String LOG_TAG = "AuthenticationChecker";

    private AppState appState;
    private Util util;
    private RawReceiverPush rawReceiverPush;
    private SendStorage sendStorage;
    private ReqsStorage reqsStorage;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public AuthenticationChecker(
            @NonNull AppState appState,
            @NonNull Util util,
            @NonNull RawReceiverPush rawReceiverPush,
            @NonNull SendStorage sendStorage,
            @NonNull ReqsStorage reqsStorage) {

        this.appState = appState;
        this.rawReceiverPush = rawReceiverPush;
        this.util = util;
        this.sendStorage = sendStorage;
        this.reqsStorage = reqsStorage;
    }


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
    public Packet passwordRequestPacketQueued() {

        Set<Packet> packetsToSend = sendStorage.getPacketsToSend();

        for (Packet packet : packetsToSend) {
            if (packet.getPacketTypeToServer() == PacketTypeToServer.ACTIVATE)
                return packet;
        }

        return null;
    }


    // PRIVATE
    //==============================================================================================
    private void checkPassword() {

//        // Password request msg includes current position. If it is still not available
//        // then wait until it is. (It may be unavailable when the user has not yet accepted
//        // permissions necessary for the app).
//        if (!Main.getInstance().getLocTracker().hasLocation())
//            return;

        if (reqsStorage.getPassword() == null) {

            if (passwordRequestPacketQueued() != null)
                return;

            if (!appState.isGooglePlayServicesAvailable()) {
                MyLog.e(LOG_TAG, "Can't send Firebase ID because google play services are not available.");
                return;
            }

            if (util.getPhoneNumber() == null)
                return;

            String firebaseId = rawReceiverPush.getCurrentFirebaseInstanceId();

            if (firebaseId == null) {
                MyLog.e(LOG_TAG, "Can't send Firebase ID because it's null.");
                return;
            }

            //Temporary solution for testing purposes
            //Main.getInstance().getScheduler().schedulePasswordRequest(firebaseId);
            MyLog.d(LOG_TAG, "Sent password request.");
        }
    }
}
