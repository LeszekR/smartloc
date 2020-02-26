package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketFactory;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;


//==================================================================================================
@Singleton
public class PacketToServerHandler_ConfirmMessageReception extends PacketToServerHandler {

    private SendStorage sendStorage;
    private PacketFactory packetFactory;
    private PacketUtil packetUtil;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_ConfirmMessageReception(
            @NonNull SendStorage sendStorage,
            @NonNull PacketFactory packetFactory,
            @NonNull PacketUtil packetUtil) {

        this.sendStorage = sendStorage;
        this.packetFactory = packetFactory;
        this.packetUtil = packetUtil;
    }


    // PUBLIC
    //==============================================================================================
    public Packet build(int textMessageID) {
        return packetFactory.get(
                EPacketTypeToServer.CONFIRMED_MESSAGE_RECEPTION,
                sendStorage.takeNextInternalPacketID(),
                String.valueOf(textMessageID));
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(@NonNull Packet packet, @NonNull Packet otherPacket) {
        return packetUtil.absorbOneStringPacket(packet, otherPacket);

//        List<String> vars = packet.getVars();
//        List<String> otherPacketVars = otherPacket.getVars();
//
//        if (!vars.get(0).equals(otherPacketVars.get(0)) // timestamp
//                || !vars.get(1).equals(otherPacketVars.get(1)) // longitude
//                || !vars.get(2).equals(otherPacketVars.get(2))) { // latitude
//            return false;
//        }
//
//        for (int i = 3; i < otherPacketVars.size(); i++) {
//            vars.add(otherPacketVars.get(i)); // message IDs
//        }
//
//        return true;
    }
}
