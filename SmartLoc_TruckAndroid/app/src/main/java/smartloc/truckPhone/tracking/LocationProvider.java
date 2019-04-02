package smartloc.truckPhone.tracking;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;

import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.utils.Permissions;
import smartloc.truckPhone.utils.debugTools.DebugSettings;


/**
 * Retrieves location from Android and stores it for later use by {@link LocationTracker}.
 */
//==================================================================================================
class LocationProvider implements LocationListener {

    private LocationManager locationManager;
    private Context context;
    private String provider;

    private boolean isRunning = false;
    @Nullable private Location lastLocation = null;
//    private long lastTimeMs = 0;

    // TODO: wyrzucić po testach **************************
    private Location testLoc;
    // TODO: wyrzucić po testach **************************


    //----------------------------------------------------------------------------------------------
    enum ProviderType {
        NETWORK_LOCATOR, GPS_LOCATOR
    }


    // CONSTRUCTOR
    //==============================================================================================
    LocationProvider(Context context, ProviderType type) {
        this.context = context;
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        provider = (type == ProviderType.NETWORK_LOCATOR) ? LocationManager.NETWORK_PROVIDER : LocationManager.GPS_PROVIDER;

        // TODO: wyrzucić po testach **************************
        testLoc = new Location("nikt");
        testLoc.setTime(System.currentTimeMillis() / 1000);
        testLoc.setLongitude(18.589007);
        testLoc.setLatitude(54.403768);
        // TODO: wyrzucić po testach **************************
    }


    // PUBLIC
    //==============================================================================================
    public void start() {
        if (!isRunning && checkPermission()) {

            locationManager.requestLocationUpdates(
                    provider,
                    Config.LOCATION_READSAVE_INTERVAL_MS,
                    Config.MIN_DISTANCE_CHANGE_M,
                    this);

            isRunning = true;
        }
    }

    //----------------------------------------------------------------------------------------------
    public void stop() {
        if (checkPermission() && isRunning) {
            locationManager.removeUpdates(this);
            isRunning = false;
        }
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public Location getLocation() {

        // TODO: wyrzucić po testach **************************
        if (DebugSettings.USE_FAKE_LOCATIONS) {
//            lastTimeMs = System.currentTimeMillis();
            long newTime = testLoc.getTime() + (long) (Math.random() * 30 + 90);

            double newLat = testLoc.getLatitude();
            newLat += -0.01 + (0.5 - Math.random()) / 30 * ((Math.random() > 0.3 ? 1 : -1));

            double newLng = testLoc.getLongitude();
            newLng += -0.06 + (0.5 - Math.random()) / 30;

            testLoc.setTime(newTime);
            testLoc.setLongitude(newLng);
            testLoc.setLatitude(newLat);
            lastLocation = testLoc;
        }
        // TODO: wyrzucić po testach **************************

        if (hasLocation())
            return lastLocation;

        return null;
    }

    //----------------------------------------------------------------------------------------------
    public boolean hasLocation() {
//        long timeSinceLastRead = System.currentTimeMillis() - lastTimeMs;
//        return lastLocation != null
//                && timeSinceLastRead < Config.MAX_WAIT_FOR_NEW_LOCATION_MS;
//                && timeSinceLastRead <= 5 * Config.LOCATION_READSAVE_INTERVAL_MS;
        return lastLocation != null
                && System.currentTimeMillis() - lastLocation.getTime() < Config.MAX_WAIT_FOR_NEW_LOCATION_MS;
    }


    // LOCATION LISTENER
    //==============================================================================================
    /** Android interface intended to implement app reaction to the phone location change. <p>
     * It keeps {@link LocationProvider#lastLocation} constantly updated to the newest
     * location calculated by Android. */
    @Override
    public void onLocationChanged(Location location) {
        lastLocation = location;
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
        return Permissions.checkLocationPermissions(context);
//        int accessFineLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
//        boolean accessFineGranted = accessFineLoc == PackageManager.PERMISSION_GRANTED;
//
//        int accessCoarseLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION);
//        boolean accessCoarseGranted = accessCoarseLoc == PackageManager.PERMISSION_GRANTED;
//
//        return accessFineGranted || accessCoarseGranted;
    }

    //----------------------------------------------------------------------------------------------
    public boolean isGpsOn() {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }
}
