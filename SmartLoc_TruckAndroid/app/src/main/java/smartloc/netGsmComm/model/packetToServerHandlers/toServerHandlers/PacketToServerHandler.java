package smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import smartloc.netGsmComm.model.packet.PacketToServer;


public abstract class PacketToServerHandler {

    protected static final String LOG_TAG = "PacketHandler_TO";


    // ABSTRACT
    //==============================================================================================
    public abstract boolean tryAbsorb(PacketToServer packet, PacketToServer otherPacket);
}
