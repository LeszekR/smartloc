package smartloc.truckPhone.features.tracking.model;


import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.netGsmComm.controller.compression.CompressorTools;
import smartloc.truckPhone.utils.Util;

// =================================================================================================
@Singleton
public class PositionFactory {


    private CompressorTools compressorTools;
    private Util util;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PositionFactory(
            @NonNull CompressorTools compressorTools,
            @NonNull Util util) {

        this.compressorTools = compressorTools;
        this.util = util;
    }


    // PUBLIC
    // =============================================================================================
    public Position getFull(@Nullable Location location) {
        return makePosition(location, true);
    }

    // ---------------------------------------------------------------------------------------------
    public Position getShort(@Nullable Location location) {
        return makePosition(location, false);
    }

    // ---------------------------------------------------------------------------------------------
    public Position makePosition(@Nullable Location location, boolean fullTimestamp) {
        String time, longitude = "", latitude = "";

        if (location != null) {
            // Time-string in its full length has to be preserved for positions compressor to sort the packets.
            // For packets other than series of positions the time-string should be shortened right away.
            //
            time = String.valueOf(location.getTime());
            longitude = compressorTools.prepareCoordinate(String.valueOf(location.getLongitude()));
            latitude = compressorTools.prepareCoordinate(String.valueOf(location.getLatitude()));
        } else {
            time = Long.toString(util.getCurrentTimestamp());
        }

        if (!fullTimestamp)
            time = compressorTools.shortenTimestampStr(time);

        return new Position(time, longitude, latitude);
    }
}
