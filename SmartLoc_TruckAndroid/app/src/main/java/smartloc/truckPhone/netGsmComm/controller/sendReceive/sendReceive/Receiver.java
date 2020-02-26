package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerBox;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class Receiver {

    private static final String LOG_TAG = "Receiver";

    private PacketFromServerBox packetFromServerBox;
    private Util util;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public Receiver(
            @NonNull PacketFromServerBox packetFromServerBox,
            @NonNull Util util) {

        this.packetFromServerBox = packetFromServerBox;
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
            packetFromServerBox.get(packet).received(packet.getVars());
        } catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not parse received packet: " + util.exceptionToString(e));
        }
    }
}
