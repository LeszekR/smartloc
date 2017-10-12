package smartloc.driver.communication.compression;

import java.util.Collections;
import java.util.List;

import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketFormat;
import smartloc.driver.utils.MyLog;


//==================================================================================================

/**
 * Compressor of series of positions.
 * <br><br>
 * Turns array of positions saved in {@link smartloc.driver.persistentData.PersistentData}
 * into single string cleaned of redundant chars.<br>
 * Initially each position is array of 3 strings.
 * Each of the strings is here being shortened by:<br>
 * - removing chars repeated at the beginning<br>
 * - removing dots<br>
 * - trimming excess chars at the tail<br>
 * <br><br>
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 16-09-2017
 */
public class Compressor {

    private final static String LOG_TAG = "COMPRESSOR";


    // PUBLIC
    //==============================================================================================
    public static String compressPositionPackets(List<Packet> packets) {

        StringBuilder sb = new StringBuilder();
        String time1, lng1, lat1;
        String time2, lng2, lat2;
        List<String> position;

        sb.append(PacketFormat.)
        
        // sorting the list by time
        Collections.sort(packets, new PacketCompareByTime());



        // first position ..................................................
        position = packets.get(0).getVars();

        MyLog.d(LOG_TAG, "FIRST time: " + position.get(0) + ", lon: " + position.get(1) + ", lat: " + position.get(2));

        // the timestamp of tracking positions has been left in its full length in PersistentData (for sorting).
        time1 = CompressorTools.prepareTimestamp(position.get(0));
        lng1 = position.get(1);
        lat1 = position.get(2);

        sb.append(time1);
        sb.append(PacketFormat.VARIABLE_SEPARATOR);
        sb.append(CompressorTools.compressFirstCoord(lng1));
        sb.append(PacketFormat.VARIABLE_SEPARATOR);
        sb.append(CompressorTools.compressFirstCoord(lat1));
        sb.append(PacketFormat.VARIABLE_SEPARATOR);



        // positions following the first one ................................
        for (int i = 1; i < packets.size(); i++) {

            position = packets.get(i).getVars();

            MyLog.d(LOG_TAG, "NEXT time: " + position.get(0) + ", lon: " + position.get(1) + ", lat: " + position.get(2));

            time2 = CompressorTools.prepareTimestamp(position.get(0));
            lng2 = position.get(1);
            lat2 = position.get(2);

            sb.append(CompressorTools.compressTimestamp(time1, time2));
            sb.append(PacketFormat.VARIABLE_SEPARATOR);
            sb.append(CompressorTools.compressNextCoord(lng1, lng2));
            sb.append(PacketFormat.VARIABLE_SEPARATOR);
            sb.append(CompressorTools.compressNextCoord(lat1, lat2));
            sb.append(PacketFormat.VARIABLE_SEPARATOR);

            time1 = time2;
            lng1 = lng2;
            lat1 = lat2;
        }
        
        return sb.toString();
    }
}
