package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import android.support.annotation.NonNull;

import java.util.List;

import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketTypeToServer;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;


//==================================================================================================
public class PacketToServerHandler_ConfirmTextMessageView extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(int textMessageID) {
        Position position = LocReadSave.getLocationForMessage();

        return new Packet(
                PacketTypeToServer.CONFIRMED_TEXT_MESSAGE_VIEW,
                Main.getInstance().getStorageSend().takeNextInternalPacketID(),
                position.getTime(),
                position.getLongitude(),
                position.getLatitude(),
                String.valueOf(textMessageID));
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(@NonNull Packet packet, @NonNull Packet otherPacket) {
        List<String> vars = packet.getVars();
        List<String> otherPacketVars = otherPacket.getVars();

        if (!vars.get(0).equals(otherPacketVars.get(0)) // timestamp
                || !vars.get(1).equals(otherPacketVars.get(1)) // longitude
                || !vars.get(2).equals(otherPacketVars.get(2))) { // latitude
            return false;
        }

        for (int i = 3; i < otherPacketVars.size(); i++) {
            vars.add(otherPacketVars.get(i)); // message IDs
        }

        return true;
    }
}
