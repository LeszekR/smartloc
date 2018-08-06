package smartloc.truckPhone.tracking;

import android.content.Context;
import android.location.Location;


/**
 * Keeps the last locations received by its objects gps and network of class {@link LocationProvider}.
 *
 * Returns the best location it has access to at given moment by trying to get it
 * 1. from gps,
 * 2. if not possible then from network
 * 3. and if reading current location is not permitted at the moment then by getting the last
 * known location from those sources.
 */
//==================================================================================================
public class LocationTracker {

    private boolean isRunning;

    private LocationProvider gps;
    private LocationProvider network;


    // CONSTRUCTOR
    //==============================================================================================
    public LocationTracker(Context context) {
        gps = new LocationProvider(context, LocationProvider.ProviderType.GPS);
        network = new LocationProvider(context, LocationProvider.ProviderType.Network);
        isRunning = false;
    }


    // PUBLIC (LOCATION TRACKER implementation)
    //==============================================================================================
    public void start() {
        if (!isRunning) {
            gps.start();
            network.start();
            isRunning = true;
        }
    }

    //----------------------------------------------------------------------------------------------
    public void stop() {
        if (isRunning) {
            gps.stop();
            network.stop();
            isRunning = false;
        }
    }

    //----------------------------------------------------------------------------------------------
    public Location getLocation() {
        Location location = gps.getLocation();
        if (location != null)
            return location;
        return network.getLocation();
    }

    //----------------------------------------------------------------------------------------------
    public Location getPossiblyStaleLocation() {
        Location location = gps.getPossiblyStaleLocation();
        if (location != null)
            return location;
        return network.getPossiblyStaleLocation();
    }

    //----------------------------------------------------------------------------------------------
    public boolean hasLocation() {
        return gps.hasLocation() || network.hasLocation();
    }

    //----------------------------------------------------------------------------------------------
    public boolean hasPossiblyStaleLocation() {
        return gps.hasPossiblyStaleLocation() || network.hasPossiblyStaleLocation();
    }


    // GETTERS
    //==============================================================================================
    public boolean isRunning() {
        return isRunning;
    }
}
