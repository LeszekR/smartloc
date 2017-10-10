package smartloc.driver.communication;

import android.util.Log;

import com.google.firebase.iid.FirebaseInstanceId;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.Util;
import smartloc.driver.persistentData.PersistentData;

public class AuthenticationChecker {
    //Data
    private int msUntilCheckPassword;

    //Constants
    private static final String LOG_TAG = "AuthenticationChecker";
    private static final int MS_BETWEEN_CHECK_PASSWORD = 1000;

    public void update() {
        msUntilCheckPassword -= Main.UPDATE_DELTA_MS;

        if (msUntilCheckPassword <= 0)
            checkPassword();
    }

    private void checkPassword() {
        msUntilCheckPassword = MS_BETWEEN_CHECK_PASSWORD;

        PersistentData persistentData = Main.getInstance().getPersistentData();

        if (persistentData.getPassword() == null) {
            if( anyPasswordRequestPacketQueued() )
                return;

            if( !Util.isGooglePlayServicesAvailable() ) {
                Log.e(LOG_TAG, "Can't send Firebase ID because google play services are not available.");
                return;
            }

            String firebaseId = FirebaseInstanceId.getInstance().getToken();

            if( firebaseId != null ) {
                Main.getInstance().getSender().schedPasswordRequest(firebaseId);
                Log.d(LOG_TAG, "Sent password request.");
            }
            else
                Log.e(LOG_TAG, "Can't send Firebase ID because it's null.");
        }
    }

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
