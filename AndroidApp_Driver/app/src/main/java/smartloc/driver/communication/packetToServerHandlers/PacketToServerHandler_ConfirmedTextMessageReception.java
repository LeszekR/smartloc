package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.tracking.trackingTools.Position;
import smartloc.driver.main.Main;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


//==================================================================================================
public class PacketToServerHandler_ConfirmedTextMessageReception extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(int textMessageID) {

        Position position = LocationReadSave_receiver.getLocationForMessage();

        return new Packet(PacketTypeToServer.CONFIRMED_TEXT_MESSAGE_RECEPTION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(Util.getCurrentTimestamp()),
                position != null ? position.getLongitude() : "",
                position != null ? position.getLatitude() : "",
                String.valueOf(textMessageID));
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        List<String> vars = packet.getVars();

        if (!vars.get(0).equals(otherPacketVars.get(0)) // timestamp
                || !vars.get(1).equals(otherPacketVars.get(1)) // longitude
                || !vars.get(2).equals(otherPacketVars.get(2))) { // latitude
            return false;
        }

        for (int i = 3; i < otherPacketVars.size(); i++) {
            vars.add(otherPacketVars.get(i)); // message IDs
        }

        return true;
    }
}
