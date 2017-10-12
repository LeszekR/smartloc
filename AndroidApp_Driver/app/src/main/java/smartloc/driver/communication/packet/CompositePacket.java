package smartloc.driver.communication.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import smartloc.driver.communication.compression.Compressor;
import smartloc.driver.main.Main;
import smartloc.driver.utils.MyLog;


//==================================================================================================
public class CompositePacket {

    //Data
    private final static String LOG_TAG = "COMPOSITE";
    private List<Packet> packets;


    // Constructor
    //==============================================================================================
    public CompositePacket(String sendableString, boolean fromServer) {
        packets = new ArrayList<>();

        for (String packetString : sendableString.split(Pattern.quote(String.valueOf(PacketFormat.PACKET_SEPARATOR)), -1)) {
            if (packetString.isEmpty())
                continue;

            int internalPacketID = Main.getInstance().getPersistentData().takeNextInternalPacketID();
            packets.add(new Packet(packetString, internalPacketID, fromServer));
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
    /**
     * <p>Turns all packets of this <code>CompositePacket</code> into one string separating them
     * with <code>PACKET_SEPARATOR</code> from {@link PacketFormat}.
     */
    public String toSendableString() {

        StringBuilder sb = new StringBuilder();

//        // Locations
//        if (packets.get(0).getPacketTypeToServer().getSymbol() == 'p') {
//            Compressor.compressPositionPackets(sb, packets);
//            MyLog.d(LOG_TAG, "seria pozycji: " + sb.toString());
//        }
//
//        // Other messages
//        else {
//            stringifyNonPositionPackets(sb);
//            MyLog.d(LOG_TAG, "inne wiadomosci: " + sb.toString());
//        }
        for (Packet packet : packets) {
            sb.append(PacketFormat.PACKET_SEPARATOR);
            sb.append(packet.toSendableString());
        }

        return sb.toString();
    }


//    // PRIVATE
//    //==============================================================================================
//    /**
//     * Turns all packets into one string separating them with PACKET_SEPARATOR from {@link PacketFormat}.
//     * @param sb - string builder to which all the packets will be added.
//     */
//    private void stringifyNonPositionPackets(StringBuilder sb) {
//        for (Packet packet : packets) {
//            sb.append(PacketFormat.PACKET_SEPARATOR);
//            sb.append(packet.toSendableString());
//        }
//    }


    //Getters
    //==============================================================================================
    public List<Packet> getPackets() {
        return packets;
    }
}
