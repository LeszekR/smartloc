package smartloc.netGsmComm.model.packetToServerHandlers;

import smartloc.netGsmComm.model.packet.PacketToServer;


public abstract class PacketToServerHandler {

    protected final String LOG_TAG = getClass().getSimpleName();

    public abstract boolean tryAbsorb(PacketToServer packet, PacketToServer otherPacket);
}
