package smartloc.netGsmComm.model.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.Getter;


public class CompositePacket<T extends Packet> {

    @Getter protected final List<T> packets;

//    @Inject protected SendStorage sendStorage;
//    @Inject protected PacketFactory packetFactory;
//
//
//    // Constructor
//    //==============================================================================================
//    public CompositePacket(String sendableString, boolean fromServer) {
//        packets = new ArrayList<>();
//
//        for (String packetString : sendableString.split(Pattern.quote(String.valueOf(PacketFormat.PACKET_SEPARATOR)), -1)) {
//            if (packetString.isEmpty())
//                continue;
//
//            int internalPacketID = sendStorage.takeNextInternalPacketID();
//            packets.add(packetFactory.getCompositeTo(packetString, internalPacketID, fromServer));
//        }
//    }

    protected CompositePacket(List<T> packets) {
        this.packets = packets;
    }

    @SafeVarargs
    protected CompositePacket(T... packetsArgs) {
        packets = new ArrayList<>();
        Collections.addAll(packets, packetsArgs);
    }


    // Public
    //==============================================================================================
//    /**
//     * <p>Turns all packets of this <code>CompositePacket</code> into one string separating them
//     * with <code>PACKET_SEPARATOR</code> from {@link PacketFormat}.
//     */
//    @NonNull
//    public String toSendableString() {
//
//        StringBuilder sb = new StringBuilder();
//
//        for (Packet packet : packets) {
//            sb.append(PacketFormat.PACKET_SEPARATOR);
//            sb.append(packet.toSendableString());
//        }
//
//        return sb.toString().substring(1);
//    }
//

//    //Getters
//    //==============================================================================================
//    public List<Packet> getPackets() {
//        return packets;
//    }
}
