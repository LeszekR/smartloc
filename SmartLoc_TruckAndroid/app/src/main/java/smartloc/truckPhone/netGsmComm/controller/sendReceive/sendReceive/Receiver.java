package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlers;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class Receiver {

    private static final String LOG_TAG = "Receiver";

    private PacketFromServerHandlers packetFromServerHandlers;
    private Util util;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public Receiver(
            @NonNull PacketFromServerHandlers packetFromServerHandlers,
            @NonNull Util util) {

        this.packetFromServerHandlers = packetFromServerHandlers;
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
            packetFromServerHandlers.get(packet.getEPacketTypeFromServer()).received(packet.getVars());
        } catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not parse received packet: " + util.exceptionToString(e));
        }
    }
}
