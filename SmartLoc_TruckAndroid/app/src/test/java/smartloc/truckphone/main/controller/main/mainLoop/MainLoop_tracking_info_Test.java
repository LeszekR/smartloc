package smartloc.truckphone.main.controller.main.mainLoop;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.toolsForUnitTests.unitTestUtils.EUnitTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class MainLoop_tracking_info_Test {

    // TODO 0: implement tests

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // SHOWING TRACKING INFO
    // =============================================================================================
    @Test
    public void d02_onTrackingBecameUnavailable__runAllTasksShowsReminders_withTitleTrackingIsImpossible_andProblemsThatWereFound() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void d04_onTrackingBecameUnavailable_andAppNotVisible__runAllTasksShowsNotification() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void d06_onTrackingBecameUnavailable_andMainActivityOnTop__runAllTasksChangesTrackingButton() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void d08_onTrackingBecameAvailable_andMainAcrivityOnTop__changesTrackingButton_toGreen() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

}