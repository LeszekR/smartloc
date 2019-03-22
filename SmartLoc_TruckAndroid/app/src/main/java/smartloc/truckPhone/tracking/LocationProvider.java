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
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.utils.debugTools.DebugSettings;

import static android.content.Context.LOCATION_SERVICE;


/**
 * Retrieves location from Android and stores it for later use by {@link LocationTracker}.
 * <p>
 * If getting current location is not permitted - has method for getting the last known
 * location: (@link {@link LocationProvider#getPossiblyStaleLocation()}
 */
//==================================================================================================
class LocationProvider implements LocationListener {

    //private static final int MIN_DISTANCE_CHANGE_M = 10; // meters // TODO: Change to global
    //    private static final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 60; // 1 minute // TODO: Change to global
    //private static final int LOCATION_READSAVE_INTERVAL_MS = 1000 * 5; // TODO: Change to after testing

    private LocationManager locationManager;
    private String provider;
    @Nullable
    private Location lastLocation;
    private long lastTimeMs;
    private boolean isRunning;
    private Context context;

    // TODO: wyrzucić po testach **************************
    private Location testLoc;
    // TODO: wyrzucić po testach **************************


    //----------------------------------------------------------------------------------------------
    enum ProviderType {
        Network, GPS
    }


    // CONSTRUCTOR
    //==============================================================================================
    LocationProvider(Context context, ProviderType type) {
        this.context = context;
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        provider = (type == ProviderType.Network) ? LocationManager.NETWORK_PROVIDER : LocationManager.GPS_PROVIDER;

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
        // TODO: wyjaśnić z Piotrem dlaczego warunki checkPermission() są tu ustawione na zaprzeczeniach...
        // TODO: ...jeżeli to ma sens to przywrócić wykomentowany if
//        if (!isRunning && !checkPermission()) {
        if (!isRunning && checkPermission()) {

            locationManager.requestLocationUpdates(
                    provider,
                    Config.LOCATION_READSAVE_INTERVAL_MS,
                    Config.MIN_DISTANCE_CHANGE_M,
                    this);

            lastLocation = null;
            lastTimeMs = 0;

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
    @Nullable
    public Location getLocation() {

        // TODO: wyrzucić po testach **************************
        if (DebugSettings.USE_FAKE_LOCATIONS) {
            lastTimeMs = System.currentTimeMillis();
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
    @Nullable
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
                System.currentTimeMillis() - lastTimeMs <= 5 * Config.LOCATION_READSAVE_INTERVAL_MS;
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
     * It keeps {@link LocationProvider#lastLocation} constantly updated to the newest
     * location calculated by Android.
     */
    @Override
    public void onLocationChanged(Location location) {

        lastLocation = location;
        lastTimeMs = System.currentTimeMillis();

        LocationReadSave.saveCurrentLocation();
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

    //----------------------------------------------------------------------------------------------
    public boolean isGpsOn() {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }
}
