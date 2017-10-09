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

        for (Packet packet : packets) {

            if (packet.getPacketTypeToServer().getSymbol() == 'p') {
                long timestamp = Long.getLong(packet.getVars().get(0));
                double lng = Double.parseDouble(packet.getVars().get(1));
                double lat = Double.parseDouble(packet.getVars().get(2));

                // TODO: tu wywołać kompresję pozycji zawartych w ArrayList : packets
            }

            sb.append(PacketFormat.PACKET_SEPARATOR);
            sb.append(packet.toSendableString());
        }

        return sb.toString();
    }


    //Getters
    //==============================================================================================
    public List<Packet> getPackets() {
        return packets;
    }
}
