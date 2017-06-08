package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.communication.Packet;

public class PacketToServerHandler_TextMessagePart extends PacketToServerHandler {
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        return false;
    }
}
