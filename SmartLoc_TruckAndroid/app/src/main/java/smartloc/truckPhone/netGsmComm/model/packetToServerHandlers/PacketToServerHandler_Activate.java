package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketTypeToServer;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;


//==================================================================================================
public class PacketToServerHandler_Activate extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(String firebaseId) {

        Position position = LocReadSave.getLocationForMessage();

        return new Packet(
                PacketTypeToServer.ACTIVATE,
                Main.getInstance().getSendStorage().takeNextInternalPacketID(),
                position.getTime(),
                position.getLongitude(),
                position.getLatitude(),
                firebaseId);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
