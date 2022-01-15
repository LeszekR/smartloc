package smartloc.truckphone.features.tracking.controllerTest.locTrackerTest.unitIntegrationTests_READY;

import android.content.Context;
import android.location.Location;

import org.junit.Test;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBase_LocTracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_LONG_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.RODO_DENIED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.prepTask;

public class LocTracker_OtherMethods_Test extends UnitTestBase_LocTracker {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    @Test
    public void createTasks() {
        assertTrue(locTrackerSpy.getTasks().stream().anyMatch(t -> t.id.equals(ELocTask.SAVE_POSITION)));
        assertTrue(locTrackerSpy.getTasks().stream().anyMatch(t -> t.id.equals(ELocTask.RELEASE_PACKETS_WITH_LOCATION)));
    }

    @Test  // FIXME 0: fix test
    public void runAllTasks() {
        Location location = new Location("LR");
        location.setAccuracy(config.MIN_LOCATION_ACCURACY);
//        location.setAltitude(1.1);
//        location.setLatitude(2.2);

        // this will trigger running tasks
        when(utilsTimeMock.nowMillis()).thenReturn(500L);

        // only save position
        // SAVE_POSITIONS task is permanent - it is always active
        locTrackerSpy.runAllTasks(location);
        verify(schedulerMailboxMock, times(1)).savePosition(any());
        verify(waitingRoomMock, never()).sendAllPackets(location);

        // all tasks
        // SAVE_POSITIONS task is permanent - it is always active
        prepTask(config, true, 0, releasePacketsWaiting);
        locTrackerSpy.runAllTasks(location);
        verify(schedulerMailboxMock, times(2)).savePosition(any());
        verify(waitingRoomMock, times(1)).sendAllPackets(location);
    }

    @Test
    public void checkProblems() {
        final Context context = ApplicationProvider.getApplicationContext();

        ProblemArr expectedProblems, actualProblems;


        // initially the problem dialog never shows
        // ...........................................................
        expectedProblems = makeProblemArr(
                PERMISSION_LOC_OFF,
                RODO_DENIED,
                NETWORK_LONG_OFF,
                TRACKING_OFF);
        when(appStateMock.checkForTracking()).thenReturn(expectedProblems);

        actualProblems = locTrackerSpy.checkProblems();

        assertEquals(expectedProblems, actualProblems);
//        verify(infoMock, times(1)).askTrackingUpdateStatus(
//                eq(R.string.dialog_enable_tracking_loctracker),
//                eq(R.string.dialog_enable_tracking_all_fixed),
//                eq(expectedProblems),
//                eq(EShowAskTracking.DIALOG_NEVER));


        // no problems, no dialog
        // ...........................................................
        reset(infoMock);
        locTrackerSpy.setShowProblemDialog(EShowAskTracking.DIALOG_NEVER);
        expectedProblems = null;
        when(appStateMock.checkForTracking()).thenReturn(expectedProblems);

        actualProblems = locTrackerSpy.checkProblems();

        // TU PRZERWAŁEM - fix the test

        assertEquals(expectedProblems, actualProblems);
        verify(infoMock, never()).askTrackingUpdateStatus(anyInt(), anyInt(), any(), any());


        // no problems with dialog
        // ...........................................................
        reset(infoMock);
        locTrackerSpy.setShowProblemDialog(EShowAskTracking.DIALOG_ALWAYS);
        expectedProblems = null;
        when(appStateMock.checkForTracking()).thenReturn(expectedProblems);

        actualProblems = locTrackerSpy.checkProblems();

        assertEquals(expectedProblems, actualProblems);
        verify(infoMock, never()).askTrackingUpdateStatus(anyInt(), anyInt(), any(), any());


        // has problems with dialog
        // ...........................................................
        reset(infoMock);
        locTrackerSpy.setShowProblemDialog(EShowAskTracking.DIALOG_ALWAYS);
        expectedProblems = makeProblemArr(
                PERMISSION_LOC_OFF,
                RODO_DENIED,
                TRACKING_OFF);
        when(appStateMock.checkForTracking()).thenReturn(expectedProblems);

        actualProblems = locTrackerSpy.checkProblems();

        assertEquals(expectedProblems, actualProblems);
//        verify(infoMock, times(1)).askTrackingUpdateStatus(
//                eq(R.string.dialog_enable_tracking_loctracker),
//                eq(R.string.dialog_enable_tracking_all_fixed),
//                eq(expectedProblems),
//                eq(EShowAskTracking.DIALOG_ALWAYS));
    }
}