package smartloc.truckphone.globals.components.taskRunner.methodTests;

import org.junit.Test;

import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBase_TaskRunner;

public class TaskRunnerMeth_SetTaskEnableParams_Test  extends UnitTestBase_TaskRunner {

    // SET TASK INTERVAL()
    // ==============================================================================================
    //
    @Test
    public void g16_setTaskInterval__changesLoopTaskInterval_andAdjustsInterval() {
        /** TESTED IN: {@link smartloc.truckphone.globals.components.taskRunner.functionalityTests.TaskRunnerFunc_selfSetNextRun_Test#a03_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure()} */
    }


    // SET TASK ACTIVE
    // ==============================================================================================
    @Test
    public void o40_setTaskActive__whenTaskRunnerRunning__inactiveTask_startsRunning() {
        /** TESTED IN: {@link smartloc.truckphone.globals.components.taskRunner.functionalityTests.TaskRunnerFunc_EnableDisable_Test#c01_notActiveTask__whenEnabled__taskStartsRunning()} */
    }


    @Test
    public void o41_setTaskActive__whenTaskRunnerRunning__activeTask_keepsRunning() {
        /** TESTED IN: {@link smartloc.truckphone.globals.components.taskRunner.functionalityTests.TaskRunnerFunc_EnableDisable_Test#c07_activeTask__whenEnabled_noTaskRestart__doesntCallAdjustEngineSpeed()} */
    }
}