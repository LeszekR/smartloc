package smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.netGsmComm.model.packet.EPacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServer;
import smartloc.netGsmComm.model.packet.PacketUtil;
import smartloc.netGsmComm.model.packetToServerHandlers.PacketToServerFactory;


@Singleton
public class PacketToServerHandler_EventReport extends PacketToServerHandler {

    private final PacketToServerFactory packetToServerFactory;
    private final PacketUtil packetUtil;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public PacketToServerHandler_EventReport(
            @NonNull PacketToServerFactory packetToServerFactory,
            @NonNull PacketUtil packetUtil) {

        this.packetToServerFactory = packetToServerFactory;
        this.packetUtil = packetUtil;
    }


    // PUBLIC
    //==============================================================================================
    public PacketToServer build(String eventSymbol) {
        return packetToServerFactory.getWithEmptyCoords(
                EPacketToServer.EVENT_REPORT,
                eventSymbol);
    }
    

    public PacketToServer build(String eventSymbol, String id) {
        return packetToServerFactory.getWithEmptyCoords(
                EPacketToServer.EVENT_REPORT,
                eventSymbol,
                id);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(PacketToServer packet, PacketToServer otherPacket) {
        return packetUtil.absorbOneStringPacket(packet, otherPacket);
    }
}
