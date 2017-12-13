package smartloc.driver.utils;

import com.google.firebase.iid.FirebaseInstanceId;

import java.util.Set;

import smartloc.driver.config.Config;
import smartloc.driver.main.Main;
import smartloc.driver.utils.MyLog;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.persistentData.PersistentData;


//==================================================================================================
public class AuthenticationChecker {

    //Data
    private int msUntilCheckPassword;

    //Constants
    private static final String LOG_TAG = "AuthenticationChecker";
// private static final int MS_BETWEEN_CHECK_PASSWORD = 1000;


    // PUBLIC
    //==============================================================================================
    public void update() {
        msUntilCheckPassword -= Config.UPDATE_DELTA_MS;

        if (msUntilCheckPassword <= 0)
            checkPassword();
    }


    // PRIVATE
    //==============================================================================================
    private void checkPassword() {
        msUntilCheckPassword = Config.MS_BETWEEN_CHECK_PASSWORD;

        PersistentData persistentData = Main.getInstance().getPersistentData();

        if (persistentData.getPassword() == null) {
            if( anyPasswordRequestPacketQueued() )
                return;

            if( !Util.isGooglePlayServicesAvailable() ) {
                MyLog.e(LOG_TAG, "Can't send Firebase ID because google play services are not available.");
                return;
            }

            String firebaseId = FirebaseInstanceId.getInstance().getToken();

            if( firebaseId != null ) {
                Main.getInstance().getScheduler().schedPasswordRequest(firebaseId);
                MyLog.d(LOG_TAG, "Sent password request.");
            }
            else
                MyLog.e(LOG_TAG, "Can't send Firebase ID because it's null.");
        }
    }

    //----------------------------------------------------------------------------------------------
    private boolean anyPasswordRequestPacketQueued() {
        PersistentData persistentData = Main.getInstance().getPersistentData();
        Set<Packet> packetsToSend = persistentData.getPacketsToSend();

        for(Packet packet : packetsToSend) {
            if( packet.getPacketTypeToServer() == PacketTypeToServer.ACTIVATE )
                return true;
        }

        return false;
    }
}
