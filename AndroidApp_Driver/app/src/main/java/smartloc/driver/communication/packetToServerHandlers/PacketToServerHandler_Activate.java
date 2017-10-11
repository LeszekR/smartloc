package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.tracking.trackingTools.Position;
import smartloc.driver.main.Main;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


//==================================================================================================
public class PacketToServerHandler_Activate extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(String firebaseId) {

        Position position = LocationReadSave_receiver.getLocationForMessage();

        return new Packet(PacketTypeToServer.ACTIVATE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                position != null ? position.getTime() : "",
                position != null ? position.getLongitude() : "",
                position != null ? position.getLatitude() : "",
                firebaseId);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        return false;
    }
}
