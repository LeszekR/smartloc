package smartloc.driver.communication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import smartloc.driver.Main;


//==================================================================================================
public class CompositePacket {

    //Data
    private List<Packet> packets;


    // Constructor
    //==============================================================================================
    public CompositePacket(String sendableString, boolean fromServer) {
        packets = new ArrayList<>();

        for (String packet : sendableString.split(Pattern.quote(String.valueOf(PacketFormat.PACKET_SEPARATOR)), -1)) {
            if (packet.isEmpty())
                continue;

            int internalPacketID = Main.getInstance().getPersistentData().takeNextInternalPacketID();
            packets.add(new Packet(packet, internalPacketID, fromServer));
        }
    }

    //----------------------------------------------------------------------------------------------
    public CompositePacket(List<Packet> packets) {
        this.packets = packets;
    }

    //----------------------------------------------------------------------------------------------
    public CompositePacket(Packet... packetsArgs) {
        packets = new ArrayList<>();
        Collections.addAll(packets, packetsArgs);
    }


    // Public
    //==============================================================================================
    public String toSendableString() {
        StringBuilder sb = new StringBuilder();

        boolean any = false;

        for (Packet packet : packets) {

            // TODO - compress redundant chars instead of stright use of 'packet.toSendableString()'

            if (any)
                sb.append(PacketFormat.PACKET_SEPARATOR);
            sb.append(packet.toSendableString());
            //.................................

            any = true;
        }

        return sb.toString();
    }


    //Getters
    //==============================================================================================
    public List<Packet> getPackets() {
        return packets;
    }
}
