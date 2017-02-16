package smartloc.driver.communication;

import android.util.Log;
import android.util.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class CompositePacketBuilder {
    //Constants
    private static final String LOG_TAG = "CompositePacketBuilder";

    static String buildSingle(PacketTypeToServer packetType, List<String> vars) {
        StringBuilder sb = new StringBuilder();

        appendPacket(sb, packetType, vars);

        return sb.toString();
    }

    static String buildSingle(PacketTypeToServer packetType, String... vars) {
        List<String> paramsList = new ArrayList<>();

        Collections.addAll(paramsList, vars);

        return buildSingle(packetType, paramsList);
    }

    static String buildMany(List<Pair<PacketTypeToServer, List<String>>> packets) {
        StringBuilder sb = new StringBuilder();

        boolean any = false;

        for(Pair<PacketTypeToServer, List<String>> packet : packets) {
            if(any)
                sb.append(PacketFormat.PACKET_SEPARATOR);

            appendPacket(sb, packet.first, packet.second);
            any = true;
        }

        return sb.toString();
    }

    private static void appendPacket(StringBuilder sb, PacketTypeToServer packetType, List<String> vars) {
        if(packetType == PacketTypeToServer.UNKNOWN) {
            Log.e(LOG_TAG, "Tried to build a packet with unknown packet type.");
            return;
        }

        sb.append(packetType.getSymbol());

        if(vars != null) {
            boolean any = false;

            for(String var : vars) {
                if(any)
                    sb.append(PacketFormat.VARIABLE_SEPARATOR);

                sb.append(sanitize(var));
                any = true;
            }
        }
    }

    private static String sanitize(String string) {
        string = string.replace(PacketFormat.VARIABLE_SEPARATOR, '.');
        string = string.replace(PacketFormat.PACKET_SEPARATOR, '.');

        return string;
    }
}
