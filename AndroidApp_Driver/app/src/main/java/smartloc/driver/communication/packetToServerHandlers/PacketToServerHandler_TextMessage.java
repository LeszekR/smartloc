package smartloc.driver.communication.packetToServerHandlers;

import android.graphics.Bitmap;
import android.location.Location;

import java.io.ByteArrayOutputStream;
import java.util.List;

import smartloc.driver.Main;
import smartloc.driver.Util;
import smartloc.driver.communication.Packet;
import smartloc.driver.communication.PacketTypeToServer;
import smartloc.driver.tracking.LocationSender;

//==================================================================================================
public class PacketToServerHandler_TextMessage extends PacketToServerHandler {

    //----------------------------------------------------------------------------------------------
    public static Packet build(String text, int textMessageID) {
        Location location = LocationSender.getLocationToSend();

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
