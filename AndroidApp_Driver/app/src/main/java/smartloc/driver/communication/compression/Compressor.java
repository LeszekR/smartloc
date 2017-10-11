package smartloc.driver.communication.compression;

import java.util.Collections;
import java.util.List;

import smartloc.driver.communication.packet.Packet;
import smartloc.driver.utils.MyLog;


//==================================================================================================

/**
 * Compressor of series of positions.
 * <br><br>
 * Turns array of positions saved in {@link smartloc.driver.persistentData.PersistentData}
 * into single string trimmed from redundant chars. Each position is array of 3 strings.
 * Each string is here shortened by:<br>
 * - trimming them from excess chars at the tail<br>
 * - removing dots<br>
 * - removing chars repeated at the beginning<br>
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
    public static void compressPositionPackets(StringBuilder sb, List<Packet> packets) {

        String time1, lng1, lat1;
        String time2, lng2, lat2;
        List<String> position;

        // sorting the list by time
        Collections.sort(packets, new PacketCompareByTime());

        
        // first position
        position = packets.get(0).getVars();

        MyLog.d(LOG_TAG, "FIRST time: " + position.get(0) + ", lon: " + position.get(1) + ", lat: " + position.get(2));

        time1 = CompressorTools.prepareTimestamp(position.get(0));
//        lng1 = CompressorTools.prepareCoordinate(position.get(1));
//        lat1 = CompressorTools.prepareCoordinate(position.get(2));

//        time1 = position.get(0);
        lng1 = position.get(1);
        lat1 = position.get(2);

        sb.append(time1);
        sb.append('*');
        sb.append(CompressorTools.compressFirstCoord(lng1));
        sb.append('*');
        sb.append(CompressorTools.compressFirstCoord(lat1));
        sb.append('*');


        // following positions
        for (int i = 1; i < packets.size(); i++) {

            position = packets.get(i).getVars();

            MyLog.d(LOG_TAG, "NEXT time: " + position.get(0) + ", lon: " + position.get(1) + ", lat: " + position.get(2));

            time2 = CompressorTools.prepareTimestamp(position.get(0));
//            lng2 = CompressorTools.prepareCoordinate(position.get(1));
//            lat2 = CompressorTools.prepareCoordinate(position.get(2));

//            time2 = position.get(0);
            lng2 = position.get(1);
            lat2 = position.get(2);
//
            sb.append(CompressorTools.compressTimestamp(time1, time2));
            sb.append('*');
            sb.append(CompressorTools.compressNextCoord(lng1, lng2));
            sb.append('*');
            sb.append(CompressorTools.compressNextCoord(lat1, lat2));
            sb.append('*');

            time1 = time2;
            lng1 = lng2;
            lat1 = lat2;
        }
    }
}
