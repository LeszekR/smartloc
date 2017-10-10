package smartloc.driver.communication.packetToServerHandlers;

import android.location.Location;

import java.util.List;

import smartloc.driver.main.Main;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


public class PacketToServerHandler_Activate extends PacketToServerHandler {
    public static Packet build(String firebaseId) {
        Location location = LocationReadSave_receiver.getLocationToSend();

        return new Packet(PacketTypeToServer.ACTIVATE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                location != null ? String.valueOf(location.getTime() / 1000) : "",
                location != null ? String.valueOf(location.getLongitude()): "",
                location != null ? String.valueOf(location.getLatitude()): "",
                firebaseId);
    }

    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        return false;
    }
}
