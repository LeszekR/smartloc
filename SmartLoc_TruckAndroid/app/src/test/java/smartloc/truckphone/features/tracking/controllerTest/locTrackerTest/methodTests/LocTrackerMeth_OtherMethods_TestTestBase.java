package smartloc.truckphone.features.tracking.controllerTest.locTrackerTest.methodTests;

import android.location.Location;

import org.junit.Test;

import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.testImplementations.LocTrackerTestBase;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static smartloc.truckphone.unitTestTools.UnitTestUtils.prepTask;

public class LocTrackerMeth_OtherMethods_TestTestBase extends LocTrackerTestBase {


    private final String TAG = getClass().getSimpleName();


    // =============================================================================================
    @Test
    public void createTasks() {
        assertTrue(locTrackerSpy.getTasks().stream().anyMatch(t -> t.id.equals(ELocTask.SAVE_POSITION)));
        assertTrue(locTrackerSpy.getTasks().stream().anyMatch(t -> t.id.equals(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION)));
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

        // only save position
        prepTask(fConfig, true, 0, savePositions);
        locTrackerSpy.runAllTasks(location);
        verify(schedulerMailboxMock, times(1)).savePosition(any());
        verify(waitingRoomMock, never()).sendAllPackets(location);

        // all tasks
        prepTask(fConfig, true, 0, savePositions);
        prepTask(fConfig, true, 0, releasePacketsWaiting);
        locTrackerSpy.runAllTasks(location);
        verify(schedulerMailboxMock, times(2)).savePosition(any());
        verify(waitingRoomMock, times(1)).sendAllPackets(location);
    }

    @Test
    public void checkProblems() {
    }

    @Test
    public void getLastLocation() {
    }
}