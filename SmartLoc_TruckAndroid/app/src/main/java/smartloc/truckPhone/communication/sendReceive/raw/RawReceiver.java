package smartloc.driver.communication.sendReceive.raw;

import smartloc.driver.main.Main;
import smartloc.driver.communication.packet.CompositePacket;
import smartloc.driver.utils.MyLog;


//==================================================================================================
public class RawReceiver {

    //Constants
    private static final String LOG_TAG = "RawReceiver";


    // PUBLIC
    //==============================================================================================
    public void received(String message) {
        MyLog.v(LOG_TAG, "Received message from server: " + message);

        CompositePacket compositePacket = new CompositePacket(message, true);
        Main.getInstance().getReceiver().received(compositePacket);
    }
}
