package smartloc.truckPhone.netGsmComm.model.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.SendStorage;


// =================================================================================================
@Singleton
public class CompositePacketFactory {

    private SendStorage sendStorage;
    private PacketFactory packetFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public CompositePacketFactory (
            @NonNull SendStorage sendStorage,
            @NonNull PacketFactory packetFactory) {

        this.sendStorage = sendStorage;
        this.packetFactory = packetFactory;
    }


    // PUBLIC
    //==============================================================================================
    public CompositePacket get(String sendableString, boolean fromServer) {

        List<Packet> packets = new ArrayList<>();
        String[] packetArr = sendableString.split(Pattern.quote(String.valueOf(PacketFormat.PACKET_SEPARATOR)), -1);

        for (String packetString : packetArr) {
            if (packetString.isEmpty())
                continue;

            int internalPacketID = sendStorage.takeNextInternalPacketID();
            packets.add(packetFactory.get(packetString, internalPacketID, fromServer));
        }
        return new CompositePacket(packets);
    }

    //----------------------------------------------------------------------------------------------
    public CompositePacket get(List<Packet> packets) {
        return new CompositePacket( packets);
    }

    //----------------------------------------------------------------------------------------------
    public CompositePacket get(Packet... packetsArgs) {
        List<Packet> packets = new ArrayList<>();
        Collections.addAll(packets, packetsArgs);
        return new CompositePacket(packets);
    }


}
