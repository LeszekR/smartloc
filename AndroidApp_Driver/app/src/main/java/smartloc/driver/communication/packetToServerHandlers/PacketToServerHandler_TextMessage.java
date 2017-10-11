package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.tracking.trackingTools.Position;
import smartloc.driver.main.Main;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


//==================================================================================================
public class PacketToServerHandler_TextMessage extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(String text, int textMessageID) {
        Position location = LocationReadSave_receiver.getLocationForMessage();

        Packet packet = new Packet(
                PacketTypeToServer.TEXT_MESSAGE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                String.valueOf(Util.getCurrentTimestamp()),
                location != null ? location.getLongitude() : "",
                location != null ? location.getLatitude() : "",
                text);

        return packet;
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        return false;
    }
}
