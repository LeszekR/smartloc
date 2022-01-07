package smartloc.truckphone.features.tracking.controllerTest.locTrackerTest.unitIntegrationTests_READY;

import android.content.Context;
import android.location.Location;

import org.junit.Test;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.R;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBase_LocTracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_LONG_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.RODO_DENIED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.truckphone.utilsForUnitTests.unitTestTools.UnitTestUtils.makeProblemArr;
import static smartloc.truckphone.utilsForUnitTests.unitTestTools.UnitTestUtils.prepTask;

public class LocTracker_OtherMethods_Test extends UnitTestBase_LocTracker {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    // =============================================================================================
    @Test
    public void createTasks() {
        assertTrue(locTrackerSpy.getTasks().stream().anyMatch(t -> t.id.equals(ELocTask.SAVE_POSITION)));
        assertTrue(locTrackerSpy.getTasks().stream().anyMatch(t -> t.id.equals(ELocTask.RELEASE_PACKETS_WITH_POSITION)));
    }

    @Test
    public void runAllTasks() {
        Location location = new Location("LR");
        double alt = 1.1;
        double lat = 2.2;
        location.setAltitude(alt);
        location.setLatitude(lat);
        final Position position = new Position("155", Double.toString(alt), Double.toString(lat));

        when(utilsTimeMock.nowMillis()).thenReturn(500L);
//        ArgumentCaptor<IELoopTask> captor = ArgumentCaptor.forClass(IELoopTask.class);
//        doNothing().when(mainLoopMock).disableTask(captor.capture());
//        doNothing().when(mainLoopMock).disableTask(isA(IELoopTask.class));
//        doNothing().when(mainLoopMock).disableTask(EMainTask.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED);

        // only save position
        prepTask(fConfig, true, 0, savePositions);
        locTrackerSpy.runAllTasks(location);
        verify(schedulerMailboxMock, times(1)).savePosition(any());
        verify(waitingRoomMock, never()).sendAllPackets(location);

        // TODO 0: test fails because mock MainLoop.TAG = null - correct it for the test
        // TU PRZERWAŁEM - fix the test

        // all tasks
        prepTask(fConfig, true, 0, savePositions);
        prepTask(fConfig, true, 0, releasePacketsWaiting);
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
        verify(infoMock, times(1)).askTrackingUpdateStatus(
                eq(R.string.dialog_enable_tracking_loctracker),
                eq(R.string.dialog_enable_tracking_all_fixed),
                eq(expectedProblems),
                eq(Info.EShowAskEnableTracking.DIALOG_NEVER));


        // no problems, no dialog
        // ...........................................................
        reset(infoMock);
        locTrackerSpy.setShowProblemDialog(Info.EShowAskEnableTracking.DIALOG_NEVER);
        expectedProblems = null;
        when(appStateMock.checkForTracking()).thenReturn(expectedProblems);

        actualProblems = locTrackerSpy.checkProblems();

        // TU PRZERWAŁEM - fix the test

        assertEquals(expectedProblems, actualProblems);
        verify(infoMock, never()).askTrackingUpdateStatus(anyInt(), anyInt(), any(), any());


        // no problems with dialog
        // ...........................................................
        reset(infoMock);
        locTrackerSpy.setShowProblemDialog(Info.EShowAskEnableTracking.DIALOG_ALWAYS);
        expectedProblems = null;
        when(appStateMock.checkForTracking()).thenReturn(expectedProblems);

        actualProblems = locTrackerSpy.checkProblems();

        assertEquals(expectedProblems, actualProblems);
        verify(infoMock, never()).askTrackingUpdateStatus(anyInt(), anyInt(), any(), any());


        // has problems with dialog
        // ...........................................................
        reset(infoMock);
        locTrackerSpy.setShowProblemDialog(Info.EShowAskEnableTracking.DIALOG_ALWAYS);
        expectedProblems = makeProblemArr(
                PERMISSION_LOC_OFF,
                RODO_DENIED,
                TRACKING_OFF);
        when(appStateMock.checkForTracking()).thenReturn(expectedProblems);

        actualProblems = locTrackerSpy.checkProblems();

        assertEquals(expectedProblems, actualProblems);
        verify(infoMock, times(1)).askTrackingUpdateStatus(
                eq(R.string.dialog_enable_tracking_loctracker),
                eq(R.string.dialog_enable_tracking_all_fixed),
                eq(expectedProblems),
                eq(Info.EShowAskEnableTracking.DIALOG_ALWAYS));
    }
}