package smartloc.truckPhone.features.tracking.controller.locProvider;

import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.utils.debugTools.DebugSettings;


/**
 * Retrieves location from Android and passes it immediately to {@link LocTracker} via
 * <tt>{@link LocProvider}</tt> in its <tt>{@link TaskRunnerEngine#runListenerTasks(Object)}}</tt>.
 * <br><br>Must be implemented with the use of Android <tt>{@link LocationManager}</tt>.
 */
//==================================================================================================
abstract class LocProviderBase implements LocationListener {

    protected Main main;
    protected Config config;
    protected Permissions permissions;
    private LocationManager locationManager;
    private DebugSettings debugSettings;

    @Setter private LocProvider locProvider;

    private String providerType;

    @Getter private boolean isRunning = false;
    @Getter private long lastInterval = -1;
    @Nullable private Location lastLocation = null;


    // TODO: wyrzucić po testach
    private Location testLoc;


    // ABSTRACT
    //==============================================================================================
    /** This method with name "checkPermission" is required by compiler to accept call to
     * LocationManager.requestLocationUpdates()
     */
    protected abstract boolean checkPermission();


    // CONSTRUCTOR
    //==============================================================================================
    LocProviderBase(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull Permissions permissions,
            @NonNull LocationManager locationManager,
            @NonNull String providerType,
            @NonNull DebugSettings debugSettings) {

        this.main = main;
        this.config = config;
        this.permissions = permissions;
        this.locationManager = locationManager;
        this.providerType = providerType;
        this.debugSettings = debugSettings;

        if (debugSettings.USE_FAKE_LOCATIONS) makeFakeLocation();
    }


    // PUBLIC
    //==============================================================================================
    public void startTracking(long interval) {
        // TODO see if this check can be removed once AppState.checkForTracking() is fully implemented
        if (!checkPermission())
            return;

        lastInterval = interval;

        locationManager.requestLocationUpdates(
                providerType,
                interval,
                config.MIN_DISTANCE_CHANGE_M,
                this);

        isRunning = true;
    }

    //----------------------------------------------------------------------------------------------
    void stopTracking() {
        if (!isRunning)
            return;

        locationManager.removeUpdates(this);
        isRunning = false;
    }

    //----------------------------------------------------------------------------------------------
    void restartTracking(long interval) {
        stopTracking();
        startTracking(interval);
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public Location getLocation() {
        if (debugSettings.USE_FAKE_LOCATIONS) setFakeLocation();
        return lastLocation;
    }


    // LOCATION LISTENER
    //==============================================================================================
    /**
     * Android interface intended to implement app reaction to the phone location change. <p>
     * It keeps {@link LocProviderBase#lastLocation} constantly updated to the newest
     * location calculated by Android.
     */
    @Override
    public void onLocationChanged(Location location) {
        lastLocation = location;
        assert locProvider != null;
        locProvider.runLocTrackerTasks(location);
    }

    @Override
    public void onStatusChanged(String s, int i, Bundle bundle) { }
    @Override
    public void onProviderEnabled(String s) {}
    @Override
    public void onProviderDisabled(String s) {}


    // FOR MANUAL TESTS ONLY
    //==============================================================================================
    // TODO: wyrzucić po testach
    private void makeFakeLocation() {
        testLoc = new Location("nikt");
        testLoc.setTime(System.currentTimeMillis() / 1000);
        testLoc.setLongitude(18.589007);
        testLoc.setLatitude(54.403768);
    }

    // ---------------------------------------------------------------------------------------------
    // TODO: wyrzucić po testach
    private void setFakeLocation() {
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
}
