package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import android.location.Location;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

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

    @Test
    public void a01_receiveMockLocation() {
        locReceiverGpsSpy.startTracking(1000);
//        verify(locReceiverGpsSpy, times(1)).onLocationChanged(any(Location.class));
        setMockLocationGps(1.0, 2.0, System.currentTimeMillis());
        timeoutMs_A = 1500;
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        joinWaitingThread(waitingThread_A);
        verify(locReceiverGpsSpy, times(1)).onLocationChanged(any());
    }

    /** SAVING POSITIONS */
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

    /** SPEEDUPTRACKING() */
    // =============================================================================================
    @Test
    public void d02_speedUpTracking__speedsUp_SavingPosition() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** SLOWDOWNTRACKING() */
    // =============================================================================================
    @Test
    public void f04_slowDownTracking__slowsDown_SavingPosition() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** STARTTASKLOOP() - STOPTASKLOOP() */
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