package smartloc.truckPhone.communication.sendReceive.sendReceive;

import smartloc.truckPhone.communication.sendReceive.raw.RawReceiver;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.communication.packet.CompositePacket;
import smartloc.truckPhone.communication.packet.Packet;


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
