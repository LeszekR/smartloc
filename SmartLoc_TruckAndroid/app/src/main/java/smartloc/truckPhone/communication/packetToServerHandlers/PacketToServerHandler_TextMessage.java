package smartloc.truckPhone.communication.packetToServerHandlers;

import smartloc.truckPhone.tracking.Position;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.communication.packet.Packet;
import smartloc.truckPhone.communication.packet.PacketTypeToServer;
import smartloc.truckPhone.tracking.LocationReadSave;


//==================================================================================================
public class PacketToServerHandler_TextMessage extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(String text, int textMessageID) {
        Position position = LocationReadSave.getLocationForMessage();

        Packet packet = new Packet(
                PacketTypeToServer.TEXT_MESSAGE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                position.getTime(),
                position.getLongitude(),
                position.getLatitude(),
                text);

        return packet;
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacketVars) {
        return false;
    }
}
