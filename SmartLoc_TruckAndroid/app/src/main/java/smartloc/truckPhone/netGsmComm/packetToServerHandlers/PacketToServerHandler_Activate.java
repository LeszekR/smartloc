package smartloc.truckPhone.netGsmComm.packetToServerHandlers;

import smartloc.truckPhone.features.tracking.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.packet.Packet;
import smartloc.truckPhone.netGsmComm.packet.PacketTypeToServer;
import smartloc.truckPhone.features.tracking.LocReadSave;


//==================================================================================================
public class PacketToServerHandler_Activate extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(String firebaseId) {

        Position position = LocReadSave.getLocationForMessage();

        return new Packet(
                PacketTypeToServer.ACTIVATE,
                Main.getInstance().getStorage().takeNextInternalPacketID(),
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
