package smartloc.truckPhone.features.tracking.controller.loc_provider;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import smartloc.truckPhone.info.infoForServer.EventTaskRunner;
import smartloc.truckPhone.features.tracking.controller.locTaskRunner.LocTaskRunner;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.utils.debugTools.DebugSettings;


/**
 * Retrieves location from Android and stores it for later use by {@link LocTracker}.
 */
//==================================================================================================
class LocProviderBase implements LocationListener {

    private Context context;
    private Permissions permissions;
    private LocTaskRunner locTaskRunner;
    private LocationManager locationManager;
    private EventTaskRunner eventTaskRunner;

    private String providerType;

    @Getter
    private boolean isRunning = false;
    @Getter
    private int lastInterval = -1;
    @Nullable
    private Location lastLocation = null;

    //    private long lastTimeMs = 0;

    // TODO: wyrzucić po testach **************************
    private Location testLoc;
    // TODO: wyrzucić po testach **************************


    // CONSTRUCTOR
    //==============================================================================================
    LocProviderBase(
            @NonNull Context context,
            @NonNull Permissions permissions,
            @NonNull LocTaskRunner locTaskRunner,
            @NonNull LocationManager locationManager,
            @NonNull EventTaskRunner eventTaskRunner,
            @NonNull String providerType) {

        this.context = context;
        this.permissions = permissions;
//        this.locTracker= locTracker;
        this.locTaskRunner = locTaskRunner;
        this.locationManager = locationManager;
        this.eventTaskRunner = eventTaskRunner;
        this.providerType = providerType;

//        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
//        provider = (providerType == ProviderType.NETWORK_LOCATOR) ? LocationManager.NETWORK_PROVIDER : LocationManager.GPS_PROVIDER;

        // TODO: wyrzucić po testach **************************
        testLoc = new Location("nikt");
        testLoc.setTime(System.currentTimeMillis() / 1000);
        testLoc.setLongitude(18.589007);
        testLoc.setLatitude(54.403768);
        // TODO: wyrzucić po testach **************************
    }


    // PUBLIC
    //==============================================================================================
    public void startTracking(int interval) {
        lastInterval = interval;

        if (!isRunning && checkPermission()) {

            locationManager.requestLocationUpdates(
                    providerType,
                    interval,
                    Config.MIN_DISTANCE_CHANGE_M,
                    this);

            isRunning = true;
        }
    }

    //----------------------------------------------------------------------------------------------
    public void stopTracking() {
//        if (checkPermission() && isRunning) {
        if (isRunning) {
            locationManager.removeUpdates(this);
            isRunning = false;
        }
    }

    //----------------------------------------------------------------------------------------------
    public void restartTracking (int interval) {
        stopTracking();
        startTracking(interval);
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
        assert lastLocation != null;
        boolean isFreshEnough =
                System.currentTimeMillis() - lastLocation.getTime() < Config.MAX_WAIT_FOR_NEW_LOCATION_MS;
        return lastLocation != null && isFreshEnough;
    }


    // LOCATION LISTENER
    //==============================================================================================
    /** Android interface intended to implement app reaction to the phone location change. <p>
     * It keeps {@link LocProviderBase#lastLocation} constantly updated to the newest
     * location calculated by Android. */
    @Override
    public void onLocationChanged(Location location) {
        lastLocation = location;
        locTaskRunner.runAllFreshLocTasks(location);
        eventTaskRunner.runAllFreshLocTasks(location);
    }

    //Y----------------------------------------------------------------------------------------------
    @Override
    public void onStatusChanged(String s, int i, Bundle bundle) {}
    @Override
    public void onProviderEnabled(String s) {}
    @Override
    public void onProviderDisabled(String s) {}


    // PRIVATE
    //==============================================================================================
    private boolean checkPermission() {
        return permissions.checkLocationPermissions(context);
    }
}
