package smartloc.truckphone.features.tracking.controllerTest.locTrackerTest.methodTests;

import android.location.Location;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.testImplementations.TestBaseLocTracker;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerMeth_OtherMethods_Test extends TestBaseLocTracker {


    private final String TAG = getClass().getSimpleName();


    // =============================================================================================
    @Test
    public void createTasks() {
        assertTrue(locTrackerSpy.getTasks().stream().anyMatch(t -> t.id.equals(ELocTask.SAVE_POSITION)));
        assertTrue(locTrackerSpy.getTasks().stream().anyMatch(t -> t.id.equals(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION)));
    }

    @Test
    public void runAllTasks() {
        // TU PRZERWAŁEM - Location is never created - is null - why??
        Location location = new Location("LR");
        double alt = 1.1;
        double lat = 2.2;
        location.setAltitude(alt);
        location.setLatitude(lat);
        final Position position = new Position("155", Double.toString(alt), Double.toString(lat));

        when(utilsTimeMock.nowMillis()).thenReturn(500L);
        when(positionFactoryMock.getWithShortTimestamp(any())).thenReturn(position);
        locTrackerSpy.getTask(ELocTask.SAVE_POSITION).setActive(true);

        locTrackerSpy.runAllTasks(location);
        verify(schedulerMailboxMock, times(1)).savePosition(position);
    }

    @Test
    public void checkProblems() {
    }

    @Test
    public void getLastLocation() {
    }
}