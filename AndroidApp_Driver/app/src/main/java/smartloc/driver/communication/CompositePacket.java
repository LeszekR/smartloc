package smartloc.driver.communication;

import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import smartloc.driver.Main;
import smartloc.driver.compression.CompressionUtils;


//==================================================================================================
public class CompositePacket {

    //Data
    private final static String LOG_TAG = "COMPOSIT";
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

        //ArrayList<Packet> filteredPackets = new ArrayList<>();

        //Przefiltrowanie pakietów
        //for (Packet packet : packets) {
        //    if (packet.getPacketTypeToServer().getSymbol() == 'p') {
        //        filteredPackets.add(packet);
        //    }
        //}

        // Locations
        if (packets.get(0).getPacketTypeToServer().getSymbol() == 'p') {

            //Wykonanie pierwszej części kompresji
            for (int i = 0; i < packets.size(); i++) {

                if (i == 0) {
                    Log.d(LOG_TAG, "time: " + packets.get(i).getVars().get(0) +
                            ", lon: " + packets.get(i).getVars().get(1) +
                            ", lat: " + packets.get(i).getVars().get(2));

                    sb.append(CompressionUtils.prepareTimestamp(Long.getLong(packets.get(i).getVars().get(0))));
                    sb.append('*');

                    String longitude = CompressionUtils.prepareCoordinate(Double.parseDouble(packets.get(i).getVars().get(1)));
                    String latitude = CompressionUtils.prepareCoordinate(Double.parseDouble(packets.get(i).getVars().get(2)));

                    sb.append(CompressionUtils.compressFirstPosition(longitude, latitude));
                }
                else {
                    Log.d(LOG_TAG, "time: " + packets.get(i).getVars().get(0) +
                            ", lon: " + packets.get(i).getVars().get(1) +
                            ", lat: " + packets.get(i).getVars().get(2));

                    timestamp1 = CompressionUtils.prepareTimestamp(Long.getLong(packets.get(i - 1).getVars().get(0)));
                    longitude1 = CompressionUtils.prepareCoordinate(Double.parseDouble(packets.get(i - 1).getVars().get(1)));
                    latitude1 = CompressionUtils.prepareCoordinate(Double.parseDouble(packets.get(i - 1).getVars().get(2)));

                    timestamp2 = CompressionUtils.prepareTimestamp(Long.getLong(packets.get(i).getVars().get(0)));
                    longitude2 = CompressionUtils.prepareCoordinate(Double.parseDouble(packets.get(i).getVars().get(1)));
                    latitude2 = CompressionUtils.prepareCoordinate(Double.parseDouble(packets.get(i).getVars().get(2)));

                    sb.append(CompressionUtils.compressTimestamp(timestamp1, timestamp2));
                    sb.append('*');
                    sb.append(CompressionUtils.compressCoordinate(longitude1, longitude2));
                    sb.append('*');
                    sb.append(CompressionUtils.compressCoordinate(latitude1, latitude2));
                    sb.append('*');
                }
            }
            Log.d(LOG_TAG, "skompresowany: " + sb.toString());
        }


        // Other msgs
        else {
            for (Packet packet : packets) {
                sb.append(PacketFormat.PACKET_SEPARATOR);
                sb.append(packet.toSendableString());
            }
            Log.d(LOG_TAG, "NIE skompresowany: " + sb.toString());
        }
        return sb.toString();
    }


    //Getters
    //==============================================================================================
    public List<Packet> getPackets() {
        return packets;
    }
}
