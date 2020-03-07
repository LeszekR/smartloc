package smartloc.truckPhone.features.tracking.controllerTest.locTrackerTest.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerMeth_checkProblems_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // CHECK PROBLEMS
    // =============================================================================================
    @Test
    public void n30_checkProblems_forLocTracker__whenProblemsExist__returnsTheProblems() {
        // check each problem from LocTracker checklist
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void n32_checkProblems_forLocTracker__whenNoProblems__returnsEmptyList() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void n34_checkProblems_forMainLoop__whenProblemsExist__returnsTheProblems() {
        // check each problem from MainLoop checklist
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void n36_checkProblems_forMainLoop__whenNoProblems__returnsEmptyList() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}