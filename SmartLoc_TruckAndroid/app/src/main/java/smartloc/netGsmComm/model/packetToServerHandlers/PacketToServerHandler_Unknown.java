package smartloc.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.netGsmComm.model.packet.PacketToServer;

@Singleton
public class PacketToServerHandler_Unknown extends PacketToServerHandler {

    @Inject
    public PacketToServerHandler_Unknown() {}

    @Override
    public boolean tryAbsorb(PacketToServer packet, PacketToServer otherPacket) {
        return false;
    }
}
