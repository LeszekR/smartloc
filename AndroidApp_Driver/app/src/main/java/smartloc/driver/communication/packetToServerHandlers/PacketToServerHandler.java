package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.communication.Packet;

public abstract class PacketToServerHandler {
    public abstract boolean tryAbsorb(Packet packet, List<String> otherPacketVars);
}
