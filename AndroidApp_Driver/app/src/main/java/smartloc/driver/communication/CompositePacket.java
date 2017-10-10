package smartloc.driver.communication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import smartloc.driver.Main;
import smartloc.driver.compression.CompressionUtils;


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
        String timestamp1 = "";
        String timestamp2 = "";
        String longitude1 = "";
        String longitude2 = "";
        String latitude1 = "";
        String latitude2 = "";
        StringBuilder sb = new StringBuilder();
        ArrayList<Packet> filteredPackets = new ArrayList<>();

        //Przefiltrowanie pakietów
        for (Packet packet : packets) {
            if (packet.getPacketTypeToServer().getSymbol() == 'p') {
                filteredPackets.add(packet);
            }
        }

        //Wykonanie pierwszej części kompresji
        for (int i = 0; i < filteredPackets.size(); i++) {
            if (i == 0) {
                sb.append(CompressionUtils.prepareTimestamp(Long.getLong(filteredPackets.get(i).getVars().get(0))));
                sb.append('*');

                String longitude = CompressionUtils.prepareCoordinate(Double.parseDouble(filteredPackets.get(i).getVars().get(1)));
                String latitude = CompressionUtils.prepareCoordinate(Double.parseDouble(filteredPackets.get(i).getVars().get(2)));

                sb.append(CompressionUtils.compressFirstPosition(longitude, latitude));
            } else {
                timestamp1 = CompressionUtils.prepareTimestamp(Long.getLong(filteredPackets.get(i - 1).getVars().get(0)));
                longitude1 = CompressionUtils.prepareCoordinate(Double.parseDouble(filteredPackets.get(i - 1).getVars().get(1)));
                latitude1 = CompressionUtils.prepareCoordinate(Double.parseDouble(filteredPackets.get(i - 1).getVars().get(2)));

                timestamp2 = CompressionUtils.prepareTimestamp(Long.getLong(filteredPackets.get(i).getVars().get(0)));
                longitude2 = CompressionUtils.prepareCoordinate(Double.parseDouble(filteredPackets.get(i).getVars().get(1)));
                latitude2 = CompressionUtils.prepareCoordinate(Double.parseDouble(filteredPackets.get(i).getVars().get(2)));

                sb.append(CompressionUtils.compressTimestamp(timestamp1, timestamp2));
                sb.append('*');
                sb.append(CompressionUtils.compressCoordinate(longitude1, longitude2));
                sb.append('*');
                sb.append(CompressionUtils.compressCoordinate(latitude1, latitude2));
                sb.append('*');
            }
        }

        /*for (Packet packet : packets) {

            if (packet.getPacketTypeToServer().getSymbol() == 'p') {
                long timestamp = Long.getLong(packet.getVars().get(0));
                double lng = Double.parseDouble(packet.getVars().get(1));
                double lat = Double.parseDouble(packet.getVars().get(2));

                // TODO: tu wywołać kompresję pozycji zawartych w ArrayList : packets
            }

            sb.append(PacketFormat.PACKET_SEPARATOR);
            sb.append(packet.toSendableString());
        }*/

        return sb.toString();
    }


    //Getters
    //==============================================================================================
    public List<Packet> getPackets() {
        return packets;
    }
}
