package smartloc.driver.communication.packet;

import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import smartloc.driver.Main;
import smartloc.driver.communication.compression.PositionsCompress;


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
            List<String> prev, next;

            for (int i = 0; i < packets.size(); i++) {

                next = packets.get(i).getVars();

                // first position
                if (i == 0) {

                    Log.d(LOG_TAG, "FIRST time: " + next.get(0) + ", lon: " + next.get(1) + ", lat: " + next.get(2));

                    sb.append(PositionsCompress.prepareTimestamp(next.get(0)));
                    sb.append('*');

                    String longitude = PositionsCompress.prepareCoordinate(next.get(1));
                    String latitude = PositionsCompress.prepareCoordinate(next.get(2));
                    sb.append(PositionsCompress.compressFirstPosition(longitude, latitude));
                }

                // following positions
                else {
                    prev = packets.get(i - 1).getVars();

                    Log.d(LOG_TAG, "NEXT time: " + next.get(0) + ", lon: " + next.get(1) + ", lat: " + next.get(2));

                    timestamp1 = PositionsCompress.prepareTimestamp(prev.get(0));
                    longitude1 = PositionsCompress.prepareCoordinate(prev.get(1));
                    latitude1 = PositionsCompress.prepareCoordinate(prev.get(2));

                    timestamp2 = PositionsCompress.prepareTimestamp(next.get(0));
                    longitude2 = PositionsCompress.prepareCoordinate(next.get(1));
                    latitude2 = PositionsCompress.prepareCoordinate(next.get(2));

                    sb.append(PositionsCompress.compressTimestamp(timestamp1, timestamp2));
                    sb.append('*');
                    sb.append(PositionsCompress.compressCoordinate(longitude1, longitude2));
                    sb.append('*');
                    sb.append(PositionsCompress.compressCoordinate(latitude1, latitude2));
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
