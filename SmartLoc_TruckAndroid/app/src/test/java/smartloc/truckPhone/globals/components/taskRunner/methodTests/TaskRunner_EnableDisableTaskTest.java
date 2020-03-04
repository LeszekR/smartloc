package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunner_EnableDisableTaskTest {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }



    // ENABLETASKANDADJUST()
    // =============================================================================================
    @Test
    public void e18_enableTaskAndAdjust__activatesTheTask_andAdjustsInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // DISABLETASKANDADJUST()
    // =============================================================================================
    @Test
    public void f17_disableTaskAndAdjust__deactivatesTheTask_andAdjustsInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}