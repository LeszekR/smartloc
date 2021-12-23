package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import android.content.Context;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.os.Bundle;
import android.os.Looper;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTracker_StartStopSpeed_Test extends InstrTestBase_LocTracker {

    private final String TAG = getClass().getSimpleName();

    private Location location(String provider, double latitude, double longitude) {
        Location location = new Location(provider);
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setTime(System.currentTimeMillis());
        return location;
    }

    private class MLocListener implements LocationListener {

        MLocListener(){
            System.out.println("MOCK-LOCATION-LISTENER  created");
        }

        @Override
        public void onLocationChanged(Location location) {
            System.out.println("Location DELIVERED");
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
            System.out.println("Status CHANGED");
        }

        @Override
        public void onProviderEnabled(String provider) {
            System.out.println("Provider ENABLED");
        }

        @Override
        public void onProviderDisabled(String provider) {
            System.out.println("Provider DISABLED");
        }
    }

    @Test
    public void a00_testLocationManager() {
        Context context = ApplicationProvider.getApplicationContext();
        LocationManager locManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);

        try {
            locManager.removeTestProvider(LocationManager.GPS_PROVIDER);
        } catch (Exception e) {
            // no op
        }
//        locManager.addTestProvider(LocationManager.GPS_PROVIDER,
//                false, false, false, false,
//                true, true, true,
//                0, 5);
////                Criteria.NO_REQUIREMENT, Criteria.ACCURACY_FINE);
//        locManager.setTestProviderStatus(
//                LocationManager.GPS_PROVIDER, LocationProvider.AVAILABLE,
//                null, System.currentTimeMillis());
//        locManager.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true);

        try {
            locManager.removeTestProvider(LocationManager.NETWORK_PROVIDER);
        } catch (Exception e) {
            // no op
        }
        locManager.addTestProvider(LocationManager.NETWORK_PROVIDER,
                false, false, false,
                false,
                true, true, true,
                Criteria.NO_REQUIREMENT, Criteria.ACCURACY_FINE);
        locManager.setTestProviderStatus(
                LocationManager.NETWORK_PROVIDER, LocationProvider.AVAILABLE,
                null, System.currentTimeMillis());
        locManager.setTestProviderEnabled(LocationManager.NETWORK_PROVIDER, true);

        Location loc;
        final long TIME_INCR = 1020L;
        long time;

        time = System.currentTimeMillis();
        loc = makeLocationGps(1.100, 2.200, time);
//        locManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
        locManager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, loc);

        MLocListener mLocListener = new MLocListener();
        locManager.removeUpdates(mLocListener);
        for (String provider : locManager.getAllProviders())
            locManager.requestLocationUpdates(provider, 0, 0, mLocListener, Looper.myLooper());
//            locManager.requestLocationUpdates(provider, 1001L, 20f, mLocListener);

        time += TIME_INCR;
        loc = makeLocationGps(1.110, 2.210, time);
//        locManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
        locManager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, loc);

//        justBlockAndWait(3000, 200);
        waitingThread_A = justStartWaiting(3000);
        joinWaitingThread(waitingThread_A);

        time += TIME_INCR;
        loc = makeLocationGps(1.120, 2.220, time);
//        locManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
        locManager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, loc);

//        justBlockAndWait(3000, 200);
        waitingThread_A = justStartWaiting(3000);
        joinWaitingThread(waitingThread_A);
        int i = 0;
    }

    @Test
    public void a01_receiveMockLocation() {
        final long TIME_INCR = 200L;
        long time = System.currentTimeMillis();
        instrTestLocationManagerSpy.setLocations(
                LocationManager.GPS_PROVIDER,
                makeLocationGps(1.000, 2.000, time),
                makeLocationGps(1.020, 2.020, time + TIME_INCR),
                makeLocationGps(1.030, 2.030, time + TIME_INCR * 2));

        locReceiverGpsSpy.startTracking(TIME_INCR);

        timeoutMs_A = (int) (TIME_INCR * 4.5);
        System.out.println("==== test thread " + Thread.currentThread().getId() + " ==== ");
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        joinWaitingThread(waitingThread_A);
        verify(locReceiverGpsSpy, times(3)).onLocationChanged(any());
    }

    /**
     * SAVING POSITIONS
     */
    // =============================================================================================
    @Test
    public void d01_withTrackingPossible__savesPosition_AtRegularInterval() {

        // ...........................................................
        // engine_____    --i----\----\----\----  -----------
        // savePositions  --1----\----\----\----  -----------
        // releasePackets ----------------------  -----------
        //                --1-2---------------3-  -----------

        // with - 1 rep
        InstrTestUtils.prepTask(fConfig, false, 0, savePositions);
        InstrTestUtils.prepTask(fConfig, false, 0, 0, releasePackets);

        // when
        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant;
        timeoutMs_B = timeoutMs_A
                /* 2 */ + intervalSavePosSlow / 2;
        timeoutMs_C = timeoutMs_B
                /* 3 */ + timeRunTasks + intervalSavePosSlow * 3;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_C = justStartWaiting(timeoutMs_C, waitInterval);

//        shadowLocationManager.setLocationEnabled(true);
//        shadowLocationManager.setProviderEnabled(LocationManager.GPS_PROVIDER, true);
//        Location loc = new Location(LocationManager.GPS_PROVIDER);
//        loc.setLatitude(9.9);
//        loc.setAltitude(8.8);
//        shadowLocationManager.setLastKnownLocation(LocationManager.GPS_PROVIDER, loc);

        // TU PRZERWAŁEM - mock locations
        // https://docs.huihoo.com/android/4.4/training/location/location-testing.html
        // https://docs.huihoo.com/android/4.4/tools/device.html#setting-up
        // https://stackoverflow.com/questions/57557046/how-to-send-mock-location-coordinates-when-androidtest-is-running
        // https://riptutorial.com/android/example/18995/requesting-location-updates-on-a-separate-thread-using-locationmanager
        // https://medium.com/@msaudi/android-test-location-services-and-gps-with-fake-gps-data-mock-locations-in-emulators-or-real-df211de4d891
        // ITNERVALS
        // the GPS provider can't send a new location more often than once per second, and the Wi-Fi
        // provider can't send a new location more often than once every five seconds.
        // https://docs.huihoo.com/android/4.4/training/location/location-testing.html

        locTrackerSpy.enableTaskRepsUnlimited(ELocTask.SAVE_POSITION, true, true);

        // ...........
//        // TODO 0: PROWIZORKA!! replace with shadowLocationManager override rhytmically simulatingPositions !!! *******
        setMockLocationGps(1.0, 2.0, 500L);
        joinWaitingThread(waitingThread_A);
//        // TODO 0: PROWIZORKA!! replace with shadowLocationManager override rhytmically simulatingPositions !!! *******
        setMockLocationGps(1.1, 2.2, 900L);
        // ...........
        joinWaitingThread(waitingThread_B);
        // then
        // - interval is INTERVAL_SAVE_POSITIONS_SLOW
        // - SAVE_POSITIONS task is active
        // - SAVE_POSITIONS has run once
        // - RELEASE_PACKETS task is disabled
//        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());  // small loopInterval
        assertTrue(savePositions.isActive());
        assertFalse(releasePackets.isActive());
        nSavePos += 1;
        nReleasePack = 0;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        verify(waitingRoomSpy, never()).sendAllPackets(any());
        // ...........
        joinWaitingThread(waitingThread_C);
        locTrackerSpy.disableTask(ELocTask.SAVE_POSITION);
        // ...........
        // then
        // - interval is INTERVAL_SAVE_POSITIONS_SLOW
        // - SAVE_POSITIONS task is disabled
        // - SAVE_POSITIONS has run 4 times
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());  // small loopInterval
        assertFalse(savePositions.isActive());
        nSavePos += 3;
        nReleasePack = 0;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        verify(waitingRoomSpy, never()).sendAllPackets(any());
    }

    /**
     * SPEEDUPTRACKING()
     */
    // =============================================================================================
    @Test
    public void d02_speedUpTracking__speedsUp_SavingPosition() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /**
     * SLOWDOWNTRACKING()
     */
    // =============================================================================================
    @Test
    public void f04_slowDownTracking__slowsDown_SavingPosition() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /**
     * STARTTASKLOOP() - STOPTASKLOOP()
     */
    // =============================================================================================
    @Test
    public void h06_stopTaskLoop__stopsBoth_LocReceivers() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void h08_startTaskLoop__whenGPSAvailable__startsLocReceiverGPS() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void h10_startLoop__whenGPSUnavailable__startsLocReceiverNET() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}