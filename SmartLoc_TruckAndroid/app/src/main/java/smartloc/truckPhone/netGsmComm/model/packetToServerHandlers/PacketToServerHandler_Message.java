package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketFactory;


//==================================================================================================
@Singleton
public class PacketToServerHandler_Message extends PacketToServerHandler {

    private SendStorage sendStorage;
    private PacketFactory packetFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_Message(
            @NonNull SendStorage sendStorage,
            @NonNull PacketFactory packetFactory) {

        this.sendStorage = sendStorage;
        this.packetFactory = packetFactory;
    }


    // PUBLIC
    //==============================================================================================
    public Packet build(String text, int textMessageID) {
        return packetFactory.get(
                EPacketTypeToServer.MESSAGE,
                sendStorage.takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                text);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
