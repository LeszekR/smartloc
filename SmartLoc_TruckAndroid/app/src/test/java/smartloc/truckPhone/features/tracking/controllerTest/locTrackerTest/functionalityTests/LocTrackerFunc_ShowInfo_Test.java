package smartloc.truckPhone.features.tracking.controllerTest.locTrackerTest.functionalityTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;


// =================================================================================================
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerFunc_ShowInfo_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // SHOWING TRACKING INFO
    // ============================================================================================
    @Test
    public void d02_onTrackingBecameUnavailable__runAllTasksShowsReminders_withTitleTrackingIsImpossible_andProblemsThatWereFound() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    // ---------------------------------------------------------------------------------------------
    public void d04_onTrackingBecameUnavailable_andAppNotVisible__runAllTasksShowsNotification() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    // ---------------------------------------------------------------------------------------------
    public void d06_onTrackingBecameUnavailable_andMainAcrivityOnTop__runAllTasksChangesTrackingButton() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}