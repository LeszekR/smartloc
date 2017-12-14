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

import smartloc.driver.config.Config;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;
// TODO: wyrzucić po testach ***********************


/**
 * Retrieves location from Android and stores it for later use by {@link LocationTracker}.
 * <p>
 * If getting current location is not permitted - has method for getting the last known
 * location: (@link {@link LocationTrackerProvider#getPossiblyStaleLocation()}
 */
//==================================================================================================
class LocationTrackerProvider implements LocationListener {

    //private static final int MIN_DISTANCE_CHANGE_M = 10; // meters // TODO: Change to global
    //    private static final int MIN_BETWEEN_LOCATION_READSAVE_MS = 1000 * 60; // 1 minute // TODO: Change to global
    //private static final int MIN_BETWEEN_LOCATION_READSAVE_MS = 1000 * 5; // TODO: Change to after testing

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
        testLoc.setLongitude(0.0);
        testLoc.setLatitude(18.0);
        // TODO: wyrzucić po testach **************************
    }


    // PUBLIC
    //==============================================================================================
    public void start() {
        // TODO: wyjaśnić z Piotrem dlaczego warunki checkPermission() są tu ustawione na zaprzeczeniach...
        // TODO: ...jeżeli to ma sens to przywrócić wykomentowany if
//        if (!isRunning && !checkPermission()) {
        if (!isRunning && checkPermission()) {
            locationManager.requestLocationUpdates(
                    provider,
                    Config.MIN_BETWEEN_LOCATION_READSAVE_MS,
                    Config.MIN_DISTANCE_CHANGE_M,
                    this);

            lastLocation = null;
            lastTime = 0;
            isRunning = true;
        }
    }

    //----------------------------------------------------------------------------------------------
    public void stop() {
        // TODO: wyjaśnić z Piotrem dlaczego warunki checkPermission() są tu ustawione na zaprzeczeniach...
        // TODO: ...jeżeli to ma sens to przywrócić wykomentowany if
        // todo: wyjaśnieć z Piotrem po co sprawdzać permission przy zatrzymywaniu serwisu - jesli działa tzn. że permission jest
//        if (isRunning && !checkPermission()) {
        if (isRunning && checkPermission()) {
            locationManager.removeUpdates(this);
            isRunning = false;
        }
    }

    //----------------------------------------------------------------------------------------------
    public Location getLocation() {

        // TODO: wyrzucić po testach **************************
        lastTime = System.currentTimeMillis();
//        long newTime = testLoc.getTime() + (long) (Math.random() * 12000);
        long newTime = System.currentTimeMillis() / 1000;
        double newLng = testLoc.getLongitude() + (0.5 - Math.random()) / 10 * (Math.random() > 0.3 ? 1 : -1);
        double newLat = testLoc.getLatitude() + (0.6 - Math.random()) / 10;
        testLoc.setTime(newTime);
        testLoc.setLongitude(newLng);
        testLoc.setLatitude(newLat);
        lastLocation = testLoc;
        // TODO: wyrzucić po testach **************************

        // TODO: odkomentować po testach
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

    //----------------------------------------------------------------------------------------------
    public boolean hasLocation() {
        return lastLocation != null &&
                System.currentTimeMillis() - lastTime <= 5 * Config.MIN_BETWEEN_LOCATION_READSAVE_MS;
    }

    //----------------------------------------------------------------------------------------------
    public boolean hasPossiblyStaleLocation() {
        // TODO: wyjaśnić z Piotrem dlaczego warunki checkPermission() są tu ustawione na zaprzeczeniach...
        // TODO: ...jeżeli to ma sens to przywrócić wykomentowany if
//        return !checkPermission() &&
        return checkPermission() &&
                (lastLocation != null || locationManager.getLastKnownLocation(provider) != null);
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

        lastLocation = location;
        lastTime = System.currentTimeMillis() / 1000;

        LocationReadSave_receiver.saveCurrentLocation();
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
        // TODO: wyjaśnić z Piotrem dlaczego warunki są tu ustawione na zaprzeczeniach
//        int accessFineLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
//        boolean accessFineGranted = accessFineLoc != PackageManager.PERMISSION_GRANTED;
//
//        int accessCoarseLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION);
//        boolean accessCoarseGranted = accessCoarseLoc != PackageManager.PERMISSION_GRANTED;
//
//        return accessFineGranted && accessCoarseGranted;

        // TODO: jesli Piotr uzasadni rozwiązanie wykoemntowane powyżej - przywrócić je, a poniższe wyrzucić
        int accessFineLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
        boolean accessFineGranted = accessFineLoc == PackageManager.PERMISSION_GRANTED;

        int accessCoarseLoc = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION);
        boolean accessCoarseGranted = accessCoarseLoc == PackageManager.PERMISSION_GRANTED;

        return accessFineGranted && accessCoarseGranted;
    }
}
