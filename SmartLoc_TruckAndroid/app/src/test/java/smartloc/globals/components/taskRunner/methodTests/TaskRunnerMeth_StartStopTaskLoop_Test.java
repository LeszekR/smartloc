package smartloc.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.exceptions.MException;
import smartloc.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_StartStopTaskLoop_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    /** START TASK LOOP() */
    // ==============================================================================================
    @Test
    public void c14_startTaskLoop__startsTaskRunnerEngine() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c16_withEngineHalted_andSomeTasksTimeExpired__whenStartTaskLoop__runsAllExpiredTasksImmediately() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c18_withEngineHalted_andTasksSoonDue__whenStartTaskLoop__runsTasksAtTheirNextRunTime() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    /** STOP TASK LOOP() */
    @Test
    public void c40_stopTaskLoop__stopsTaskRunnerEngine() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}