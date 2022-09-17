package smartloc.truckphone.globals.components.taskRunner.methodTests;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_SetTaskNextRun_Test {


    @Test
    public void taskWithNextRunSetter__whenDoesntSetTaskNetRun__doesNotChange_NReps_norTimeNext() {
        /** TESTED IN: {@link smartloc.truckphone.globals.components.taskRunner.functionalityTests.TaskRunnerFunc_selfSetNextRun_Test#a03_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure()} */
    }

    @Test
    public void taskWithNextRunSetter__whenSetsTaskNextRun__changes_NReps_andTimeNext_andEventuallyStops() {
        /** TESTED IN: {@link smartloc.truckphone.globals.components.taskRunner.functionalityTests.TaskRunnerFunc_selfSetNextRun_Test#a03_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure()} */
    }

    @Test
    public void taskWithoutSelfSetNextRun_andNRepsOne__stopsAfterRun() {
        /** TESTED IN: {@link smartloc.truckphone.globals.components.taskRunner.functionalityTests.TaskRunnerFunc_selfSetNextRun_Test#a03_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure()} */
    }
}