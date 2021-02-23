package smartloc.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.netGsmComm.model.packet.EPacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServerFactory;
import smartloc.netGsmComm.model.packet.PacketToServerUtil;


@Singleton
public class PacketToServerHandler_EventReport extends PacketToServerHandler {

    private final PacketToServerFactory packetToServerFactory;
    private final PacketToServerUtil packetToServerUtil;

    @Inject
    public PacketToServerHandler_EventReport(
            @NonNull PacketToServerFactory packetToServerFactory,
            @NonNull PacketToServerUtil packetToServerUtil) {

        this.packetToServerFactory = packetToServerFactory;
        this.packetToServerUtil = packetToServerUtil;
    }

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

    @Override
    public boolean tryAbsorb(PacketToServer packet, PacketToServer otherPacket) {
        return packetToServerUtil.absorbOneStringPacket(packet, otherPacket);
    }
}
