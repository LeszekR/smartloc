package smartloc.driver.communication.packetToServerHandlers;

import android.location.Location;

import java.util.List;

import smartloc.driver.main.Main;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


//==================================================================================================
public class PacketToServerHandler_TextMessage extends PacketToServerHandler {

    //----------------------------------------------------------------------------------------------
    public static Packet build(String text, int textMessageID) {
        Location location = LocationReadSave_receiver.getLocationToSend();

        Packet packet = new Packet(
                PacketTypeToServer.TEXT_MESSAGE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                String.valueOf(Util.getCurrentTimestamp()),
                location != null ? String.valueOf(location.getLongitude()) : "",
                location != null ? String.valueOf(location.getLatitude()) : "",
                text);

        return packet;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        return false;
    }
}
