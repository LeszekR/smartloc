package smartloc.driver.communication.packetToServerHandlers;

import android.location.Location;

import java.util.List;

import smartloc.driver.main.Main;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


public class PacketToServerHandler_ConfirmedTextMessageReception extends PacketToServerHandler {
    public static Packet build(int textMessageID) {
        Location location = LocationReadSave_receiver.getLocationToSend();

        return new Packet(PacketTypeToServer.CONFIRMED_TEXT_MESSAGE_RECEPTION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(Util.getCurrentTimestamp()),
                location != null ? String.valueOf(location.getLongitude()) : "",
                location != null ? String.valueOf(location.getLatitude()) : "",
                String.valueOf(textMessageID));
    }

    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        List<String> vars = packet.getVars();

        if( !vars.get(0).equals(otherPacketVars.get(0)) // timestamp
            || !vars.get(1).equals(otherPacketVars.get(1)) // longitude
            || !vars.get(2).equals(otherPacketVars.get(2)) ) { // latitude
            return false;
        }

        for( int i = 3; i < otherPacketVars.size(); i++ ) {
            vars.add(otherPacketVars.get(i)); // message IDs
        }

        return true;
    }
}
