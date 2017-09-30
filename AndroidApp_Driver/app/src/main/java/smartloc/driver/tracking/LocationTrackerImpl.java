package smartloc.driver.tracking;

import android.content.Context;
import android.location.Location;


/**
 * Keeps the last locations received by its objects gps and network of class {@link LocationTrackerSingleProvider}.
 *
 * Returns the best location it has access to at given moment by trying to get it
 * 1. from gps,
 * 2. if not possible then from network
 * 3. and if reading current location is not permitted at the moment then by getting the last
 * known location from those sources.
 */
//==================================================================================================
public class LocationTrackerImpl implements LocationTracker {
    private boolean isRunning;

    private LocationTrackerSingleProvider gps;
    private LocationTrackerSingleProvider network;


    // CONSTRUCTOR
    //==============================================================================================
    public LocationTrackerImpl(Context context) {
        gps = new LocationTrackerSingleProvider(context, LocationTrackerSingleProvider.ProviderType.GPS);
        network = new LocationTrackerSingleProvider(context, LocationTrackerSingleProvider.ProviderType.Network);
    }


    // PUBLIC (LOCATION TRACKER implementation)
    //==============================================================================================
    @Override
    public void start() {
        if (!isRunning) {
            gps.start();
            network.start();
            isRunning = true;
        }
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void stop() {
        if (isRunning) {
            gps.stop();
            network.stop();
            isRunning = false;
        }
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public Location getLocation() {
        Location location = gps.getLocation();
        if (location != null)
            return location;
        return network.getLocation();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public Location getPossiblyStaleLocation() {
        Location location = gps.getPossiblyStaleLocation();
        if (location != null)
            return location;
        return network.getPossiblyStaleLocation();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public boolean hasLocation() {
        return gps.hasLocation() || network.hasLocation();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public boolean hasPossiblyStaleLocation() {
        return gps.hasPossiblyStaleLocation() || network.hasPossiblyStaleLocation();
    }
}
