package smartloc.truckphone.features.tracking.model;


import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.netGsmComm.controller.compression.CompressorTools;

@Singleton
public class PositionFactory {

    private final CompressorTools compressorTools;
    private final UtilsTime utilsTime;


    /** CONSTRUCTOR */
    // ==============================================================================================
    @Inject
    public PositionFactory(
            @NonNull CompressorTools compressorTools,
            @NonNull UtilsTime utilsTime) {

        this.compressorTools = compressorTools;
        this.utilsTime = utilsTime;
    }


    /** PUBLIC */
    // ==============================================================================================
    public Position getFull(@Nullable Location location) {
        return makePosition(location, true);
    }

    public Position getWithShortTimestamp(@Nullable Location location) {
        return makePosition(location, false);
    }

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
            time = Long.toString(utilsTime.currentTimestamp());
        }

        if (!fullTimestamp)
            time = compressorTools.shortenTimestampStr(time);

        return new Position(time, longitude, latitude);
    }
}
