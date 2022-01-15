package smartloc.truckphone.features.tracking.controller.locReceiver;

import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.testTools.DebugSettings;
import smartloc.truckphone.testTools.MyLog;

/**
 * Retrieves location from Android and passes it immediately to {@link LocTracker} via
 * <tt>{@link LocReceiver}</tt> in its <tt>{@link TaskRunnerEngine#runListenerTasks(Object)}}</tt>.
 * <br><br>Must be implemented with the use
 * of Android <tt>{@link LocationManager}</tt>.
 */
abstract class LocReceiverBase implements LocationListener {


    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    protected Main main;
    protected Config config;
    private final UtilsTime utilsTime;
    protected Permissions permissions;
    protected final ILocationManagerWrapper locationManager;  // protected for tests only
    private final DebugSettings debugSettings;

    @Setter private LocReceiver locReceiver;

    protected final String providerType;

//    /**
//     * ONLY CREATED FOR TESTS (replacing simple read of <tt>providerType</tt>)
//     * <br><br>
//     * Override this in Robolectric test implementation. Create <tt>roboTestProviderIndex</tt> there,
//     * increment it in each call to <tt>stopTracking</tt> and add <tt>roboTestProviderIndex</tt> to
//     * <tt>providerType</tt> in this method override to make the implementation get new
//     * <tt>providerType</tt> after each call to Robolectric's <tt>ShadowLocationManager.removeUpdates()</tt>.
//     * <br><br>
//     * This provides workaround enabling repeated sequence of removeUpdates -> requestUpdates in Robolectric
//     * ShadowLocationManager. Necessary since Robolectric after first removeUpdates(listener) never
//     * allows to register the same listener again, because ShadowLocationManager.removedLocationListeners
//     * is never cleared - any listener once put there is always removed again before simulateLocation.
//     * <br><br>
//     * HOW TO USE: increment <tt>testProviderIndex</tt> in {@link LocReceiverBase} test implementation
//     * before each call to LocationManager.removeUpdates(). Then at next call to
//     * LocationManager.requestLocationUpdates() this implementation will be recognized as new for
//     * ShadowLocationManager and will be registered.
//     * <br><br>
//     * See implementation of {@link LocReceiverBase#startTracking(long)} here.
//     * <br><br>
//     */
//    @NotNull
//    public String getProvider() {
//        return providerType;
//    }

    @Getter private boolean isRunning = false;
    @Getter private long lastInterval = -1;
    @Nullable private Location lastLocation = null;

    // TODO 0: probably get last location fusedLocationClient? read and decide: https://developer.android.com/training/location/retrieve-current
    // TODO 0: probably use fusedLocationClient? read and decide:  https://developer.android.com/training/location/request-updates


    // ABSTRACT
    //==============================================================================================

    /**
     * This method with name "checkPermission" is required by compiler to accept call to
     * LocationManager.requestLocationUpdates()
     */
    protected abstract boolean checkPermission();


    // CONSTRUCTOR
    //==============================================================================================
    LocReceiverBase(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull UtilsTime utilsTime,
            @NonNull Permissions permissions,
            @NotNull ILocationManagerWrapper locationManager,
            @NonNull String providerType,
            @NonNull DebugSettings debugSettings) {

        this.main = main;
        this.config = config;
        this.utilsTime = utilsTime;
        this.permissions = permissions;
        this.locationManager = locationManager;
        this.providerType = providerType;
        this.debugSettings = debugSettings;

        if (debugSettings.USE_FAKE_LOCATIONS) makeFakeLocation();
    }


    // PUBLIC
    //==============================================================================================
    public void startTracking(long interval) {
        // TODO 9: see if this check can be removed once AppState.checkForTracking() is fully implemented
        /* Method with name "checkPermission" is required by compiler to accept call to
         * LocationManager.requestLocationUpdates()
         */
        if (!checkPermission())
            return;

        lastInterval = interval;

        //  Threads by default do not have a message loop associated with them; to create one,
        //  call prepare() in the thread that is to run the loop, and then loop() to have it
        //  process messages until the loop is stopped.
        // https://developer.android.com/reference/android/os/Looper
        // https://stackoverflow.com/questions/32726083/how-to-know-if-looper-is-running
        if (Looper.myLooper() == null)
            Looper.prepare();

        locationManager.requestLocationUpdates(
                providerType,
                interval,
                config.MIN_DISTANCE_CHANGE_M,
                this/*,
                Looper.myLooper()*/);

        isRunning = true;
    }

    protected void stopTracking() {
        if (!isRunning)
            return;

        locationManager.removeUpdates(this);
        isRunning = false;
//        if (Looper.myLooper() != null)
//            Looper.myLooper().quit();
    }

    void restartTracking(long interval) {
        stopTracking();
        startTracking(interval);
    }

    @Nullable
    public Location getLocation() {
        if (debugSettings.USE_FAKE_LOCATIONS) setFakeLocation();
        return lastLocation;
    }


    // LOCATION LISTENER
    //==============================================================================================

    /**
     * Android interface intended to implement app reaction to the phone location change. <p>
     * It keeps {@link LocReceiverBase#lastLocation} constantly updated to the newest
     * location calculated by Android.
     */
    @Override
    public void onLocationChanged(Location location) {
        final String timeStr = location.getTime() / 100000 + "." + location.getTime() % 100000;
        MyLog.d(TAG, "SIM LOCATION: time: " + timeStr + ", lat: " + location.getLatitude() + ", lng: " + location.getLongitude());
        lastLocation = location;
        assert locReceiver != null;
        locReceiver.runLocTrackerTasks(location);
    }

    @Override
    public void onStatusChanged(String s, int i, Bundle bundle) {
    }

    @Override
    public void onProviderEnabled(String s) {
    }

    @Override
    public void onProviderDisabled(String s) {
    }


    // FOR MANUAL TESTS ONLY
    //==============================================================================================
    // TODO test-cleanup: wyrzucić po testach
    private Location testLoc;

    // TODO test-cleanup: wyrzucić po testach
    private void makeFakeLocation() {
        testLoc = new Location("nikt");
        testLoc.setTime(utilsTime.nowMillis() / 1000);
        testLoc.setLongitude(18.589007);
        testLoc.setLatitude(54.403768);
    }

    // TODO test-cleanup: wyrzucić po testach
    private void setFakeLocation() {
        //            lastTimeMs = timeNowMillis();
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
