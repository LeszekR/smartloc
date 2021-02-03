package smartloc.netGsmComm.controller.sendReceive.sendReceive;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.netGsmComm.model.packet.CompositePacket;
import smartloc.netGsmComm.model.packet.Packet;
import smartloc.netGsmComm.model.packetFromServerHandlers.PacketFromServerBox;
import smartloc.globals.utils.Util;
import smartloc.utils.debugTools.MyLog;


@Singleton
public class Receiver {

    private static final String LOG_TAG = "Receiver";

    private final PacketFromServerBox packetFromServerBox;
    private final Util util;


    // CONSTRUCTOR
    // ==============================================================================================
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
