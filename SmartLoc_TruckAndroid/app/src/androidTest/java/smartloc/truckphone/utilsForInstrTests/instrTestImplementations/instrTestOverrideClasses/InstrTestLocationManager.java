package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Handler;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentLinkedQueue;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;

import static org.mockito.Mockito.spy;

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
public class InstrTestLocationManager {

    private final String TAG = getClass().getSimpleName();

    private Timer timer = null;
    private TimerTask timerTask;
    private final Handler handler = new Handler();
    private Runnable runnable;
    private boolean keepRunning = false;

    protected ArrayList<LocationListener> listenerArr = new ArrayList<>();
    protected ConcurrentLinkedQueue<Location> locationQueue = new ConcurrentLinkedQueue<>();

    private static InstrTestLocationManager instance;

    public static InstrTestLocationManager getInstance() {
        if (instance == null)
            instance = spy(new InstrTestLocationManager());
        return instance;
    }

    public void setLocations(@NotNull String provider, double[]... locationsTab) {
        locationQueue.clear();
        if (locationsTab.length == 0)
            return;

        Location location;
        for (double[] locationPair : locationsTab)
            if (locationPair.length != 2)
                throw MException.get(EInstrTestException.LOCATION_HAS_NOT_2_COORDS, TAG);
            else {
                location = new Location(provider);
                location.setLatitude(locationPair[0]);
                location.setLongitude(locationPair[1]);
                locationQueue.add(location);
            }
    }

    public void setLocations(@NotNull String provider, Location... locationsTab) {
        locationQueue.clear();
        if (locationsTab.length == 0)
            return;

        locationQueue.addAll(Arrays.asList(locationsTab));
    }

    public void tRequestLocationUpdates(long minTime, @NotNull LocationListener listener) {
        listenerArr.add(listener);
        startLoop(minTime);
    }

    public void tRemoveUpdates(LocationListener listener) {
        stopLoop();
        listenerArr.remove(listener);
    }

    private void startLoop(long interval) {
//        // https://docs.oracle.com/javase/8/docs/api/java/util/Timer.html
//        // public Timer(boolean isDaemon)
//        // isDaemon - true if the associated thread should run as a daemon.
//        //
//        // Creates a new timer whose associated thread may be specified to run as a daemon.
//        // A daemon thread is called for if the timer will be used to schedule repeating
//        // "maintenance activities", which must be performed as long as the application is running,
//        // but should not prolong the lifetime of the application.
//        timer = new Timer();
//        timerTask = makeTimerTask();
//        timer.schedule(timerTask, interval, interval);

        keepRunning = true;
        runnable = new Runnable() {
            @Override
            public void run() {
                sendNewLocation();
                if (keepRunning)
                    handler.postDelayed(this, interval);
            }
        };
        handler.postDelayed(runnable, interval);
        System.out.println("==== startLoop THREAD " + Thread.currentThread().getId() + "====");
    }

    private void stopLoop() {
        keepRunning = false;
        runnable = null;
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
//            @Override
//            public void run() {
//                sendNewLocation();
//            }
//        };
//    }

    private void sendNewLocation() {
        System.out.println("==== InstrTestLocationManager THREAD " + Thread.currentThread().getId() + "====");
        if (listenerArr.size() == 0)
            throw MException.get(EInstrTestException.LOCATION_LISTENER_ARR_EMPTY, TAG);
//        if (listenerArr.size() > 1)
//            throw MException.get(EInstrTestException.LOCATION_LISTENER_ARR_TOO_MANY, TAG);
        if (locationQueue.isEmpty())
            throw MException.get(EInstrTestException.LOCATION_QUEUE_EMPTY, TAG);

        final Location location = locationQueue.poll();

        for (LocationListener listener : listenerArr)
            listener.onLocationChanged(location);
    }
}
