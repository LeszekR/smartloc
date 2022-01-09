package smartloc.truckphone.features.tracking.controller.instrIntegrationTests;

import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;

import org.junit.Test;

import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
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
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.features.tracking.controller.ELocTask.RELEASE_PACKETS_WITH_LOCATION;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_active;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_nReps;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_timeNextRun;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.RELEASE_LOCATION_PACKETS_WAITING_ACCURACY;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.isShowing;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.locationToString;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeLocationGps;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.prepTask;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithTextId;


public class LocTracker_scheduleWaitingPackets_Test extends InstrTestBase_LocTracker {

    // TU PRZERWAŁEM
    // TODO 0 PRIORITY: learn about threading, locationRequest with PendingIntent (for release_packets_wating)
    //  now we get warnign in logs: "Accessibility content change on non-UI thread. Future Android versions will throw an exception."
    //  https://stackoverflow.com/questions/11123621/running-code-in-main-thread-from-another-thread
    //  https://developer.android.com/guide/components/services.html#Notifications
    //  https://developer.android.com/reference/java/util/concurrent/Executor
    //  https://developer.android.com/reference/android/location/LocationRequest


    /**
     * SCHEDULING PACKET WITH TRACKING OFF
     */
    @Test  // READY
    public void lt12_with_trackingOff_locatingAvailable__whenSchedule__releases_immediately_withNullLocation_noDialogFixProblems() {

        // WITH
        // - tracking off
        // - locating is available
        // - LocReceiver HAS good location
        // ........
        doReturn(false).when(appStateSpy).isTrackingOn();
        // ........
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // ........
        Location lastGoodLocation = makeLocationGps(49.0, 10.0, 700, fConfig.MIN_LOCATION_ACCURACY - 5);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);


        // THEN
        // - release packets was called by SchedulerPositioned as many times as scheduled packets
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - Dialogs askTracking was NOT shown (because tracking is OFF)
        // - RELEASE_PACKETS task is NOT enabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is NOT enabled
        // - the waiting packets are released immediately
        // - with the NULL good location (because tracking is off)
        // .......
        nRelease = 1;
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForLocation();
        // .......
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertNull(acLocation.getValue());
    }

    @Test  // READY
    public void lt14_with_trackingOff_locatingNotAvailable_hasLastLocation___whenSchedule__releases_immediately_withNullLocation_noDialogFixProblems() {

        // WITH
        // - tracking off
        // - locating is NOT available
        // - LocReceiver HAS good location
        // ........
        doReturn(false).when(appStateSpy).isTrackingOn();
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.PERMISSION_LOC_OFF, EProblem.GPS_OFF));
        assertFalse(appStateSpy.isLocatingAvailableCheck());
        // ........
        Location lastGoodLocation = makeLocationGps(49.0, 10.0, 700, fConfig.MIN_LOCATION_ACCURACY - 5);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);


        // THEN
        // - release packets was called by SchedulerPositioned as many times as scheduled packets
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - Dialogs askTracking was NOT shown (because tracking is OFF)
        // - RELEASE_PACKETS task is NOT enabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is NOT enabled
        // - the waiting packets are released immediately
        // - with the NULL good location (because tracking is off)
        // .......
        nRelease = 1;
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForLocation();
        // .......
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertNull(acLocation.getValue());
    }

    @Test  // READY
    public void lt16_with_trackingOff_locatingNotAvailable_noLastLocation___whenSchedule__releases_immediately_withNullLocation_noDialogFixProblems() {

        // WITH
        // - tracking off
        // - locating is NOT available
        // - LocReceiver has NO good location
        // ........
        doReturn(false).when(appStateSpy).isTrackingOn();
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.PERMISSION_LOC_OFF, EProblem.GPS_OFF));
        assertFalse(appStateSpy.isLocatingAvailableCheck());
        // ........
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);


        // THEN
        // - release packets was called by SchedulerPositioned as many times as scheduled packets
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - Dialogs askTracking was NOT shown (because tracking is OFF)
        // - RELEASE_PACKETS task is NOT enabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is NOT enabled
        // - the waiting packets are released immediately
        // - with the NULL good location (because tracking is off)
        // .......
        nRelease = 1;
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForLocation();
        // .......
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertNull(acLocation.getValue());
    }

    @Test  // READY
    public void lt18_with_trackingOff_freshLocationRequest__whenSchedule__releases_immediately_withNullLocation_withDialogFixProblems() {

        // WITH
        // - tracking off
        // - and locating available
        // - and fresh location request
        // ........
        appStateSpy.makeProblem(EProblem.TRACKING_OFF);
        assertFalse(appStateSpy.isTrackingOn());
        assertEquals(1, appStateSpy.checkForTracking().size());
        // ........
        Location lastGoodLocation = makeLocationGps(49.0, 10.0, 700, fConfig.MIN_LOCATION_ACCURACY - 5);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - SchedulerPositioned scheduled CURRENT POSITION REQUEST
        schedulerPositionedSpy.scheduleCurrentPositionReport();


        // THEN
        // - release packets was called by SchedulerPositioned as many times as scheduled packets
        // - Info askTrackingUpdateStatus was called as many times as scheduled packets
        // - Dialogs askTracking was NOT shown (because tracking is OFF)
        // - RELEASE_PACKETS task is NOT enabled
        // - MainLoop RELEASE_PACKETS_IF_TIMEOUT task is NOT enabled
        // - the waiting packets are released immediately
        // - with the NULL good location (because tracking is off)
        // .......
        nRelease = 1;
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForLocation();
        // .......
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, times(1)).askEnableTracking(anyBoolean(), anyInt(), isNull());
//        viewWithId(R.string.dialog_enable_tracking_loctracker).check(isShowing());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertNull(acLocation.getValue());
    }


    /**
     * SCHEDULING PACKET WITH TRACKING ON BUT LOCATING NOT AVAILABLE
     */
    @Test  // READY
    public void lt20_with_trackingOn_locatingNotAvailable_hasLastLocation__releases_immediately_withLastLocation() {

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
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForLocation();
        // .......
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, times(1)).askEnableTracking(anyBoolean(), anyInt(), isNull());
        viewWithTextId(R.string.dialog_enable_tracking_loctracker).check(isShowing());
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(expected, locationToString(acLocation.getValue()));
    }

    @Test  // READY
    public void lt22_with_trackingOn_locatingNotAvailable_noLastLocation__doesntRelease_showsDialogOnce_startsWaitingForProblemsFix() {

        // WITH
        // - tracking ON
        // - locating is NOT available
        // - LocReceiver has NO good location
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION is disabled
        // ........
        doReturn(true).when(appStateSpy).isTrackingOn();
        assertTrue(appStateSpy.isTrackingOn());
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
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5); // now we schedule - the packet will land in storage
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        schedulerPositionedSpy.scheduleConfirmMessageReceived(2);
        schedulerPositionedSpy.scheduleConfirmMessageViewed(2);
        schedulerPositionedSpy.scheduleEventReportId(EEventReport.MESSAGE_RECEIVED, 2);
        // ........
        int nPackets = 6;
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());


        // THEN
        // - packets are NOT released
        // - dialog asking user to fix problems is shown ONCE
        // - task RELEASE_PACKETS is not active
        // - MainLoop starts waiting for the problem fix
        // .......
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForLocation();
        verify(waitingRoomSpy, never()).sendAllPackets(acLocation.capture());
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(infoSpy, times(nPackets)).askTrackingUpdateStatus(anyInt(), isNull(), any(ProblemArr.class), any(EShowAskTracking.class));
        verify(dialogsSpy, times(nPackets)).askEnableTracking(anyBoolean(), anyInt(), isNull());
        viewWithTextId(R.string.dialog_enable_tracking_loctracker).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());
        viewWithTextId(R.string.dialog_enable_tracking_loctracker).check(doesNotExist());
        verify(dialogsSpy, times(1)).showNextDialog();
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        // .......
        assertTrue(taskMainReleaseOnRestored.isActive());
    }

    @Test  // READY
    public void lt24_with_trackingOn_locatingNotAvailable_noLastLocation__whenLocatingRestored__releases_withFreshLocation() {

        // ...........................................................
        // MainLoop engine    --S---\---\---c---------\------
        // =releaseOnRestore  --0---\---\---1----------------

        // LocTrack engine    --------------X--i----\----\---
        // =savePositions     --------------0--1----\----\---
        // =releasePackets    --------------0--1-------------
        //                    --1---------2-------3---------4

        timeoutMs_A =
                /* 1 */ timeRestartMainLoop
                /* 2 */ + (intervalRestoreLocating + timeRunTasks) * 2 + intervalRestoreLocating / 2;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalRestoreLocating / 2 + delayInstantLocManager + timeRunTasks + intervalSavePosSlow / 2;
        timeoutMs_C = timeoutMs_B
                /* 4 */ + intervalSavePosSlow * 2;

        mainLoopSpy.doChosenTasks(EMainTask.RELEASE_PACKETS_ON_RESTORED_LOCATION);
//        prepTask(fConfig, true, 0, taskSavePositions);
        prepTask(fConfig, false, 0, 0, taskReleasePackets);

        // WITH
        // - tracking on
        // - locating NOT available
        // - NO last Location
        // - packets waiting for location scheduled
        // ........
        doReturn(true).when(appStateSpy).isTrackingOn();
        assertTrue(appStateSpy.isTrackingOn());
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.NETWORK_OFF));
        assertFalse(appStateSpy.isLocatingAvailableCheck());
        // ........
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        waitingThread_C = justStartWaiting(timeoutMs_C);
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        // ........
        verify(locTrackerSpy, times(1)).releasePacketsWaitingForLocation();
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, times(1)).askEnableTracking(anyBoolean(), anyInt(), isNull());
        viewWithTextId(R.string.dialog_enable_tracking_loctracker).check(isShowing());
        reset(infoSpy, dialogsSpy);


        // THEN
        // - before TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION
        // - before locating restored
        // STATUS
        // - LocationManager is NOT started
        // - LocTracker task SAVE_POSITION is NOT active
        // - LocTracker task RELEASE_PACKETS_WITH_LOCATION is NOT active
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION is active
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION run 2 times
        // - packets are not released
        // ........
        joinWaitingThread(waitingThread_A);
        // ........
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        // ........
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertTrue(taskMainReleaseOnRestored.isActive());
        // ........
        verify(mainLoopSpy, times(2)).releasePacketsOnRestoredLocation();
        // ........
        verify(locTrackerSpy, never()).saveNewPosition();
        verify(locTrackerSpy, never()).releaseWaitingPacketsTaskCallback();
        // ........
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());


        // WHEN locating restored
        // ........
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());


        // THEN
        // - AFTER locating restored
        // - though before TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION
        // STATUS
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION is NOT active
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION run 3 times
        // - LocationManager is STARTED
        // - LocTracker task SAVE_POSITION is active
        // - LocTracker task RELEASE_PACKETS_WITH_LOCATION is NOT active
        // - LocTracker task SAVE_POSITION has run 3 times
        // - packets are RELEASED
        // - with new location
        // ........
        joinWaitingThread(waitingThread_B);
        // ........
        verify(mainLoopSpy, times(3)).releasePacketsOnRestoredLocation();
        reset(mainLoopSpy);
        // ........
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        // ........
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // ........
        verify(locTrackerSpy, times(1)).saveNewPosition();
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsTaskCallback();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        reset(locTrackerSpy);
        // ........
        assertEquals(locationToString(instrTestLocationManagerSpy.mockLocation), locationToString(acLocation.getValue()));
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());


        // THEN some time later
        // - LocationManager is STARTED
        // - LocTracker task SAVE_POSITION is active
        // - LocTracker task RELEASE_PACKETS_WITH_LOCATION is NOT active
        // - LocTracker task SAVE_POSITION has run once
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION is NOT active
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION run 3 times
        // - packets are RELEASED
        // ........
        joinWaitingThread(waitingThread_C);
        // ........
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        // ........
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // ........
        verify(mainLoopSpy, never()).releasePacketsOnRestoredLocation();
        // ........
        verify(locTrackerSpy, times(2)).saveNewPosition();
        verify(locTrackerSpy, never()).releaseWaitingPacketsTaskCallback();
        // ........
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
    }

    @Test  // READY
    public void lt26_with_trackingOn_locatingNotAvailable_noLastLocation__whenTimeout__releases_withNullLocation() {


        // ...........................................................
        // MainLoop engine    --S---\---\---\---\-------\---
        // =releaseOnRestore  ------\---\---\---1-----------

        // LocTrack engine    -------------------------------
        // =savePositions     -------------------------------
        // =releasePackets    -------------------------------
        // (releaseNow)       ------------------\------------
        //                    --1-------------2----3---------

        timeoutMs_A =
                /* 1 */ timeRestartMainLoop
                /* 2 */ + (intervalRestoreLocating + timeRunTasks) * 3 + intervalRestoreLocating / 2;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalRestoreLocating;

        mainLoopSpy.doChosenTasks(EMainTask.RELEASE_PACKETS_ON_RESTORED_LOCATION);
        prepTask(fConfig, false, 0, 0, taskReleasePackets);

        // WITH
        // - tracking on
        // - locating NOT available
        // - NO last Location
        // - packets waiting for location scheduled
        // ........
        doReturn(true).when(appStateSpy).isTrackingOn();
        assertTrue(appStateSpy.isTrackingOn());
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.NETWORK_OFF));
        assertFalse(appStateSpy.isLocatingAvailableCheck());
        // ........
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        // ........
        verify(locTrackerSpy, times(1)).releasePacketsWaitingForLocation();
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(infoSpy, times(1)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, times(1)).askEnableTracking(anyBoolean(), anyInt(), isNull());
        viewWithTextId(R.string.dialog_enable_tracking_loctracker).check(isShowing());


        // THEN
        // - before TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION
        // STATUS
        // - LocationManager is NOT started
        // - LocTracker task SAVE_POSITION is NOT active
        // - LocTracker task RELEASE_PACKETS_WITH_LOCATION is NOT active
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION is active
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION run 3 times
        // - packets are not released
        // ........
        joinWaitingThread(waitingThread_A);
        // ........
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        // ........
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertTrue(taskMainReleaseOnRestored.isActive());
        // ........
        verify(mainLoopSpy, times(3)).releasePacketsOnRestoredLocation();
        // ........
        verify(locTrackerSpy, never()).saveNewPosition();
        verify(locTrackerSpy, never()).releaseWaitingPacketsTaskCallback();
        // ........
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());


        // WHEN expired TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION
        // ........
        joinWaitingThread(waitingThread_B);


        // THEN
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION is NOT active
        // - MainLoop task RELEASE_PACKETS_ON_RESTORED_LOCATION run 4 times (with test-config, prod-config makes it longer)
        // - LocationManager is NOT started
        // - LocTracker task RELEASE_PACKETS_WITH_LOCATION is NOT active
        // - LocTracker task SAVE_POSITION has NEVER run
        // - packets are RELEASED
        // - with NULL location
        // ........
        verify(mainLoopSpy, times(4)).releasePacketsOnRestoredLocation();
        // ........
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        // ........
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // ........
        verify(locTrackerSpy, never()).releaseWaitingPacketsTaskCallback();
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsNow();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        verify(locTrackerSpy, never()).saveNewPosition();
        // ........
        assertNull(acLocation.getValue());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
    }


    /**
     * SCHEDULING PACKET WITH TRACKING ON AND LOCATIING AVAILABLE
     */
    @Test  // READY
    public void lt28_with_trackingOn_locatingAvailable_noAccuracy__releases_after5Reps_withTheLocation() {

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

        locTrackerSpy.getTasks().remove(taskSavePositions);

        // WITH
        // - locating available
        // - Location without accuracy provided by LocationManager
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isTrackingOn());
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
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));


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
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForLocation();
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
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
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
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
        verify(locTrackerSpy, times(nRepsRelease)).releaseWaitingPacketsTaskCallback();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(location5), locationToString(acLocation.getValue()));
        // .......
         assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void lt30_with_trackingOn_locatingAvailable_accuracyTooLow__whenNotImproved___releases_after5Reps_withTheLocation() {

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

        locTrackerSpy.getTasks().remove(taskSavePositions);

        // WITH
        // - locating available
        // - Location without accuracy supplied
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isTrackingOn());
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
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));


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
        verify(locTrackerSpy, times(1)).releasePacketsWaitingForLocation();
        nRelease = 4;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        assertEquals(locationToString(location4), locationToString(locTrackerSpy.getInput()));
        // .......
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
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
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
        verify(locTrackerSpy, times(nRepsRelease)).releaseWaitingPacketsTaskCallback();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(location5), locationToString(acLocation.getValue()));
        // .......
         assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void lt32_with_trackingOn_locatingAvailable_accuracyTooLow__whenImproved___releases_inMidRep_withNewLocation() {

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

        locTrackerSpy.getTasks().remove(taskSavePositions);

        // WITH
        // - locating available
        // - Location without accuracy supplied
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isTrackingOn());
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
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));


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
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForLocation();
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
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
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
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        verify(locTrackerSpy, times(3)).releaseWaitingPacketsTaskCallback();
        // .......
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(location3), locationToString(acLocation.getValue()));
    }

    @Test  // READY
    public void lt34_with_trackingOn_locatingAvailable_accuracyGood___releases_inFistRep_withNewLocation() {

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

        locTrackerSpy.getTasks().remove(taskSavePositions);

        // WITH
        // - locating available
        // - Location with good accuracy supplied instantly
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        assertTrue(appStateSpy.isTrackingOn());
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
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForLocation();
        // ........
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // ........
        assertTrue(taskReleasePackets.isActive());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));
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
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsTaskCallback();
        assertEquals(locationToString(location1), locationToString(locTrackerSpy.getInput()));
        // .......
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
        verify(waitingRoomSpy, times(1)).sendAllPackets(any(Location.class));
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
         assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void lt36_with_trackingOn_locatingAvailable__whenOnLocationChangedNeverCalled___releases_afterTimeout_withLastLocation() {

        // CASE 1: LOCATION MANAGER NEVER STARTS
        // ...........................................................
        // MainLoop engine  --X--------------\-------
        // engine           -------------------------
        // savePositions    -------------------------
        // releasePackets   --0--------------\-------
        //                  --1------------2--------3

        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + (int) (fConfig.TIMEOUT_RELEASE_LOCATION_PACKETS_WAITING_ACCURACY) - intervalReleasePack;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalReleasePack * 3;

        mainLoopSpy.doChosenTasks(RELEASE_LOCATION_PACKETS_WAITING_ACCURACY);
        locTrackerSpy.getTasks().remove(taskSavePositions);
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
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));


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
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForLocation();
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
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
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
        assertFalse(taskMainReleaseOnRestored.isActive());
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
    public void lt38_with_trackingOn_locatingAvailable__whenLocationManagerStopped___releases_afterTimeout_withLastLocation() {

        // MainLoop engine  --X--\--\--------\-------
        // engine           --X--\--\----------------
        // savePositions    -------------------------
        // releasePackets   --0--------------\-------
        //                  --1-------2-------------3

        final int timeoutReleasePackets = (int) (fConfig.TIMEOUT_RELEASE_LOCATION_PACKETS_WAITING_ACCURACY);
        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + intervalReleasePack * 2 + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + timeoutReleasePackets - (intervalReleasePack * 2 + intervalReleasePack / 3) + intervalReleasePack * 3;

        mainLoopSpy.doChosenTasks(RELEASE_LOCATION_PACKETS_WAITING_ACCURACY);
        locTrackerSpy.getTasks().remove(taskSavePositions);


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
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));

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
        verify(locTrackerSpy, times(nPackets)).releasePacketsWaitingForLocation();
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
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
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
        assertFalse(taskMainReleaseOnRestored.isActive());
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
}