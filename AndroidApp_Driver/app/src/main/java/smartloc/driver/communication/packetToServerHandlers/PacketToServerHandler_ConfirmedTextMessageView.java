package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.communication.Packet;

public class PacketToServerHandler_ConfirmedTextMessageView extends PacketToServerHandler {
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        List<String> vars = packet.getVars();

        if( !vars.get(0).equals(otherPacketVars.get(0)) // timestamp
                || !vars.get(1).equals(otherPacketVars.get(1)) // longitude
                || !vars.get(2).equals(otherPacketVars.get(2)) ) { // latitude
            return false;
        }

        for( int i = 3; i < otherPacketVars.size(); i++ ) {
            vars.add(otherPacketVars.get(i)); // message IDs
        }

        return true;
    }
}
