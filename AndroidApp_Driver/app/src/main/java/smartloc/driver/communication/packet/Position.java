package smartloc.driver.communication.packet;

import android.location.Location;
import android.support.annotation.NonNull;


//==================================================================================================
public class Position implements Comparable {

    private final double longitude;
    private final double latitude;
    private final long time;


    // Constructor
    //==============================================================================================
    Position(Location location) {
        this.longitude = location.getLongitude();
        this.latitude = location.getLatitude();
        this.time = location.getTime();
    }


    // Object methods override
    //==============================================================================================
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        Position that = (Position) o;

        return time == that.time;

    }

    //----------------------------------------------------------------------------------------------
    @Override
    public int hashCode() {
        return (int) (time ^ (time >>> 32));
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public int compareTo(@NonNull Object o) {
        return ((Long) time).compareTo(((Position) o).time);
    }


    // Getters
    //==============================================================================================
    public double getLongitude() {
        return longitude;
    }
    public double getLatitude() {
        return latitude;
    }
    public long getTime() {
        return time;
    }
}
