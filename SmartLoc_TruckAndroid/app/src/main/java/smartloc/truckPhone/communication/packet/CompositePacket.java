package smartloc.truckPhone.communication.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import smartloc.truckPhone.communication.compression.Compressor;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.utils.MyLog;


//==================================================================================================
public class CompositePacket {

    //Data
    private final static String LOG_TAG = "COMPOSITE";
    private List<smartloc.truckPhone.communication.packet.Packet> packets;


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

        for (Packet packet : packets) {
            sb.append(PacketFormat.PACKET_SEPARATOR);
            sb.append(packet.toSendableString());
        }

        return sb.toString().substring(1);
    }


    //Getters
    //==============================================================================================
    public List<Packet> getPackets() {
        return packets;
    }
}
