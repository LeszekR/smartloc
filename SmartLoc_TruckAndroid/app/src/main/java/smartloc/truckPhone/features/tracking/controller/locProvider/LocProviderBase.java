package smartloc.truckPhone.features.tracking.controller.locProvider;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;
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
    private LocationManager locationManager;
    private DebugSettings debugSettings;

    @Setter private LocProvider locProvider;

    private String providerType;

    @Getter private boolean isRunning = false;
    @Getter private int lastInterval = -1;
    @Nullable private Location lastLocation = null;


    // TODO: wyrzucić po testach
    private Location testLoc;


    // CONSTRUCTOR
    //==============================================================================================
    LocProviderBase(
            @NonNull Context context,
            @NonNull Permissions permissions,
            @NonNull LocationManager locationManager,
            @NonNull String providerType,
            @NonNull DebugSettings debugSettings) {

        this.context = context;
        this.permissions = permissions;
        this.locationManager = locationManager;
        this.providerType = providerType;
        this.debugSettings = debugSettings;

        if (debugSettings.USE_FAKE_LOCATIONS) makeFakeLocation();
    }


    // PUBLIC
    //==============================================================================================
    public void startTracking(int interval) {
        // TODO see if this check can be removed once AppState.checkForTracking() is fully implemented
        if (!checkPermission())
            return;

        lastInterval = interval;

        locationManager.requestLocationUpdates(
                providerType,
                interval,
                Config.MIN_DISTANCE_CHANGE_M,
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
    void restartTracking(int interval) {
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


    // PRIVATE
    //==============================================================================================
    private boolean checkPermission() {
        // TODO when implementation of AppState and Permissions is finished then verify and adjust
        //  or maybe even remove this call to make it as small as necessary for compiler to
        //  accept in startTracking()
        return permissions.checkLocationPermissions(context);
    }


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
