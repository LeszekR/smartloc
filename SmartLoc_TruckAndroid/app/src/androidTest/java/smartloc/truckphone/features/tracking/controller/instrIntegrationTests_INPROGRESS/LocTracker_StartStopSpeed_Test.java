package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import android.content.Context;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.os.Bundle;
import android.os.Looper;

import org.junit.Ignore;
import org.junit.Test;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.MyParentClass;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justBlockAndWait;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;


public class LocTracker_StartStopSpeed_Test extends InstrTestBase_LocTracker {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private static class MLocListener implements LocationListener {
        MLocListener() {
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
    public void myParentClass_Test() {
        final int interval = 100;
        waitingThread_A = justStartWaiting((int) (interval * 3.5), 50);

//        MyParentClass myParentClass = new MyParentClass();
        MyParentClass myParentClass = MyParentClass.getInstance();

        myParentClass.startLoop(interval);
        joinWaitingThread(waitingThread_A);
        myParentClass.stopLoop();
    }

    @Ignore("Test fails because attempts to setTestProviderLocation(), as suggested in docs, but it never works on my computer")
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
        loc = InstrTestUtils.makeLocationGps(1.100, 2.200, time);
//        locManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
        locManager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, loc);

        MLocListener mLocListener = new MLocListener();
        locManager.removeUpdates(mLocListener);
        for (String provider : locManager.getAllProviders())
            locManager.requestLocationUpdates(provider, 0, 0, mLocListener, Looper.myLooper());
//            locManager.requestLocationUpdates(provider, 1001L, 20f, mLocListener);

        time += TIME_INCR;
        loc = InstrTestUtils.makeLocationGps(1.110, 2.210, time);
//        locManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
        locManager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, loc);

//        justBlockAndWait(3000, 200);
        waitingThread_A = justStartWaiting(3000);
        joinWaitingThread(waitingThread_A);

        time += TIME_INCR;
        loc = InstrTestUtils.makeLocationGps(1.120, 2.220, time);
//        locManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
        locManager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, loc);

//        justBlockAndWait(3000, 200);
        waitingThread_A = justStartWaiting(3000);
        joinWaitingThread(waitingThread_A);
        int i = 0;
    }

    @Test
    public void a01_receiveMockLocation() {
        doNothing().when(locTrackerSpy).adjustEngineSpeedIfShould(anyBoolean(), any(), anyLong());
        doNothing().when(locTrackerSpy).adjustEngineSpeedIfShould(anyBoolean(), isNull(), anyLong());

        locReceiverGpsSpy.startTracking(intervalSavePosSlow);
        justBlockAndWait((int) (intervalSavePosSlow * 3.5), waitInterval);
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
                /* 1 */ timeRestartLocManager + delayInstant
                /* 2 */ + intervalSavePosSlow / 2;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + timeRunTasks + intervalSavePosSlow * 3;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);

        locTrackerSpy.enableTaskRepsUnlimited(ELocTask.SAVE_POSITION, true, true);

        // ...........
        joinWaitingThread(waitingThread_A);
        // then
        // - interval is INTERVAL_SAVE_POSITIONS_SLOW
        // - SAVE_POSITIONS task is active
        // - SAVE_POSITIONS has run once
        // - RELEASE_PACKETS task is disabled
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());  // small loopInterval
        assertTrue(savePositions.isActive());
        assertFalse(releasePackets.isActive());
        nSavePos += 1;
        nReleasePack = 0;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        verify(waitingRoomSpy, never()).sendAllPackets(any());
        // ...........
        joinWaitingThread(waitingThread_B);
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
     * SLOWDOWNTRACKING()
     */
    // =============================================================================================
    @Test
    public void f04_slowDownTracking__slowsDown_SavingPosition() {

        // ...........................................................
        // engine_____    --S--\--\--\-S------\------\--
        // savePositions  --1--\--\--\--------\------\--
        // releasePackets ------------------------------
        //                --1-------2--3---------------4

        // WITH
        timeoutMs_A =
                /* 1 */  timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + (intervalSavePosFast + timeRunTasks) * 2 + intervalSavePosFast / 2;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + (intervalSavePosFast + timeRunTasks);
        timeoutMs_C = timeoutMs_B
                /* 4 */ + timeRestartLocManager + (intervalSavePosSlow + timeRunTasks) * 2 + (int) (intervalSavePosSlow * 0.5);


        instrTestLocationManagerSpy.activateDefaultLatSimulation();
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(EMainTask.SLOW_DOWN_TRACKING), anyBoolean(), anyBoolean());
        InstrTestUtils.prepTask(fConfig, false, 0, savePositions);
        InstrTestUtils.prepTask(fConfig, false, 0, 0, releasePackets);


        // start tracking fast
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_C = justStartWaiting(timeoutMs_C, waitInterval);
        locTrackerSpy.speedUpTracking(fConfig.TIMEOUT_SLOW_DOWN_TRACKING);

        // ...........
        joinWaitingThread(waitingThread_A);
        // check
        // - LocTracker interval is fast
        // - task SAVE_POSITIONS is active
        // - task SAVE_POSITIONS has run 3 times
        assertEquals(intervalSavePosFast, locTrackerSpy.getLoopInterval());
        assertTrue(savePositions.isActive());
        assertFalse(releasePackets.isActive());
        nSavePos += 3;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());

        // TU PRZERWAŁEM - test fails - InstrTestLocationManager restart not working

        // WHEN
        // slow down tracking
        // ...........
        joinWaitingThread(waitingThread_B);
        locTrackerSpy.slowDownTracking();

        // THEN
        // ...........
        // check
        // - LocTracker interval is slow
        // - task SAVE_POSITIONS is active
        // - task SAVE_POSITIONS has run 4 times
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        assertTrue(savePositions.isActive());
        assertFalse(releasePackets.isActive());
        nSavePos += 1;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        // ...........
        joinWaitingThread(waitingThread_C);
        // check
        // - LocTracker interval is slow now
        // - task SAVE_POSITIONS is active
        // - task SAVE_POSITIONS has run 7 times
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        assertTrue(savePositions.isActive());
        assertFalse(releasePackets.isActive());
        nSavePos += 2;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
    }

    /**
     * SPEEDUPTRACKING()
     */
    // =============================================================================================
    @Test
    public void d02_speedUpTracking__speedsUp_SavingPosition() {
        // prep the app state

        // start tracking slow
        // check the speed

        // speed up tracking - duration shorter than max
        // check new fast speed
        // wait duration
        // check speed slowed back down

        // speed up tracking - duration longer than max
        // check new fast speed
        // wait max duration
        // check speed slowed back down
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