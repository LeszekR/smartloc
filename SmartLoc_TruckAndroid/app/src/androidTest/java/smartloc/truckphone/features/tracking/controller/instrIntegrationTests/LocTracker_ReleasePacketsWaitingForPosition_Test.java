package smartloc.truckphone.features.tracking.controller.instrIntegrationTests;

import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;

import org.junit.Test;

import smartloc.truckphone.R;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.EInstrTestException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.features.tracking.controller.ELocTask.RELEASE_PACKETS_WITH_POSITION;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_active;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_nReps;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_timeNextRun;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.RELEASE_LOCATION_PACKETS_ON_TIMEOUT;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.isShowing;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.locationToString;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeLocationGps;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.prepTask;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithTextId;


public class LocTracker_ReleasePacketsWaitingForPosition_Test extends InstrTestBase_LocTracker {

    // TU PRZERWAŁEM
    // TODO 0 PRIORITY: learn about threading, locationRequest with PendingIntent (for release_packets_wating)
    //  now we get warnign in logs: "Accessibility content change on non-UI thread. Future Android versions will throw an exception."
    //  https://stackoverflow.com/questions/11123621/running-code-in-main-thread-from-another-thread
    //  https://developer.android.com/guide/components/services.html#Notifications
    //  https://developer.android.com/reference/java/util/concurrent/Executor
    //  https://developer.android.com/reference/android/location/LocationRequest


    /**
     * DISABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION"
     */
    // =============================================================================================
    @Test  // READY
    public void d02_with_RELEASEPACKETS_active_stillHasPacketsWaiting__doesNotDeactivateIt() {

        // ...........................................................
        // engine         --S--\--\--\--\--\--\--
        // savePositions  -----------------------
        // releasePackets --0--\--\--\--\--\--\--
        //                --1-------------------2

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack * 6 + intervalReleasePack / 2;

        prepTask(fConfig, false, 0, taskSavePositions);
        prepTask(fConfig, false, 0, 0, taskReleasePackets);
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_LOCATION_PACKETS_ON_TIMEOUT), anyBoolean(), anyBoolean());


        // WITH
        // - no fresh location
        // - no problems for tracking - LocationManager should deliver good location
        // - SchedulerPositionedWaitingRoom receiving new packet waiting for position before
        //   LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION finished running
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        doReturn(null).when(appStateSpy).checkForTracking();
        doReturn(false).when(waitingRoomSpy).hasSuccess(RELEASE_PACKETS_WITH_POSITION);

        // WHEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION runs
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        locTrackerSpy.releasePacketsWaitingForPosition();

        // THEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION
        // - keeps running
        // - remains enabled
        joinWaitingThread(waitingThread_A);
        nRelease = 6;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        assertTrue(taskReleasePackets.isActive());
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
    }

    @Test  // READY
    public void d04_with_RELEASEPACKETS_active_noPacketsWaiting__itsDeactivated_intervalSlowsDown() {

        // ...........................................................
        // engine         --S----\--------------
        // savePositions  ----------------------
        // releasePackets --0----\--------------
        //                --1----------------2--

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack * 3 + intervalReleasePack / 2;

        prepTask(fConfig, false, 0, taskSavePositions);
        prepTask(fConfig, false, 0, 0, taskReleasePackets);
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_LOCATION_PACKETS_ON_TIMEOUT), anyBoolean(), anyBoolean());


        // WITH
        // - no fresh location
        // - no problems for tracking - LocationManager should deliver good location
        // - SchedulerPositionedWaitingRoom receiving new packet waiting for position before
        //   LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION finished running
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        doReturn(null).when(appStateSpy).checkForTracking();
        locStorage.clearPacketsWaitingForPosition();

        // WHEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION runs
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        locTrackerSpy.releasePacketsWaitingForPosition();

        // THEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION
        // - runs once
        // - and is disabled
        joinWaitingThread(waitingThread_A);
        nRelease = 1;
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(any());
        assertFalse(taskReleasePackets.isActive());
    }


    /**
     * SCHEDULING PACKET WITH LOCATION NOT AVAILABLE
     */
    @Test  // READY
    public void j12_with_locatingNotAvailable_trackingOn_hasLastLocation__releasesImmediately_withLastLocation_andShowsDialogAskFix() {

        // WITH
        // - tracking on
        // - locating is NOT available
        // - LocReceiver HAS good location
        // ........
        doReturn(true).when(appStateSpy).isTrackingOn();
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.NETWORK_OFF));
        assertFalse(appStateSpy.isLocatingAvailableCheck());
        // ........
        Location lastGoodLocation = makeLocationGps(49.0, 10.0, 700, fConfig.MIN_LOCATION_ACCURACY - 5);
        String expected = locationToString(lastGoodLocation);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);


        // THEN
        // - release packets was called by SchedulerPositioned as many times as scheduled packets
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - Dialogs askTracking was shown
        // - RELEASE_PACKETS task is NOT enabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is NOT enabled
        // - the waiting packets are released immediately
        // - with the last good location
        // .......
        nRelease = 1;
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForPosition();
        // .......
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, times(1)).askEnableTracking(anyBoolean(), anyInt(), isNull());
        viewWithTextId(R.string.dialog_enable_tracking_loctracker).check(isShowing());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // .......
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(expected, locationToString(acLocation.getValue()));
    }

    @Test  // READY
    public void j14_with_locatingNotAvailable_noLastLocation___neverReleases_showsDialog_startsWaitingForProblemsFix() {

        // WITH
        // - locating is NOT available
        // - LocReceiver has NO good location
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION is disabled
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.NETWORK_OFF));
        assertFalse(appStateSpy.isLocatingAvailableCheck());
        // ........
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        // ........
        assertFalse(taskMainReleaseOnRestored.isActive());


        // WHEN
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        schedulerPositionedSpy.scheduleMessage("Titi", null, 5);


        // THEN
        // - packets are NOT released
        // - dialog asking user to fix problems is shown
        // - MainLoop starts waiting for the problem fix
        // .......
        verify(locTrackerSpy, times(1)).releasePacketsWaitingForPosition();
        verify(waitingRoomSpy, never()).sendAllPackets(acLocation.capture());
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(dialogsSpy, times(1)).askEnableTracking(anyBoolean(), anyInt(), isNull());
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(ProblemArr.class), any(EShowAskTracking.class));
        // .......
        assertTrue(taskMainReleaseOnRestored.isActive());
    }

    @Test
    public void j16_with_locatingNotAvailable_noLastLocation__whenLocatingRestored__releases_withFreshLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j18_with_locatingNotAvailable_noLastLocation__whenLocatingRestored_andLost__releases_withLastGoodLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j20_with_locatingNotAvailable_noLastLocation__whenTimeout__releases_withNullLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * SCHEDULING PACKET WITH LOCATION AVAILABLE
     */
    @Test  // READY
    public void l22_with_locatingAvailable_locWithoutAccuracy__releases_after5Reps_withTheLocation() {

        // ...........................................................
        // engine         --S--\--\--\--\--Y-------
        // savePositions  -------------------------
        // releasePackets --0--\--\--\--\--\-------
        //                --1-------------2-------3

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + (intervalReleasePack + timeRunTasks) * (nRepsRelease - 1) + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + (intervalReleasePack + timeRunTasks) * 3;

        prepTask(fConfig, false, 0, taskSavePositions);

        // WITH
        // - locating available
        // - Location without accuracy provided by LocationManager
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        final Location location4 = makeLocationGps(1.04, 2.04, 400, null);
        final Location location5 = makeLocationGps(1.05, 2.05, 500, null);
        instrTestLocationManagerSpy.setLocations(LocationManager.GPS_PROVIDER,
                makeLocationGps(1.01, 2.01, 100, null),
                makeLocationGps(1.02, 2.02, 200, null),
                makeLocationGps(1.03, 2.03, 300, null),
                location4,
                location5,
                makeLocationGps(10.99, 20.99, 600, null) // this one should never be delivered
        );
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);


        // WHEN packet waiting for location scheduled
        // ........
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5); // now we schedule - the packet will land in storage
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        schedulerPositionedSpy.scheduleConfirmMessageReceived(2);
        schedulerPositionedSpy.scheduleConfirmMessageViewed(2);
        schedulerPositionedSpy.scheduleEventReportId(EEventReport.MESSAGE_RECEIVED, 2);
        schedulerPositionedSpy.scheduleMessage("Hallo", null, 999);
        // ........
        int nPackets = 6;
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));


        // THEN

        // BEFORE 5 REPS
        // - release packets was called by SchedulerPositioned as many times as scheduled packets
        // - Info.askTrackingUpdateStatus was called as many times as scheduled packets
        // - dialog AskTracking was never shown (no problems)
        // - RELEASE_PACKETS task is enabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is enabled
        // - LocTracker tries to release packets
        // - but never releases them because the location has no accuracy
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForPosition();
        // ........
        verify(infoSpy, times(nPackets)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        reset(infoSpy, dialogsSpy);
        // .......
        assertTrue(taskReleasePackets.isActive());
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        nRelease = 4;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        assertEquals(locationToString(location4), locationToString(locTrackerSpy.getInput()));
        // .......
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());


        // AFTER 5-TH REP
        // - Info.askTrackingUpdateStatus was never called again
        // - dialog AskTracking was never shown (no problems)
        // - RELEASE_PACKETS task is disabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is disabled
        // - RELEASE_PACKETS run exactly 1 times
        // - LocTracker has released the packets
        // - with location having no accuracy
        // .......
        joinWaitingThread(waitingThread_B);
        // ........
        verify(infoSpy, never()).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // .......
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(locTrackerSpy, times(nRepsRelease)).releaseWaitingPacketsTaskCallback();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(location5), locationToString(acLocation.getValue()));
        // .......
        assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void l24_with_locatingAvailable_accuracyTooLow_andNotImproved__releases_after5Reps_withTheLocation() {

        // ...........................................................
        // engine         --S--\--\--\--\--Y-------
        // savePositions  -------------------------
        // releasePackets --0--\--\--\--\--\-------
        //                --1-------------2-------3

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + (intervalReleasePack + timeRunTasks) * (nRepsRelease - 1) + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + (intervalReleasePack + timeRunTasks) * 3;

        prepTask(fConfig, false, 0, taskSavePositions);

        // WITH
        // - locating available
        // - Location without accuracy supplied
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        float minAccuracy = fConfig.MIN_LOCATION_ACCURACY;
        final Location location4 = makeLocationGps(1.04, 2.04, 400, minAccuracy * 1.2f);
        final Location location5 = makeLocationGps(1.05, 2.05, 500, minAccuracy * 1.1f);
        instrTestLocationManagerSpy.setLocations(LocationManager.GPS_PROVIDER,
                makeLocationGps(1.01, 2.01, 100, minAccuracy * 1.5f),
                makeLocationGps(1.02, 2.02, 200, minAccuracy * 1.4f),
                makeLocationGps(1.03, 2.03, 300, minAccuracy * 1.3f),
                location4,
                location5,
                makeLocationGps(10.99, 20.99, 600, minAccuracy) // this one should never be delivered
        );
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);


        // WHEN packet waiting for location scheduled
        // ........
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5); // now we schedule - the packet will land in storage
        // ........
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));


        // THEN

        // BEFORE 5 REPS
        // - release packets was called by SchedulerPositioned once
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - dialog AskTracking was never shown (no problems)
        // - RELEASE_PACKETS task is enabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is enabled
        // - LocTracker tries to release packets
        // - but never releases them because the location has no accuracy
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        reset(infoSpy, dialogsSpy);
        // .......
        assertTrue(taskReleasePackets.isActive());
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        verify(locTrackerSpy, times(1)).releasePacketsWaitingForPosition();
        nRelease = 4;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        assertEquals(locationToString(location4), locationToString(locTrackerSpy.getInput()));
        // .......
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());


        // AFTER 5-TH REP
        // - Info.askTrackingUpdateStatus was called as many times as scheduled packets
        // - dialog AskTracking was never shown (no problems)
        // - RELEASE_PACKETS task is disabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is disabled
        // - RELEASE_PACKETS run exactly 1 times
        // - LocTracker has released the packets
        // - with location having no accuracy
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        verify(infoSpy, never()).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        reset(infoSpy, dialogsSpy);
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // .......
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(locTrackerSpy, times(nRepsRelease)).releaseWaitingPacketsTaskCallback();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(location5), locationToString(acLocation.getValue()));
        // .......
        assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void l26_with_locatingAvailable_accuracyTooLow_andImproved__releases_inMidRep_withTheLocation() {

        // ...........................................................
        // engine         --S--\--\--Y-------------
        // savePositions  -------------------------
        // releasePackets --0--\--\--\-------------
        //                --1-------2-------------3

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + (intervalReleasePack + timeRunTasks) * 2 + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + (intervalReleasePack + timeRunTasks) * 3;

        prepTask(fConfig, false, 0, taskSavePositions);

        // WITH
        // - locating available
        // - Location without accuracy supplied
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        float minAccuracy = fConfig.MIN_LOCATION_ACCURACY;
        final Location location1 = makeLocationGps(1.01, 2.01, 100, minAccuracy * 1.5f);
        final Location location2 = makeLocationGps(1.02, 2.02, 200, minAccuracy * 1.2f);
        final Location location3 = makeLocationGps(1.05, 2.05, 500, minAccuracy);
        instrTestLocationManagerSpy.setLocations(LocationManager.GPS_PROVIDER,
                location1,
                location2,
                location3,
                makeLocationGps(1.03, 2.03, 300, minAccuracy * 0.3f) // this one should never be delivered
        );
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);


        // WHEN packet waiting for location scheduled
        // ........
        schedulerPositionedSpy.scheduleEventReport(EEventReport.TRACKING_ON);
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        // ........
        final int nPackets = 2;
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));


        // THEN

        // WHILE ACCURACY IS NOT SUFFICIENT AND MAX REPS NOT RUN YET
        // - release packets was called by SchedulerPositioned as many times as scheduled packets
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - Dialogs askTracking was never shown (no problems)
        // - RELEASE_PACKETS task is enabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is enabled
        // - LocTracker tries to release packets
        // - but never releases them because the location has no accuracy
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForPosition();
        // .......
        verify(infoSpy, times(nPackets)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        reset(infoSpy, dialogsSpy);
        // .......
        assertTrue(taskReleasePackets.isActive());
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        nRelease = 2;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        assertEquals(locationToString(location2), locationToString(locTrackerSpy.getInput()));
        // .......
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(2, locStorage.getPacketsWaitingForPosition().size());


        // WHEN ACCURACY REACHED THE DESIRED ONE AND BEFORE MAX REPS
        // - Info askTrackingUpdateStatus was never called again
        // - Dialogs askTracking was never shown (no problems)
        // - RELEASE_PACKETS task is disabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is disabled
        // - RELEASE_PACKETS run exactly 3 times
        // - LocTracker has released the packets
        // - with location having no accuracy
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        verify(infoSpy, never()).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // .......
        verify(locTrackerSpy, times(3)).releaseWaitingPacketsTaskCallback();
        // .......
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(location3), locationToString(acLocation.getValue()));
    }

    @Test  // READY
    public void l28_with_locatingAvailable_accuracyGood__releases_inFistRep_withTheLocation() {

        // ...........................................................
        // engine         --S----Y-----------
        // savePositions  -------------------
        // releasePackets --0----3-----------
        //                --1--2------------3

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + (intervalReleasePack + timeRunTasks) * 3;

        prepTask(fConfig, false, 0, taskSavePositions);

        // WITH
        // - locating available
        // - Location with good accuracy supplied instantly
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        float minAccuracy = fConfig.MIN_LOCATION_ACCURACY;
        final Location location1 = makeLocationGps(1.01, 2.01, 100, minAccuracy);
        instrTestLocationManagerSpy.setLocations(LocationManager.GPS_PROVIDER,
                location1,
                // this one and the followers should never be delivered
                makeLocationGps(1.02, 2.02, 200, minAccuracy * 0.2f),
                makeLocationGps(1.05, 2.05, 500, minAccuracy * 0.3f),
                makeLocationGps(1.03, 2.03, 300, minAccuracy * 0.3f)
        );
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);


        // WHEN packet waiting for location scheduled
        // ........
        schedulerPositionedSpy.scheduleEventReport(EEventReport.TRACKING_ON);
        // .......
        int nPackets = 1;
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());


        // THEN BEFORE FIRST RELEASE_PACKETS INTERVAL
        // - release packets was called by SchedulerPositioned once
        // - dialog AskTracking was never shown (no problems)
        // - RELEASE_PACKETS task is enabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is enabled
        // - LocReceiver is running
        // .......
        joinWaitingThread(waitingThread_A);
        // ........
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForPosition();
        // ........
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // ........
        assertTrue(taskReleasePackets.isActive());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));
        // .......
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        assertTrue(locReceiverSpy.isRunning());


        // THEN AFTER FIRST RELEASE_PACKETS INTERVAL
        // - dialog AskTracking was never shown (no problems)
        // - RELEASE_PACKETS task is disabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is disabled
        // - LocTracker has released packets
        // - LocReceiver is NOT running
        // .......
        joinWaitingThread(waitingThread_B);
        // ........
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // .......
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsTaskCallback();
        assertEquals(locationToString(location1), locationToString(locTrackerSpy.getInput()));
        // .......
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(waitingRoomSpy, times(1)).sendAllPackets(any(Location.class));
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void l30_with_locatingAvailable__whenOnLocationChangedNeverCalled__releases_afterTimeout_with_lastGoodLocation() {

        // CASE 1: LOCATION MANAGER NEVER STARTS
        // ...........................................................
        // MainLoop engine  --X--------------\-------
        // engine           -------------------------
        // savePositions    -------------------------
        // releasePackets   --0--------------\-------
        //                  --1------------2--------3

        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + (int) (fConfig.TIMEOUT_RELEASE_LOCATION_PACKETS) - intervalReleasePack;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalReleasePack * 3;

        mainLoopSpy.doChosenTasks(RELEASE_LOCATION_PACKETS_ON_TIMEOUT);
        prepTask(fConfig, false, 0, taskSavePositions);
        final Location expectedLocation = makeLocationGps(1.01, 2.01, 100, null);
        doReturn(expectedLocation).when(locReceiverSpy).getLastGoodLocation();


        // WITH
        // - tracking on
        // - locating available
        // - LocationManager never responding for any reason
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        doNothing().when(instrTestLocationManagerSpy).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any(LocationListener.class));


        // WHEN packet waiting for location scheduled
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        // ........
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        int nPackets = 2;
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));


        // THEN

        // BEFORE MAIN-LOOP TIMEOUT_RELEASE_PACKETS_WAITING
        // - release packets was called by SchedulerPositioned as many times as scheduled packets
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - Dialogs askTracking was never shown (no problems)
        // - RELEASE_PACKETS task is enabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is enabled
        // - LocTracker was never called to release packets
        // - LocationManger is started (restarted once to adjust initial interval to the task)
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForPosition();
        // .......
        verify(infoSpy, times(nPackets)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        reset(infoSpy, dialogsSpy);
        // .......
        assertTrue(taskReleasePackets.isActive());
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        verify(locTrackerSpy, never()).releaseWaitingPacketsTaskCallback();
        verify(locTrackerSpy, never()).releaseWaitingPacketsNow();
        // .......
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(2, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(instrTestLocationManagerSpy, times(1)).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, never()).removeUpdates(any(LocationListener.class));
        reset(instrTestLocationManagerSpy);


        // AFTER MAIN-LOOP TIMEOUT_RELEASE_PACKETS_WAITING
        // - Info askTrackingUpdateStatus was never called again
        // - Dialogs askTracking was never shown (no problems)
        // - RELEASE_PACKETS task is disabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is disabled
        // - RELEASE_PACKETS run exactly 1 times
        // - LocTracker has released the packets
        // - with last good location
        // - LocationManager is stopped
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        verify(infoSpy, never()).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // .......
        verify(locTrackerSpy, never()).releaseWaitingPacketsTaskCallback();
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsNow();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(expectedLocation), locationToString(acLocation.getValue()));
        // .......
        verify(instrTestLocationManagerSpy, never()).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, times(1)).removeUpdates(any(LocationListener.class));
        assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void l32_with_locatingAvailable__whenLocationManagerStopped__releases_afterTimeout_with_lastGoodLocation() {

        // MainLoop engine  --X--\--\--------\-------
        // engine           --X--\--\----------------
        // savePositions    -------------------------
        // releasePackets   --0--------------\-------
        //                  --1-------2-------------3

        final int timeoutReleasePackets = (int) (fConfig.TIMEOUT_RELEASE_LOCATION_PACKETS);
        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + intervalReleasePack * 2 + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + timeoutReleasePackets - (intervalReleasePack * 2 + intervalReleasePack / 3) + intervalReleasePack * 3;

        mainLoopSpy.doChosenTasks(RELEASE_LOCATION_PACKETS_ON_TIMEOUT);
        prepTask(fConfig, false, 0, taskSavePositions);


        // WITH
        // - tracking on
        // - locating available
        // - LocationManager responding
        // - but provided location has not sufficient accuracy
        // - but has some last good location (even though not accurate enough)
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        final Location badLocation = makeLocationGps(1.01, 1.01, 100, null);
        instrTestLocationManagerSpy.setMockLocation(badLocation);
        // .......
        final Location lastGoodLocation = makeLocationGps(2.02, 2.02, 200, null);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();


        // WITH packets waiting for location scheduled
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        // ........
        int nPackets = 3;
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        schedulerPositionedSpy.scheduleEventReportId(EEventReport.MESSAGE_READ, 555);
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));

        // - release packets was called by SchedulerPositioned as many times as scheduled packets
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - Dialogs askTracking was never shown (no problems)
        // - RELEASE_PACKETS task is enabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is enabled
        // - LocTracker was called 2 times to release packets
        // - packets are not sent yet
        // - LocationManger is started (restarted once to adjust initial interval to the task)
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForPosition();
        // .......
        verify(infoSpy, times(nPackets)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        reset(infoSpy, dialogsSpy);
        // .......
        assertTrue(taskReleasePackets.isActive());
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        nRelease = 2;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        verify(locTrackerSpy, never()).releaseWaitingPacketsNow();
        // .......
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(instrTestLocationManagerSpy, times(1)).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any(LocationListener.class));
        verify(instrTestLocationManagerSpy, never()).removeUpdates(any(LocationListener.class));
        reset(instrTestLocationManagerSpy);


        // WHEN LOCATION MANAGER STOPS RESPONDING
        // .......
        instrTestLocationManagerSpy.testCrash();


        // THEN AFTER MAIN-LOOP TIMEOUT_RELEASE_PACKETS_WAITING
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - Dialogs askTracking was never shown (no problems)
        // - RELEASE_PACKETS task is disabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is disabled
        // - RELEASE_PACKETS run exactly 1 times
        // - LocTracker has released the packets
        // - with last good location
        // - LocationManager is stopped
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        verify(infoSpy, never()).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // .......
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsNow();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(lastGoodLocation), locationToString(acLocation.getValue()));
        // .......
        verify(instrTestLocationManagerSpy, never()).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, times(1)).removeUpdates(any(LocationListener.class));
        assertFalse(locReceiverSpy.isRunning());
    }


    /**
     * RELEASING PACKETS ON LOCTRACKER STOP
     */
    @Test  // READY
    public void n34_with_hasLastLocation_trackingEnabled__whenStop__releases_immediately_withLastLocation() {

        // MainLoop engine  --X--\--\-Y--------
        // engine           --X--\--\----------
        // savePositions    -------------------
        // releasePackets   --0----------------
        //                  --1-------2-------3

        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + intervalReleasePack * 2 + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalReleasePack * 2;

        prepTask(fConfig, false, 0, taskSavePositions);


        // WITH
        // - tracking on
        // - locating available
        // - LocationManager responding
        // - new locations having not sufficient accuracy
        // - but having some last good location (even though not accurate enough)
        // - packets waiting for location scheduled
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        final Location badLocation = makeLocationGps(1.01, 1.01, 100, null);
        instrTestLocationManagerSpy.setMockLocation(badLocation);
        // ........
        final Location lastGoodLocation = makeLocationGps(2.02, 2.02, 200, null);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        // ........
        int nPackets = 3;
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        schedulerPositionedSpy.scheduleEventReportId(EEventReport.MESSAGE_READ, 555);
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        verify(locTrackerSpy, times(3)).releasePacketsWaitingForPosition();
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));

        // BEFORE LocTracker.stop()
        // - RELEASE_PACKETS task is enabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is enabled
        // - LocTracker was called 2 times to release packets
        // - packets are not sent yet
        // - LocationManager started and is running
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        assertTrue(taskReleasePackets.isActive());
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        nRelease = 2;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        // .......
        verify(locTrackerSpy, never()).releaseWaitingPacketsNow();
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(instrTestLocationManagerSpy, times(1)).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, never()).removeUpdates(any(LocationListener.class));
        reset(instrTestLocationManagerSpy);
        assertTrue(locReceiverSpy.isRunning());


        // WHEN LocTracker stop()
        locTrackerSpy.stop();


        // THEN
        // - RELEASE_PACKETS task is disabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is disabled
        // - RELEASE_PACKETS run exactly 1 time
        // - LocTracker has released the packets
        // - with last good location
        // - LocationManager is stopped
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        assertFalse(taskReleasePackets.isActive());
        // .......
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // .......
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsNow();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        // .......
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(lastGoodLocation), locationToString(acLocation.getValue()));
        // .......
        verify(instrTestLocationManagerSpy, never()).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, times(1)).removeUpdates(any(LocationListener.class));
        assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void n28_with_noLastLocation_trackingEnabled__whenStop__releases_immediately_withNullLocation() {

        // MainLoop engine  --X--\--\-Y--------
        // engine           --X--\--\----------
        // savePositions    -------------------
        // releasePackets   --0----------------
        //                  --1-------2-------3

        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + intervalReleasePack * 2 + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalReleasePack * 2;

        prepTask(fConfig, false, 0, taskSavePositions);


        // WITH
        // - tracking on
        // - locating available
        // - LocationManager responding
        // - new locations having not sufficient accuracy
        // - and NO last good location
        // - packets waiting for location scheduled
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        final Location badLocation = makeLocationGps(1.01, 1.01, 100, null);
        instrTestLocationManagerSpy.setMockLocation(badLocation);
        // ........
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        // ........
        int nPackets = 3;
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        schedulerPositionedSpy.scheduleEventReportId(EEventReport.MESSAGE_READ, 555);
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        verify(locTrackerSpy, times(3)).releasePacketsWaitingForPosition();
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));

        // BEFORE LocTracker.stop()
        // - Info askTrackingUpdateStatus was called once
        // - Dialog AskTracking was never shown
        // - RELEASE_PACKETS task is enabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is enabled
        // - LocTracker was called 2 times to release packets
        // - packets are not sent yet
        // - locationManger is running
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        verify(infoSpy, times(nPackets)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        reset(infoSpy, dialogsSpy);
        // .......
        assertTrue(taskReleasePackets.isActive());
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        nRelease = 2;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        // .......
        verify(locTrackerSpy, never()).releaseWaitingPacketsNow();
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(instrTestLocationManagerSpy, times(1)).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, never()).removeUpdates(any(LocationListener.class));
        reset(instrTestLocationManagerSpy);
        assertTrue(locReceiverSpy.isRunning());


        // WHEN LocTracker stop()
        locTrackerSpy.stop();


        // THEN
        // - Dialog AskTracking was never shown
        // - RELEASE_PACKETS task is disabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is disabled
        // - RELEASE_PACKETS run exactly 1 time
        // - LocTracker has released the packets
        // - with last good location
        // - LocationManager is stopped
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        verify(infoSpy, never()).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        // .......
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // .......
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsNow();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        // .......
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertNull(acLocation.getValue());
        // .......
        verify(instrTestLocationManagerSpy, never()).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, times(1)).removeUpdates(any(LocationListener.class));
        assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void n30_with_trackingDisabled__whenStop__releases_immediately_withNullLocation() {

        // MainLoop engine  --X--\--\-Y--------
        // engine           --X--\--\----------
        // savePositions    -------------------
        // releasePackets   --0----------------
        //                  --1-------2-------3

        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + intervalReleasePack * 2 + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalReleasePack * 2;

        prepTask(fConfig, false, 0, taskSavePositions);
        prepTask(fConfig, false, 0, 0, taskReleasePackets);


        // WITH
        // - tracking disabled
        // - non-null last good location available
        // - packet waiting for position scheduled
        // .......
        appStateSpy.makeProblem(EProblem.TRACKING_OFF);
        // .......
        final Location lastGoodLocation = makeLocationGps(2.02, 2.02, 200, null);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();
        // ........
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        verify(locTrackerSpy, times(1)).releasePacketsWaitingForPosition();


        // WHEN - LocTracker stopped
        // ........
        locTrackerSpy.stop();


        // THEN
        // - RELEASE_PACKETS task is disabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is disabled
        // - LocTracker was called 1 time to release packets
        // - packet has been released
        // - with NULL location
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        // ........
        assertFalse(taskMainReleaseOnTimeout.isActive());
        // ........
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsNow();
        // ........
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // ........
        verify(waitingRoomSpy, times(1)).sendAllPackets(isNull());
    }
}