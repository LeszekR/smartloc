package smartloc.driver.communication;

import android.util.Log;
import android.util.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

class CompositePacketUnpacker {
    //Constants
    private static final String LOG_TAG = "CompositePacketUnpacker";

    static List<Pair<PacketTypeFromServer, List<String>>> unpack(String compositePacket) {
        List<Pair<PacketTypeFromServer, List<String>>> unpacked = new ArrayList<>();

        for (String packet : compositePacket.split(Pattern.quote(String.valueOf(PacketFormat.PACKET_SEPARATOR)))) {
            if (packet.isEmpty())
                continue;

            char firstChar = packet.charAt(0);
            PacketTypeFromServer packetType = PacketTypeFromServer.ofSymbol(firstChar);

            if(packetType == PacketTypeFromServer.UNKNOWN) {
                Log.e(LOG_TAG, "Could not parse packet from server. Unknown packet type: " + firstChar);
                continue;
            }

            List<String> vars = new ArrayList<>();

            Collections.addAll(vars, packet.substring(1).split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR))));

            unpacked.add(new Pair<>(packetType, vars));
        }

        return unpacked;
    }
}
