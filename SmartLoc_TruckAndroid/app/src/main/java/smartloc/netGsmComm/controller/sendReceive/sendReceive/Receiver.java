package smartloc.netGsmComm.controller.sendReceive.sendReceive;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.globals.utils.Util;
import smartloc.netGsmComm.model.packet.CompositePacketFromServer;
import smartloc.netGsmComm.model.packet.PacketFromServer;
import smartloc.netGsmComm.model.packetFromServerHandlers.PacketFromServerBox;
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
    public void received(@NonNull CompositePacketFromServer compositePacket) {
        for (PacketFromServer packet : compositePacket.getPackets())
            received(packet);
    }


    // PRIVATE
    //==============================================================================================
    private void received(@NonNull PacketFromServer packet) {
        try {
            packetFromServerBox.get(packet).received(packet.getVars());
        } catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not parse received packet: " + util.exceptionToString(e));
        }
    }
}
