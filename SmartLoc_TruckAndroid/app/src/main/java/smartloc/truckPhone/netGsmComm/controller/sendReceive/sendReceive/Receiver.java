package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive;

import android.support.annotation.NonNull;

import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckPhone.utils.debugTools.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;


//==================================================================================================
public class Receiver {

    //Constants
    private static final String LOG_TAG = "Receiver";

    //Data
    @NonNull
    private RawReceiver rawReceiver = new RawReceiver();


    // PUBLIC
    //==============================================================================================
    public void received(@NonNull CompositePacket compositePacket) {
        for (Packet packet : compositePacket.getPackets())
            received(packet);
    }


    // PRIVATE
    //==============================================================================================
    private void received(@NonNull Packet packet) {
        try {
            packet.getPacketTypeFromServer().getHandler().received(packet.getVars());
        }
        catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not parse received packet: " + Util.exceptionToString(e));
        }
    }


    // GETTERS
    //==============================================================================================
    @NonNull
    public RawReceiver getRawReceiver() {
        return rawReceiver;
    }
}
