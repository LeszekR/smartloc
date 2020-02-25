package smartloc.truckPhone.netGsmComm.controller.compression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketFormat;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================

/**
 * Compressor of series of positions.
 * <br><br>
 * Turns array of positions saved as List<String> in {@link Packet}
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
@Singleton
public class PositionsCompressor {

    private final String LOG_TAG = "COMPRESSOR";
    
    private CompressorTools compressorTools;
    private PositionCompareByTime positionCompareByTime;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PositionsCompressor(
            @NonNull CompressorTools compressorTools,
            @NonNull PositionCompareByTime positionCompareByTime) {

        this.compressorTools = compressorTools;
        this.positionCompareByTime = positionCompareByTime;
    }

    // PUBLIC
    //==============================================================================================
    public String compressPositionPackets(Packet packet, @NonNull StringBuilder sb) {

        String time1, lng1, lat1;
        String time2, lng2, lat2;
        Position position;


        // extracting list of positions from the packet's vars
        List<Position> positions = new ArrayList<>();
        List<String> vars = packet.getVars();
        for (int i = 0; i < vars.size() - 2; i += 3)
            positions.add(new Position(vars.get(i), vars.get(i + 1), vars.get(i + 2)));


        // sorting the list by time
        Collections.sort(positions, positionCompareByTime);


        // ... first position ..................................................
        position = positions.get(0);

        MyLog.d(LOG_TAG, "FIRST time: " + position.getTime() + ", lon: " + position.getLongitude() + ", lat: " + position.getLatitude());

        // the timestamp of tracking position has been left in its full length in MainStorage (for sorting).
        time1 = compressorTools.shortenTimestampStr(position.getTime());
        lng1 = position.getLongitude();
        lat1 = position.getLatitude();

        sb.append(time1);
        sb.append(PacketFormat.VARIABLE_SEPARATOR);
        sb.append(compressorTools.compressFirstCoord(lng1));
        sb.append(PacketFormat.VARIABLE_SEPARATOR);
        sb.append(compressorTools.compressFirstCoord(lat1));


        // ... all the rest of the positions ...................................
        for (int i = 1; i < positions.size(); i++) {

            position = positions.get(i);

            MyLog.d(LOG_TAG, "NEXT  time: " + position.getTime() + ", lon: " + position.getLongitude() + ", lat: " + position.getLatitude());

            time2 = compressorTools.shortenTimestampStr(position.getTime());
            lng2 = position.getLongitude();
            lat2 = position.getLatitude();

            sb.append(PacketFormat.VARIABLE_SEPARATOR);
            sb.append(compressorTools.compressTimestamp(time1, time2));
            sb.append(PacketFormat.VARIABLE_SEPARATOR);
            sb.append(compressorTools.compressNextCoord(lng1, lng2));
            sb.append(PacketFormat.VARIABLE_SEPARATOR);
            sb.append(compressorTools.compressNextCoord(lat1, lat2));

            time1 = time2;
            lng1 = lng2;
            lat1 = lat2;
        }

        MyLog.d(LOG_TAG, "skompresowany: " + sb.toString());

        return sb.toString();
    }
}
