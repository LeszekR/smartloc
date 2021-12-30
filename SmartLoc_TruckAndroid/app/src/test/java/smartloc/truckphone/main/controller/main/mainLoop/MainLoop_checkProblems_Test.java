package smartloc.truckphone.main.controller.main.mainLoop;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utilsForUnitTests.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class MainLoop_checkProblems_Test {

    // TODO 0: implement tests

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // CHECK PROBLEMS
    // ==============================================================================================
    @Test
    public void n30_checkProblems_forLocTracker__whenProblemsExist__returnsTheProblems() {
        // check each problem from LocTracker checklist
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void n32_checkProblems_forLocTracker__whenNoProblems__returnsEmptyList() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void n34_checkProblems_forMainLoop__whenProblemsExist__returnsTheProblems() {
        // check each problem from MainLoop checklist
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void n36_checkProblems_forMainLoop__whenNoProblems__returnsEmptyList() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }
}