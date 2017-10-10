package smartloc.driver.tracking.trackingTools;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.support.v4.app.ActivityCompat;


/**
 * Retrieves location from Android and stores it for later use by {@link LocationTracker}.
 *
 * If getting current location is not permitted - has method for getting the last known
 * location: (@link {@link LocationTrackerProvider#getPossiblyStaleLocation()}
 */
//==================================================================================================
class LocationTrackerProvider implements LocationListener {

    private static final int MIN_DISTANCE_CHANGE = 10; // meters // TODO: Change to global
//    private static final int MIN_TIME_BETWEEN_UPDATES = 1000 * 60; // 1 minute // TODO: Change to global
    private static final int MIN_TIME_BETWEEN_UPDATES = 1000 * 5; // TODO: Change to after testing

    private LocationManager locationManager;
    private String provider;
    private Location lastLocation;
    private long lastTime;
    private boolean isRunning;
    private Context context;


    //----------------------------------------------------------------------------------------------
    enum ProviderType {Network, GPS}


    // CONSTRUCTOR
    //==============================================================================================
    LocationTrackerProvider(Context context, ProviderType type) {
        this.context = context;
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        provider = (type == ProviderType.Network) ? LocationManager.NETWORK_PROVIDER : LocationManager.GPS_PROVIDER;
    }


    //----------------------------------------------------------------------------------------------
    public void start() {
        if (!isRunning && !checkPermission()) {
            locationManager.requestLocationUpdates(
                    provider,
                    MIN_TIME_BETWEEN_UPDATES,
                    MIN_DISTANCE_CHANGE,
                    this);

            lastLocation = null;
            lastTime = 0;
            isRunning = true;
        }
    }

    //----------------------------------------------------------------------------------------------
    public void stop() {
        if (isRunning && !checkPermission()) {
            locationManager.removeUpdates(this);
            isRunning = false;
        }
    }

    //----------------------------------------------------------------------------------------------
    public boolean hasLocation() {
        return lastLocation != null &&
                System.currentTimeMillis() - lastTime <= 5 * MIN_TIME_BETWEEN_UPDATES;
    }

    //----------------------------------------------------------------------------------------------
    public boolean hasPossiblyStaleLocation() {
        return !checkPermission() &&
                (lastLocation != null || locationManager.getLastKnownLocation(provider) != null);
    }

    //----------------------------------------------------------------------------------------------
    public Location getLocation() {
        if (hasLocation())
            return lastLocation;

        return null;
    }

    //----------------------------------------------------------------------------------------------
    public Location getPossiblyStaleLocation() {
        if (lastLocation != null)
            return lastLocation;

        if (checkPermission())
            return null;

        return locationManager.getLastKnownLocation(provider);
    }


    // LOCATION LISTENER
    //==============================================================================================
    /** Android interface intended to implement app reaction to the phone location change.
     *
     * It keeps {@link LocationTrackerProvider#lastLocation} constantly updated to the newest
     * location calculated by Android.
     */
    @Override
    public void onLocationChanged(Location location) {
        long now = System.currentTimeMillis();
        lastLocation = location;
        lastTime = now;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onStatusChanged(String s, int i, Bundle bundle) {}
    @Override
    public void onProviderEnabled(String s) {}
    @Override
    public void onProviderDisabled(String s) {}


    // PRIVATE
    //==============================================================================================
    private boolean checkPermission() {

        int accessFineLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
        boolean accessFineGranted = accessFineLoc != PackageManager.PERMISSION_GRANTED;

        int accessCoarseLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION);
        boolean accessCoarseGranted = accessCoarseLoc != PackageManager.PERMISSION_GRANTED;

        return  accessFineGranted && accessCoarseGranted;
    }
}
