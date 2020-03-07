package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_Constructor_Test {

    private final String TAG = getClass().getSimpleName();


    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // CONSTRUCTOR
    // =============================================================================================
    @Test
    public void b02_whenTaskRunnerIsCreated__forEachStoreTimeTask_restoresTimeNextRun() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void b04_whenTaskRunnerIsCreated__forEachNoStoreTimeTask_setsTimeMinus1() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void a03_createTasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void a05_addNewTask() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}