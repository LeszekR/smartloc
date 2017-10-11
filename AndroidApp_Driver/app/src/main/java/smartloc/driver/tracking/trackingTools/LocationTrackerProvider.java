package smartloc.driver.tracking.trackingTools;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.support.v4.app.ActivityCompat;

// TODO: wyrzucić po testach ***********************

import smartloc.driver.utils.MyLog;
// TODO: wyrzucić po testach ***********************


/**
 * Retrieves location from Android and stores it for later use by {@link LocationTracker}.
 * <p>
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

    // TODO: wyrzucić po testach **************************
    static private Location testLoc;
    // TODO: wyrzucić po testach **************************


    //----------------------------------------------------------------------------------------------
    enum ProviderType {
        Network, GPS
    }


    // CONSTRUCTOR
    //==============================================================================================
    LocationTrackerProvider(Context context, ProviderType type) {
        this.context = context;
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        provider = (type == ProviderType.Network) ? LocationManager.NETWORK_PROVIDER : LocationManager.GPS_PROVIDER;

        // TODO: wyrzucić po testach **************************
        testLoc = new Location("nikt");
        testLoc.setTime(1507655030);
        testLoc.setLatitude(18.571706);
        testLoc.setLongitude(0.340397);
        // TODO: wyrzucić po testach **************************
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

        // TODO: wyrzucić po testach **************************
        long newTime = testLoc.getTime() + (long) (Math.random() * 12000);
        double newLat = testLoc.getLatitude() + (0.6 - Math.random()) / 10;
        double newLng = testLoc.getLongitude() + (0.8 - Math.random()) / 10;
        testLoc.setTime(newTime);
        testLoc.setLatitude(newLat);
        testLoc.setLongitude(newLng);
        MyLog.d("testLoc ->", "time: " + testLoc.getTime() + ", lat: " + testLoc.getLatitude() + ", lng: " + testLoc.getLongitude());
        return testLoc;
        // TODO: wyrzucić po testach **************************


        // TODO: odkomentować po testach
//        if (hasLocation())
//            return lastLocation;
//
//        return null;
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
    /**
     * Android interface intended to implement app reaction to the phone location change.
     * <p>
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
    public void onStatusChanged(String s, int i, Bundle bundle) {
    }
    @Override
    public void onProviderEnabled(String s) {
    }
    @Override
    public void onProviderDisabled(String s) {
    }


    // PRIVATE
    //==============================================================================================
    private boolean checkPermission() {

        int accessFineLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
        boolean accessFineGranted = accessFineLoc != PackageManager.PERMISSION_GRANTED;

        int accessCoarseLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION);
        boolean accessCoarseGranted = accessCoarseLoc != PackageManager.PERMISSION_GRANTED;

        return accessFineGranted && accessCoarseGranted;
    }
}
