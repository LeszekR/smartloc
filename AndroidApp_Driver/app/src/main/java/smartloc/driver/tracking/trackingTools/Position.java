package smartloc.driver.tracking.trackingTools;

import android.location.Location;
import android.support.annotation.NonNull;

import java.util.List;

import smartloc.driver.communication.compression.CompressorTools;
import smartloc.driver.communication.packet.Packet;


//==================================================================================================
//public class Position implements Comparable {
public class Position {

    private final String time;
    private final String longitude;
    private final String latitude;


    // Constructor
    //==============================================================================================
    public Position(Location location, boolean fullTimestamp) {

        longitude = CompressorTools.prepareCoordinate(String.valueOf(location.getLongitude()));
        latitude = CompressorTools.prepareCoordinate(String.valueOf(location.getLatitude()));

        // Time-string in its full length has to be preserved for positions compressor to sort the packets.
        // For packets other than series of positions the time-string should be shortened right away.
        //
        String timeStr = String.valueOf(location.getTime());
        if (fullTimestamp)
            time = String.valueOf(timeStr);   // full-length string with timestamp of the location
        else
            time = CompressorTools.prepareTimestamp(timeStr);
    }

    //----------------------------------------------------------------------------------------------
    public Position(String time, String longitude, String latitude) {
        this.time = time;
        this.longitude = longitude;
        this.latitude = latitude;
    }
//
//    //----------------------------------------------------------------------------------------------
//    public Position(Packet packet) {
//        List<String> vars = packet.getVars();
//        this.time = vars.get(0);
//        this.longitude = vars.get(1);
//        this.latitude = vars.get(2);
//    }


//    // Object methods override
//    //==============================================================================================
//    @Override
//    public boolean equals(Object o) {
//        if (this == o)
//            return true;
//        if (o == null || getClass() != o.getClass())
//            return false;
//
//        Position that = (Position) o;
//
//        return time == that.time;
//
//    }
//
//    //----------------------------------------------------------------------------------------------
//    @Override
//    public int hashCode() {
//        return (int) (time ^ (time >>> 32));
//    }
//
//    //----------------------------------------------------------------------------------------------
//    @Override
//    public int compareTo(@NonNull Object o) {
//        return ((Long) time).compareTo(((Position) o).time);
//    }
//

    // Getters
    //==============================================================================================
    public String getLongitude() {
        return longitude;
    }
    public String getLatitude() {
        return latitude;
    }
    public String getTime() {
        return time;
    }
}
