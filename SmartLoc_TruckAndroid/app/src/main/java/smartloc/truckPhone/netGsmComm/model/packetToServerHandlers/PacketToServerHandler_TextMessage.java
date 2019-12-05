package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketTypeToServer;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;


//==================================================================================================
public class PacketToServerHandler_TextMessage extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(String text, int textMessageID) {
        Position position = LocReadSave.getLocationForMessage();

        return new Packet(
                PacketTypeToServer.TEXT_MESSAGE,
                Main.getInstance().getStorageSend().takeNextInternalPacketID(),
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
