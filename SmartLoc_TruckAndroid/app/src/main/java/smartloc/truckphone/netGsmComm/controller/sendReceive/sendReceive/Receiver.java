package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.netGsmComm.model.packet.CompositePacketFromServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketFromServer;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlerBox;
import smartloc.truckphone.testTools.MyLog;


@Singleton
public class Receiver {

    private static final String LOG_TAG = "Receiver";

    private final PacketFromServerHandlerBox packetFromServerHandlerBox;
    private final Util util;

    // TODO 0: presentation - finish, test Receiver and RawReceivers - comm must work over net

    @Inject
    public Receiver(
            @NonNull PacketFromServerHandlerBox packetFromServerHandlerBox,
            @NonNull Util util) {

        this.packetFromServerHandlerBox = packetFromServerHandlerBox;
        this.util = util;
    }

    public void received(@NonNull CompositePacketFromServer compositePacket) {
        for (PacketFromServer packet : compositePacket.getPackets())
            received(packet);
    }

    private void received(@NonNull PacketFromServer packet) {
        try {
            packetFromServerHandlerBox.getHandlerFromServer(packet).received(packet.getVars());
        } catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not parse received packet: " + util.exceptionToString(e));
        }
    }
}
