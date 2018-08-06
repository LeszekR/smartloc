package smartloc.truckPhone.communication.packetToServerHandlers;

import smartloc.truckPhone.tracking.Position;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.communication.packet.Packet;
import smartloc.truckPhone.communication.packet.PacketTypeToServer;
import smartloc.truckPhone.tracking.LocationReadSave;


//==================================================================================================
public class PacketToServerHandler_Activate extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(String firebaseId) {

        Position position = LocationReadSave.getLocationForMessage();

        return new Packet(
                PacketTypeToServer.ACTIVATE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                position.getTime(),
                position.getLongitude(),
                position.getLatitude(),
                firebaseId);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacketVars) {
        return false;
    }
}
