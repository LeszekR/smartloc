package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ConcurrentLinkedQueue;

import androidx.annotation.RequiresPermission;
import lombok.Getter;
import lombok.Setter;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.EInstrTestException;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;
import static org.mockito.Mockito.spy;
import static smartloc.truckphone.globals.utils.UtilStatic.round;
import static smartloc.truckphone.testTools.MyLog.bracedName;
import static smartloc.truckphone.testTools.MyLog.cleanName;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.locationToString;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeLocationGps;

/**
 * Class created to replace native {@link LocationManager} in tests.
 * <br>
 * Necessary because for unknown reason test tools prepared by Google:
 * {@link LocationManager#addTestProvider(String, boolean, boolean, boolean, boolean, boolean, boolean, boolean, int, int)},
 * {@link LocationManager#setTestProviderLocation(String, Location)}, etc fail to work on my
 * computer. Problem discussed broadly on dev forums - some devs get it working, some do not.
 * <br><br>
 * This mock-class imitates {@link LocationManager} functionality - it calls its {@link LocationListener#onLocationChanged(Location)}
 * at regular intervals withSimple new {@link Location}.
 * <br><br>
 * In an attempt to make tests more readable two core methods of <tt>LocationManager</tt>  here
 * have been named similarly, although trimmed from redundant args:
 * <br>{@link InstrTestLocationManager#requestLocationUpdates(String, long, float, LocationListener)},
 * <br>{@link InstrTestLocationManager#removeUpdates(LocationListener)}.
 * <br><br>
 */
public class InstrTestLocationManager implements ILocationManagerWrapper {

    private String TAG;

    private volatile Handler handler;
    private Runnable runnable;
    @Getter private volatile boolean keepRunning = false;
    private volatile boolean hasRunnable = false;
    private volatile long interval = 66;

    private final ArrayList<LocationListener> listenerArr = new ArrayList<>();
    private volatile ConcurrentLinkedQueue<Location> locationQueue = null;

    private LocationManager realLocationManager = null;

    public final double mockLat = 52.0;
    public final double mockLon = 18.0;
    public final long mockTime = 500L;
    /**
     * Keep <tt>mockAccuracy</tt> lower than {@link Config#MIN_LOCATION_ACCURACY} for tests
     */
    public final float mockAccuracy = 1f;
    @Setter public Location mockLocation = makeLocationGps(mockLat, mockLon, mockTime, mockAccuracy);

    private double latSimulated, lonSimulated, latIncrement, lonIncrement;
    private float accSimulated, accIncrement;
    private boolean simulate = false;
    private String providerSimulated;

    private long stopTime = 0;

    private static InstrTestLocationManager spyInstance = null;

    /**
     * Creating runnable must not be done in constructor, because <tt>getInstance()</tt> returns
     * <tt>spy(InstrTestLocationManager)</tt>. If runnable were created in constructor then
     * after creating the spy, the runnable would still hold reference to original object:
     * <tt>InstrTestLocationManager</tt>, instead of the spy. Calling <tt>makeRunnable()</tt>
     * out of constructor replaces the runnable's reference to <tt>{@link InstrTestLocationManager}</tt>
     * to the <tt>spy</tt> while original object is destroyed and never accessed.
     */
    public static InstrTestLocationManager getSpyInstance() {
        if (spyInstance == null) {
            spyInstance = spy(new InstrTestLocationManager());

//            HandlerThread thread = new HandlerThread("mock_loc_manager");
//            thread.start();
//            handler = new Handler(thread.getLooper());

            if (Looper.myLooper() == null)
                Looper.prepare();
            spyInstance.handler = new Handler();

            spyInstance.runnable = spyInstance::sendNewLocation;
            spyInstance.TAG = cleanName(spyInstance);
        }
        return spyInstance;
    }

    private Location getNextSimulatedLocation() {
        final Location location = new Location(providerSimulated);
        location.setLatitude(latSimulated);
        location.setLongitude(lonSimulated);
        location.setTime(System.currentTimeMillis());
        location.setAccuracy(accSimulated);

        latSimulated = round(latSimulated + latIncrement, 3);
        lonSimulated = round(lonSimulated + lonIncrement, 3);
        accSimulated = (float) Math.max(mockAccuracy, round(accSimulated - accIncrement, 3));

        return location;
    }

    public void activateDefaultLatSimulation() {
        setSimulation(LocationManager.GPS_PROVIDER,
                mockLat, mockLon,
                0.01, 0.02);
    }

    /**
     * Simulated Locations will have:
     * <ul>
     *     <li>coordinates: starting and incrementing withSimple each simulation according to args passed
     *     here,</li>
     *     <li>time: true {@link System#currentTimeMillis()},</li>
     *     <li>accuracy: {@link InstrTestLocationManager#mockAccuracy}.</tt></li>
     * </ul>
     */
    public void setSimulation(@NotNull String providerSimulated,
                              double latStart, double lonStart,
                              double latIncrement, double lonIncrement,
                              float accuracyStart, float accuracyIncrement) {

        setSimulation(providerSimulated, latStart, lonStart, latIncrement, lonIncrement);
        accSimulated = accuracyStart;
        accIncrement = accuracyIncrement;
    }

    /**
     * Simulated Locations will have:
     * <ul>
     *     <li>coordinates: starting and incrementing withSimple each simulation according to args passed
     *     here,</li>
     *     <li>time: true {@link System#currentTimeMillis()},</li>
     *     <li>accuracy: {@link InstrTestLocationManager#mockAccuracy}.</tt></li>
     * </ul>
     */
    public void setSimulation(@NotNull String providerSimulated,
                              double latStart, double lonStart,
                              double latIncrement, double lonIncrement) {

        simulate = true;
        this.providerSimulated = providerSimulated;

        latSimulated = latStart;
        lonSimulated = lonStart;
        this.latIncrement = latIncrement;
        this.lonIncrement = lonIncrement;
        accSimulated = mockAccuracy;
        accIncrement = 0f;
    }

    public void setLocations(@NotNull String provider, @NotNull Location... locationsTab) {
        locationQueue = new ConcurrentLinkedQueue<>();
        if (locationsTab.length == 0)
            throw MException.get(EInstrTestException.LOCATION_TABLE_EMPTY, TAG);
        locationQueue.addAll(Arrays.asList(locationsTab));
    }

    public void setLocations(@NotNull String provider, @NotNull double[]... locationsTab) {
        Location[] locations = new Location[locationsTab.length];
        Location location;
        int i = 0;

        for (double[] coordinates : locationsTab)
            if (coordinates.length != 2)
                throw MException.get(EInstrTestException.LOCATION_HAS_NOT_2_COORDS, TAG);
            else {
                location = new Location(provider);
                location.setLatitude(coordinates[0]);
                location.setLongitude(coordinates[1]);
                locations[i] = location;
                i++;
            }

        setLocations(provider, locations);
    }

    @Override
    @RequiresPermission(anyOf = {ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION})
    public void requestLocationUpdates(String provider, long minTime, float minDistance, LocationListener listener) {
        if (!listenerArr.contains(listener))
            listenerArr.add(listener);
        MyLog.d(TAG, "*** LOCATING_REQUEST_LOC_UPDATES: " + bracedName(listener) + " " + " " + (stopTime == 0 ? 0 : (System.currentTimeMillis() - stopTime)) + " ms, nListeners = " + listenerArr.size() + " ***");
        startLoop(minTime, listener);
    }

    @Override
    @RequiresPermission(anyOf = {ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION})
    public void requestLocationUpdates(String provider, long minTime, float minDistance, LocationListener listener, Looper looper) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    private void startLoop(long interval, @NotNull LocationListener listener) {
//        MyLog.d(TAG, "*** LOCATING_START INSTANCE: " + bracedName(spyInstance) + " ***");
        spyInstance.interval = interval;
        keepRunning = true;

        MyLog.d(TAG, "*** LOCATING_START: " + bracedName(listener) + " - interval = " + interval + /*", keepRunning = " + keepRunning +*/ " ***");
        postRunnable(interval);
    }

    @Override
    public void removeUpdates(LocationListener listener) {
        stopTime = System.currentTimeMillis();
        stopLoop(listener);
        listenerArr.remove(listener);
        MyLog.d(TAG, "*** LOCATING_REMOVE_UPDATES: " + bracedName(listener) + " nListeners = " + listenerArr.size() + " ***");
    }

    public void stopLoop(@NotNull LocationListener listener) {
        stopTime = System.currentTimeMillis();
        MyLog.d(TAG, "*** LOCATING_STOP: " + bracedName(listener) + " " + " ***");

        // HANDLER version ...........................
        keepRunning = false;
        MyLog.d(TAG, "*** LOCATING_REMOVE_RUNNABLE ***");
        stopRunnable();
    }

    public void testCrash() {
        MyLog.d(TAG, "!!!!!!!!!!!!!!! LOCATING_SIMULATE_LOC_MANAGER_CRASH !!!!!!!!!!!!!!!");
        for (LocationListener listener : listenerArr)
            stopLoop(listener);
    }

    synchronized void sendNewLocation() {
//        MyLog.d(TAG, "*** LOCATING_SEND_LOCATION - interval = " + interval + ", keepRunning = " + keepRunning + " ***");
        hasRunnable = false;
        if (!keepRunning)
            return;

        if (listenerArr.size() == 0)
            throw MException.get(EInstrTestException.LOCATION_LISTENER_ARR_EMPTY, TAG);

        // simulate location
        Location location;
        if (locationQueue != null) {
            if (locationQueue.isEmpty())
                throw MException.get(EInstrTestException.LOCATION_QUEUE_EMPTY, TAG);
            else
                location = locationQueue.poll();
        } else if (simulate) {
            location = getNextSimulatedLocation();
        } else
            location = mockLocation;

        MyLog.d(TAG, "*** 0001: LOCATING MOCK_LOCATION: " + locationToString(location) + " ***");

        // run tasks withSimple the location
        for (LocationListener listener : listenerArr)
            listener.onLocationChanged(location);

        // HANDLER version ...........................
        // if - just called - listener.onLocationChanged() fired restart of the timer then here
        // hasRunnable = true, meaning next run has already been posted (possibly withSimple new interval)
        // so we do not schedule it again.
        if (!hasRunnable) MyLog.d(TAG, "*** LOCATING_POST_RUNNABLE ***");
        postRunnable(interval);
    }

    private void postRunnable(long interval) {
        if (hasRunnable)
            return;
        hasRunnable = true;
        handler.postDelayed(runnable, interval);
    }

    private void stopRunnable() {
        handler.removeCallbacks(runnable);
        hasRunnable = false;
    }

    @Override
    public boolean isProviderEnabled(String provider) {
        if (realLocationManager != null)
            return realLocationManager.isProviderEnabled(provider);

        for (LocationListener listener : listenerArr)
            if (provider.equals(LocationManager.GPS_PROVIDER) && listener instanceof LocReceiverGps)
                return true;
            else if (provider.equals(LocationManager.NETWORK_PROVIDER) && listener instanceof LocReceiverNet)
                return true;
        return false;
    }

    /**
     * Necessary for AppState test to check real response to GPS on / off
     */
    public void useRealLocationManager(@NotNull Context context) {
        realLocationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
    }
}
