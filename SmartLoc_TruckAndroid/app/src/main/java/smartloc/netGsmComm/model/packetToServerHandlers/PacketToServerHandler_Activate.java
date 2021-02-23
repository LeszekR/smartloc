package smartloc.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.netGsmComm.model.packet.EPacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServerFactory;


@Singleton
public class PacketToServerHandler_Activate extends PacketToServerHandler {

    private final PacketToServerFactory packetToServerFactory;

    @Inject
    public PacketToServerHandler_Activate(
            @NonNull PacketToServerFactory packetToServerFactory) {

        this.packetToServerFactory = packetToServerFactory;
    }

    public PacketToServer build(String firebaseId) {

        return packetToServerFactory.getWithEmptyCoords(
                EPacketToServer.ACTIVATE,
                firebaseId);
    }

    @Override
    public boolean tryAbsorb(PacketToServer packet, PacketToServer otherPacket) {
        return false;
    }
}
