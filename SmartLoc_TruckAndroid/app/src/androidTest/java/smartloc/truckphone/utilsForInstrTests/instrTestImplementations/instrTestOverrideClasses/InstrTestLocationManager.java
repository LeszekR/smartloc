package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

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
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;
import static org.mockito.Mockito.spy;
import static smartloc.truckphone.globals.utils.UtilStatic.round;
import static smartloc.truckphone.testTools.MyLog.cleanName;
import static smartloc.truckphone.testTools.MyLog.shortHash;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.makeLocationGps;

/**
 * Class created to replace native {@link LocationManager} in tests.
 * <br>
 * Necessary because for unknown reason test tools prepared by Google:
 * {@link LocationManager#addTestProvider(String, boolean, boolean, boolean, boolean, boolean, boolean, boolean, int, int)},
 * {@link LocationManager#setTestProviderLocation(String, Location)}, etc fail to work on my
 * computer. Problem discussed broadly on dev forums - some devs get it working, some do not.
 * <br><br>
 * This mock-class imitates {@link LocationManager} functionality - it calls its {@link LocationListener#onLocationChanged(Location)}
 * at regular intervals with new {@link Location}.
 * <br><br>
 * In an attempt to make tests more readable two core methods of <tt>LocationManager</tt>  here
 * have been named similarly, although trimmed from redundant args:
 * <br>{@link InstrTestLocationManager#tRequestLocationUpdates(long, LocationListener)},
 * <br>{@link InstrTestLocationManager#tRemoveUpdates(LocationListener)}.
 * <br><br>
 */
public class InstrTestLocationManager implements ILocationManagerWrapper {

    private final String TAG = getClass().getSimpleName() + "@" + shortHash(this);

    // TIMER version .............................
//    private Timer timer = null;
//    private TimerTask timerTask;

    // HANDLER version ...........................
    private volatile Handler handler;
    private Runnable runnable;
    @Getter private volatile boolean keepRunning = false;
    private volatile boolean hasRunnable = false;
    private volatile long interval = 66;

    private volatile ArrayList<LocationListener> listenerArr = new ArrayList<>();
    private volatile ConcurrentLinkedQueue<Location> locationQueue = null;

    public final double mockLat = 52.0;
    public final double mockLon = 18.0;
    public final long mockTime = 500L;
    public final Location mockLocation = makeLocationGps(mockLat, mockLon, mockTime);

    private double latSimulated, lonSimulated, latIncrement, lonIncrement;
    private long timeSimulated;
    private boolean simulate = false;
    private String providerSimulated;

    private long stopTime = 0;
    private long startRunTasksTime;

    private static InstrTestLocationManager instance = null;

    public static InstrTestLocationManager getInstance() {
        if (instance == null) {
            instance = spy(new InstrTestLocationManager());
            instance.makeRunnable();
        }
        return instance;
    }

    public InstrTestLocationManager() {
//        HandlerThread thread = new HandlerThread("mock_loc_manager");
//        thread.start();
//        handler = new Handler(thread.getLooper());
        if (Looper.myLooper() == null)
            Looper.prepare();
        handler = new Handler();
    }

    void makeRunnable() {
        runnable = this::sendNewLocation;
    }

    public boolean isRunning() {
        return !keepRunning && !hasRunnable;
    }

    public void activateDefaultLatSimulation() {
        setSimulation(LocationManager.GPS_PROVIDER,
                mockLat, mockLon, mockTime,
                0.01, 0.02);
    }

    public void setSimulation(@NotNull String providerSimulated,
                              double latStart, double lonStart, long timeStart,
                              double latIncrement, double lonIncrement) {

        this.providerSimulated = providerSimulated;

        latSimulated = latStart;
        lonSimulated = lonStart;
        timeSimulated = timeStart;

        this.latIncrement = latIncrement;
        this.lonIncrement = lonIncrement;

        simulate = true;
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

    public void tRequestLocationUpdates(long interval, @NotNull LocationListener listener) {
        if (!listenerArr.contains(listener))
            listenerArr.add(listener);
        MyLog.d(TAG, "*** LOCATING_REQUEST_LOC_UPDATES: " + cleanName(listener) + " " + " " + (stopTime == 0 ? 0 : (System.currentTimeMillis() - stopTime)) + " ms, nListeners = " + listenerArr.size() + " ***");
        startLoop(interval, listener);
    }

    public void tRemoveUpdates(@NotNull LocationListener listener) {
        stopTime = System.currentTimeMillis();
        stopLoop(listener);
        listenerArr.remove(listener);
        MyLog.d(TAG, "*** LOCATING_REMOVE_UPDATES: " + cleanName(listener) + " nListeners = " + listenerArr.size() + " ***");
    }

    private void startLoop(long interval, @NotNull LocationListener listener) {
        this.interval = interval;
        keepRunning = true;

        MyLog.d(TAG, "*** LOCATING_START: " + cleanName(listener) + " - interval = " + interval + /*", keepRunning = " + keepRunning +*/ " ***");

        // HANDLER version ...........................
        postRunnable(interval);

        // TIMER version .............................
        // https://docs.oracle.com/javase/8/docs/api/java/util/Timer.html
        // public Timer(boolean isDaemon)
        // isDaemon - true if the associated thread should run as a daemon.
        //
        // Creates a new timer whose associated thread may be specified to run as a daemon.
        // A daemon thread is called for if the timer will be used to schedule repeating
        // "maintenance activities", which must be performed as long as the application is running,
        // but should not prolong the lifetime of the application.
//        timer = new Timer();
//        timerTask = makeTimerTask();
//        timer.schedule(timerTask, interval, interval);

    }

    private void stopLoop(@NotNull LocationListener listener) {
        stopTime = System.currentTimeMillis();
        MyLog.d(TAG, "*** LOCATING_STOP: " + cleanName(listener) + " " + " ***");

        // HANDLER version ...........................
        keepRunning = false;
        MyLog.d(TAG, "*** LOCATING_REMOVE_RUNNABLE ***");
        stopRunnable();

        // TIMER version .............................
//        if (timer == null && timerTask == null)
//            return;
//
//        if (timer != null)
//            timer.cancel();
//
//        if (timerTask != null)
//            timerTask.cancel();
//
//        timerTask = null;
//        timer = null;
    }

//    @NotNull
//    private TimerTask makeTimerTask() {
//        return new TimerTask() {
//            boolean looperPrepared;
//
//            @Override
//            public void run() {
//                if (!keepRunning)
//                    return;
//
//                if (!looperPrepared) {
//                    looperPrepared = true;
//                    Looper.prepare();
//                }
//                sendNewLocation();
//            }
//        };
//    }

    synchronized void sendNewLocation() {
//        MyLog.d(TAG, "*** LOCATING_SEND_LOCATION - interval = " + interval + ", keepRunning = " + keepRunning + " ***");
        hasRunnable = false;
        if (!keepRunning)
            return;

        // TODO test-cleanup: if necessary - this is just test implementation
        startRunTasksTime = System.currentTimeMillis();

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

        // run tasks with the location
        for (LocationListener listener : listenerArr)
            listener.onLocationChanged(location);

        // HANDLER version ...........................
        // if listener.onLocationChanged() fired restart of the timer then here
        // hasRunnable = true, meaning next run has already been posted (possibly with new interval)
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

    private Location getNextSimulatedLocation() {
        latSimulated = round(latSimulated + latIncrement, 3);
        lonSimulated = round(lonSimulated + lonIncrement, 3);

        final Location location = new Location(providerSimulated);
        location.setLatitude(latSimulated);
        location.setLongitude(lonSimulated);
        location.setTime(System.currentTimeMillis());

        return location;
    }

    @Override
    @RequiresPermission(anyOf = {ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION})
    public void requestLocationUpdates(String provider, long minTime, float minDistance, LocationListener listener) {
        tRequestLocationUpdates(minTime, listener);
    }

    @Override
    @RequiresPermission(anyOf = {ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION})
    public void requestLocationUpdates(String provider, long minTime, float minDistance, LocationListener listener, Looper looper) {
        tRequestLocationUpdates(minTime, listener);
    }

    @Override
    public void removeUpdates(LocationListener listener) {
        tRemoveUpdates(listener);
    }

    @Override
    public boolean isProviderEnabled(String provider) {
        for (LocationListener listener : listenerArr)
            if (provider.equals(LocationManager.GPS_PROVIDER) && listener instanceof LocReceiverGps)
                return true;
            else if (provider.equals(LocationManager.NETWORK_PROVIDER) && listener instanceof LocReceiverGps)
                return true;
        return false;
    }
}
