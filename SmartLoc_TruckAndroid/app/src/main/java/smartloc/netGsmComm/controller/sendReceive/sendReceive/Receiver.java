package smartloc.netGsmComm.controller.sendReceive.sendReceive;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.globals.utils.Util;
import smartloc.netGsmComm.model.packet.CompositePacketFromServer;
import smartloc.netGsmComm.model.packet.PacketFromServer;
import smartloc.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlerBox;
import smartloc.utils.debugTools.MyLog;


@Singleton
public class Receiver {

    private static final String LOG_TAG = "Receiver";

    private final PacketFromServerHandlerBox packetFromServerHandlerBox;
    private final Util util;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public Receiver(
            @NonNull PacketFromServerHandlerBox packetFromServerHandlerBox,
            @NonNull Util util) {

        this.packetFromServerHandlerBox = packetFromServerHandlerBox;
        this.util = util;
    }


    // PUBLIC
    //==============================================================================================
    public void received(@NonNull CompositePacketFromServer compositePacket) {
        for (PacketFromServer packet : compositePacket.getPackets())
            received(packet);
    }


    // PRIVATE
    //==============================================================================================
    private void received(@NonNull PacketFromServer packet) {
        try {
            packetFromServerHandlerBox.getHandlerFromServer(packet).received(packet.getVars());
        } catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not parse received packet: " + util.exceptionToString(e));
        }
    }
}
