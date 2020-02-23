package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;


//==================================================================================================
@Singleton
public class PacketToServerHandler_ConfirmMessageReception extends PacketToServerHandler {

    private SendStorage sendStorage;
    private LocReadSave locReadSave;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_ConfirmMessageReception(
            @NonNull SendStorage sendStorage,
            @NonNull LocReadSave locReadSave) {

        this.sendStorage = sendStorage;
        this.locReadSave = locReadSave;
    }


    // PUBLIC
    //==============================================================================================
    public Packet build(int textMessageID) {

        Position position = locReadSave.getLocationForMessage();

        return new Packet(
                EPacketTypeToServer.CONFIRMED_MESSAGE_RECEPTION,
                sendStorage.takeNextInternalPacketID(),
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
