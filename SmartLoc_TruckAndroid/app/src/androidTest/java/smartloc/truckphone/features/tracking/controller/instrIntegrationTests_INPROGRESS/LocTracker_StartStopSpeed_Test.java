package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import org.junit.Test;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justBlockAndWait;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;


public class LocTracker_StartStopSpeed_Test extends InstrTestBase_LocTracker {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();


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

        // ...........................................................
        // engine_____    --S------\------\---S--\--\--\--
        // savePositions  --1------\------\---\--\--\--\--
        // releasePackets --------------------------------
        //                --1---------------2-3----------4

        // WITH
        timeoutMs_A =
                /* 1 */  timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + (intervalSavePosSlow + timeRunTasks) * 2 + intervalSavePosSlow / 8;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalSavePosSlow / 8;
        timeoutMs_C = timeoutMs_B
                /* 3 */ + timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 4 */ + (intervalSavePosFast + timeRunTasks) * 3 + intervalSavePosFast / 2;

        instrTestLocationManagerSpy.activateDefaultLatSimulation();
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(EMainTask.SLOW_DOWN_TRACKING), anyBoolean(), anyBoolean());
        InstrTestUtils.prepTask(fConfig, false, 0, 0, releasePackets);


        // WITH
        // start tracking slow
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_C = justStartWaiting(timeoutMs_C, waitInterval);
        locTrackerSpy.enableTaskRepsUnlimited(ELocTask.SAVE_POSITION, true, true);

        // ...........
        // check
        // - SAVE_POSITIONS is enabled
        // - LocTracker interval is slow
        // - SAVE_POSITIONS has been called 3 times
        joinWaitingThread(waitingThread_A);
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        assertTrue(savePositions.isActive());
        assertFalse(releasePackets.isActive());
        nSavePos += 3;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());


        // WHEN speed up tracking
        // ...........
        joinWaitingThread(waitingThread_B);
        locTrackerSpy.speedUpTracking(fConfig.TIMEOUT_SLOW_DOWN_TRACKING);

        // THEN
        // ...........
        // check
        // - SAVE_POSITIONS is enabled
        // - LocTracker interval is fast
        // - SAVE_POSITIONS has been called another 4 times
        joinWaitingThread(waitingThread_C);
        assertEquals(intervalSavePosFast, locTrackerSpy.getLoopInterval());
        assertTrue(savePositions.isActive());
        nSavePos += 4;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
    }

    /**
     * STARTTASKLOOP() - STOPTASKLOOP()
     */
    // =============================================================================================
    @Test
    public void h06_stopTaskLoop__stopsBoth_LocReceivers() {

        // ...........................................................
        // engine_____    --S------\-Y----------
        // savePositions  --1------\------------
        // releasePackets ----------------------
        //                --1--------2---------3

        // WITH
        timeoutMs_A =
                /* 1 */  timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalSavePosSlow + timeRunTasks + intervalSavePosSlow / 2;
        timeoutMs_B = timeoutMs_A
                /* 1 */ + intervalSavePosSlow; 
        
        InstrTestUtils.prepTask(fConfig, false, 0, 0, releasePackets);


        // LOC-RECEIVER-GPS
//        MyLog.d(TAG,"........... LOCATING LOC_RECEIVER_GPS");
        // ...........................................................
        assertNull(appStateSpy.checkForTracking());
        // WITH
        // - tracking slow
        // - no problems for tracking
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);

        MyLog.d(TAG,"........... LOCATING ENABLE GPS");
        locTrackerSpy.enableTaskRepsUnlimited(ELocTask.SAVE_POSITION, true, true);

        // ...........
        // check
        // - LocationManger is running
        // - LocReceiverGps is active
        // - LocReceiverNet is NOT active
        assertTrue(savePositions.isActive());
        assertFalse(releasePackets.isActive());
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        assertTrue(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());

        // WHEN LocTracker stopped
        joinWaitingThread(waitingThread_A);
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        MyLog.d(TAG,"........... LOCATING STOP GPS");
        locTrackerSpy.stop();
        // ...........
        // check
        // - LocationManager is stopped (at least SmartLoc updates have been removed)
        // - both LocReceiverGps and LocReceiverNet are stopped
        // - 2 locations have been saved
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
        nSavePos += 2;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        reset(schedulerMailboxSpy);

        // THEN
        // ...........
        joinWaitingThread(waitingThread_B);
        // check
        // - SAVE_POSITIONS is enabled
        // - LocTracker interval is slow
        // - SAVE_POSITIONS has been called once
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
        verify(schedulerMailboxSpy, never()).savePosition(any());



        // LOC-RECEIVER-NET
        // ...........................................................
        // engine_____    --S------\-Y----------
        // savePositions  --1------\------------
        // releasePackets ----------------------
        //                --1--------2---------3

//        MyLog.d(TAG,"........... LOCATING LOC_RECEIVER_NET");
        reset(schedulerMailboxSpy);
        nSavePos = 0;

        // ...........................................................
        appStateSpy.prepProblems(InstrTestUtils.makeProblemArr(GPS_OFF));
        assertNotNull(appStateSpy.checkForTracking());
        assertTrue(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_GPS_ALL));
        assertFalse(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_NET_ALL));

        // WITH
        // - tracking slow
        // - no problems for tracking
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);

        MyLog.d(TAG,"........... LOCATING ENABLE NET");
        locTrackerSpy.enableTaskRepsUnlimited(ELocTask.SAVE_POSITION, true, true);

        // TU PRZERWAŁEM - test fails - look at the logs
        // net should be stopped yet gps stop is called
        // interval does not hold - as if InstrTestLocationManger again kept posted runnable that should've been discarded
        // 2021-12-30 19:50:08.108 1162-1162/smartloc.truckphone D/InstrTestLocTracker@252762617 [2 - main -> 1 ms ]: *** LOCATING SAVE_POSITION after: 831 MILLIS ***
        //2021-12-30 19:50:08.117 1162-1162/smartloc.truckphone D/InstrTestLocReceiverNet@903 [2 - main -> 2 ms ]: *** LOCATING_NET onLocationChanged() ***
        //2021-12-30 19:50:08.118 1162-1162/smartloc.truckphone D/InstrTestLocTracker@252762617 [2 - main -> 0 ms ]: *** LOCATING SAVE_POSITION after: 10 MILLIS ***
        //2021-12-30 19:50:08.126 1162-1162/smartloc.truckphone D/InstrTestLocReceiverNet@903 [2 - main -> 0 ms ]: *** LOCATING_NET onLocationChanged() ***
        //2021-12-30 19:50:08.529 1162-1355/smartloc.truckphone D/LocTracker_StartStopSpeed_Test@126878499 [2259 - InstrTestMockRunner -> 403 ms ]: ........... LOCATING STOP NET
        //2021-12-30 19:50:08.530 1162-1355/smartloc.truckphone D/InstrTestLocationManager@1356 [2259 - InstrTestMockRunner -> 1 ms ]: *** LOCATING_STOP: [InstrTestLocReceiverGps@6850]  ***


        // ...........
        // check
        // - LocationManger is running
        // - LocReceiverGps is active
        // - LocReceiverNet is NOT active
        assertTrue(savePositions.isActive());
        assertFalse(releasePackets.isActive());
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertTrue(locReceiverNetSpy.isRunning());

        // WHEN LocTracker stopped
        joinWaitingThread(waitingThread_A);
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        MyLog.d(TAG,"........... LOCATING STOP NET");
        locTrackerSpy.stop();
        // ...........
        // check
        // - LocationManager is stopped (at least SmartLoc updates have been removed)
        // - both LocReceiverGps and LocReceiverNet are stopped
        // - 2 locations have been saved
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
        nSavePos += 2;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        reset(schedulerMailboxSpy);

        // THEN
        // ...........
        joinWaitingThread(waitingThread_B);
        // check
        // - SAVE_POSITIONS is enabled
        // - LocTracker interval is slow
        // - SAVE_POSITIONS has been called once
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
        verify(schedulerMailboxSpy, never()).savePosition(any());
    }


    @Test
    public void h08_startTaskLoop__whenGPSAvailable__startsLocReceiverGPS() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void h10_startLoop__whenGPSUnavailable__startsLocReceiverNET() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
//    private static class MLocListener implements LocationListener {
//        MLocListener() {
//            System.out.println("MOCK-LOCATION-LISTENER  created");
//        }
//
//        @Override
//        public void onLocationChanged(Location location) {
//            System.out.println("Location DELIVERED");
//        }
//
//        @Override
//        public void onStatusChanged(String provider, int status, Bundle extras) {
//            System.out.println("Status CHANGED");
//        }
//
//        @Override
//        public void onProviderEnabled(String provider) {
//            System.out.println("Provider ENABLED");
//        }
//
//        @Override
//        public void onProviderDisabled(String provider) {
//            System.out.println("Provider DISABLED");
//        }
//    }
//
//
//    @Ignore("Test fails because attempts to setTestProviderLocation(), as suggested in docs, but it never works on my computer")
//    @Test
//    public void a00_testLocationManager() {
//        Context context = ApplicationProvider.getApplicationContext();
//        LocationManager locManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
//
//        try {
//            locManager.removeTestProvider(LocationManager.GPS_PROVIDER);
//        } catch (Exception e) {
//            // no op
//        }
////        locManager.addTestProvider(LocationManager.GPS_PROVIDER,
////                false, false, false, false,
////                true, true, true,
////                0, 5);
//////                Criteria.NO_REQUIREMENT, Criteria.ACCURACY_FINE);
////        locManager.setTestProviderStatus(
////                LocationManager.GPS_PROVIDER, LocationProvider.AVAILABLE,
////                null, System.currentTimeMillis());
////        locManager.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true);
//
//        try {
//            locManager.removeTestProvider(LocationManager.NETWORK_PROVIDER);
//        } catch (Exception e) {
//            // no op
//        }
//        locManager.addTestProvider(LocationManager.NETWORK_PROVIDER,
//                false, false, false,
//                false,
//                true, true, true,
//                Criteria.NO_REQUIREMENT, Criteria.ACCURACY_FINE);
//        locManager.setTestProviderStatus(
//                LocationManager.NETWORK_PROVIDER, LocationProvider.AVAILABLE,
//                null, System.currentTimeMillis());
//        locManager.setTestProviderEnabled(LocationManager.NETWORK_PROVIDER, true);
//
//        Location loc;
//        final long TIME_INCR = 1020L;
//        long time;
//
//        time = System.currentTimeMillis();
//        loc = InstrTestUtils.makeLocationGps(1.100, 2.200, time);
////        locManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
//        locManager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, loc);
//
//        MLocListener mLocListener = new MLocListener();
//        locManager.removeUpdates(mLocListener);
//        for (String provider : locManager.getAllProviders())
//            locManager.requestLocationUpdates(provider, 0, 0, mLocListener, Looper.myLooper());
////            locManager.requestLocationUpdates(provider, 1001L, 20f, mLocListener);
//
//        time += TIME_INCR;
//        loc = InstrTestUtils.makeLocationGps(1.110, 2.210, time);
////        locManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
//        locManager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, loc);
//
////        justBlockAndWait(3000, 200);
//        waitingThread_A = justStartWaiting(3000);
//        joinWaitingThread(waitingThread_A);
//
//        time += TIME_INCR;
//        loc = InstrTestUtils.makeLocationGps(1.120, 2.220, time);
////        locManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
//        locManager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, loc);
//
////        justBlockAndWait(3000, 200);
//        waitingThread_A = justStartWaiting(3000);
//        joinWaitingThread(waitingThread_A);
//        int i = 0;
//    }
}