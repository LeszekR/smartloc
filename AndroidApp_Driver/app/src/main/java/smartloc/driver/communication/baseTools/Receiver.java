package smartloc.driver.communication.baseTools;

import android.util.Log;

import smartloc.driver.Util;
import smartloc.driver.communication.packet.CompositePacket;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.baseTools.RawReceiver;


//==================================================================================================
public class Receiver {

    //Constants
    private static final String LOG_TAG = "Receiver";

    //Data
    private RawReceiver rawReceiver = new RawReceiver();


    // PUBLIC
    //==============================================================================================
    public void received(CompositePacket compositePacket) {
        for (Packet packet : compositePacket.getPackets())
            received(packet);
    }


    // PRIVATE
    //==============================================================================================
    private void received(Packet packet) {
        try {
            packet.getPacketTypeFromServer().getHandler().received(packet.getVars());
        } catch (Exception e) {
            Log.e(LOG_TAG, "Could not parse received packet: " + Util.exceptionToString(e));
        }
    }


    // GETTERS
    //==============================================================================================
    public RawReceiver getRawReceiver() {
        return rawReceiver;
    }
}
