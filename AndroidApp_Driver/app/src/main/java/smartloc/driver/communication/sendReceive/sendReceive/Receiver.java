package smartloc.driver.communication.sendReceive.sendReceive;

import smartloc.driver.communication.sendReceive.raw.RawReceiver;
import smartloc.driver.utils.MyLog;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.CompositePacket;
import smartloc.driver.communication.packet.Packet;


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
        }
        catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not parse received packet: " + Util.exceptionToString(e));
        }
    }


    // GETTERS
    //==============================================================================================
    public RawReceiver getRawReceiver() {
        return rawReceiver;
    }
}
