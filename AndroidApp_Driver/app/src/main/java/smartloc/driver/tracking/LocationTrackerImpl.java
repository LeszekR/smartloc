package smartloc.driver.tracking;

import android.content.Context;
import android.location.Location;

public class LocationTrackerImpl implements LocationTracker {
    private static volatile LocationTracker instance = null;

    private boolean isRunning;

    private LocationTrackerSingleProvider gps;
    private LocationTrackerSingleProvider network;

    private LocationTrackerImpl(Context context) {
        gps = new LocationTrackerSingleProvider(context, LocationTrackerSingleProvider.ProviderType.GPS);
        network = new LocationTrackerSingleProvider(context, LocationTrackerSingleProvider.ProviderType.Network);
    }

    public static LocationTracker getInstance(Context context) {
        if (instance == null) {
            synchronized (LocationTrackerImpl.class) {
                if (instance == null) {
                    instance = new LocationTrackerImpl(context);
                    instance.start();
                }
            }
        }
        return instance;
    }

    @Override
    public void start() {
        if (!isRunning) {
            gps.start();
            network.start();
            isRunning = true;
        }
    }

    @Override
    public void stop() {
        if (isRunning) {
            gps.stop();
            network.stop();
            isRunning = false;
        }
    }

    @Override
    public boolean hasLocation() {
        return gps.hasLocation() || network.hasLocation();
    }

    @Override
    public boolean hasPossiblyStaleLocation() {
        return gps.hasPossiblyStaleLocation() || network.hasPossiblyStaleLocation();
    }

    @Override
    public Location getLocation() {
        Location location = gps.getLocation();
        if (location != null)
            return location;
        return network.getLocation();
    }

    @Override
    public Location getPossiblyStaleLocation() {
        Location location = gps.getPossiblyStaleLocation();
        if (location != null)
            return location;
        return network.getPossiblyStaleLocation();
    }
}
