package smartloc.truckPhone.netGsmComm.packetToServerHandlers;

import smartloc.truckPhone.features.tracking.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.packet.Packet;
import smartloc.truckPhone.netGsmComm.packet.PacketTypeToServer;
import smartloc.truckPhone.features.tracking.LocReadSave;


//==================================================================================================
public class PacketToServerHandler_TextMessage extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(String text, int textMessageID) {
        Position position = LocReadSave.getLocationForMessage();

        return new Packet(
                PacketTypeToServer.TEXT_MESSAGE,
                Main.getInstance().getStorage().takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                position.getTime(),
                position.getLongitude(),
                position.getLatitude(),
                text);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
