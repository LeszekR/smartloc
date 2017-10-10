package smartloc.driver.communication.baseTools;

import android.util.Log;

import smartloc.driver.main.Main;
import smartloc.driver.communication.packet.CompositePacket;


//==================================================================================================
public class RawReceiver {

    //Constants
    private static final String LOG_TAG = "RawReceiver";


    // PUBLIC
    //==============================================================================================
    public void received(String message) {
        Log.v(LOG_TAG, "Received message from server: " + message);

        CompositePacket compositePacket = new CompositePacket(message, true);
        Main.getInstance().getReceiver().received(compositePacket);
    }
}
