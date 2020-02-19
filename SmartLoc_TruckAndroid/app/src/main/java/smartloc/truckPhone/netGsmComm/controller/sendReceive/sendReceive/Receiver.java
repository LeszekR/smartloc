package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
public class Receiver {

    private static final String LOG_TAG = "Receiver";

    private RawReceiver rawReceiver;
    private Util util;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public Receiver(
            @NonNull RawReceiver rawReceiver,
            @NonNull Util util) {

        this.rawReceiver = rawReceiver;
        this.util = util;
    }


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
        } catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not parse received packet: " + util.exceptionToString(e));
        }
    }


    // GETTERS
    //==============================================================================================
    @NonNull
    public RawReceiver getRawReceiver() {
        return rawReceiver;
    }
}
