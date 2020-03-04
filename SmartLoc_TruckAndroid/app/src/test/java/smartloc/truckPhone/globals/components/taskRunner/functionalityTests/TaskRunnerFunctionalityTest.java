package smartloc.truckPhone.globals.components.taskRunner.functionalityTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerFunctionalityTest {

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // ENABLE DISABLE TASKS
    // ============================================================================================
    @Test
    public void c01_notActiveTask__whenEnabled__startsRunning() {
    }

    @Test
    public void c02_activeTask__whenDisabled__stopsRunning() {
    }

    @Test
    public void c03_activeTask__whenEnabled__doesntCallAdjustInterval() {
    }


    // FORCE RESTART
    // ============================================================================================
    @Test
    public void c04_activeTask__whenEnabledWithNReps_andNoForceRestart__doesntChangeNReps_onlyFinishesPrevSetOfReps() {
    }

    @Test
    public void c05_activeTask__whenEnabledWithNReps_andForceRestart__changesNReps() {
    }

    @Test
    public void c06_activeTask__whenEnabledWithForceRestart__restartsEngine() {
    }


    // RUN INSTANTLY IF RUNONSTART
    // ============================================================================================
    @Test
    public void c07_runOnStart_withNoForceRestart__doesntRunTaskInstantly() {
    }

    @Test
    public void c08_runOnStart_withForceRestart__runsTaskInstantly() {
    }

    @Test
    public void c09_withVoid_enabledWithRunOnStart__runsImmediately() {
    }

    @Test
    public void c10_withNotVoid__enabledWithRunOnStart__runsMaxAfter2S_andWithNewValue() {
    }


    // TASK WITH NREPS RUNS ONLY NREPS
    // ============================================================================================
    @Test
    public void c11_afterNReps__taskDeactivates() {
    }

    @Test
    public void c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun() {
    }

    //(notCreatedYet:StoreReps)
    @Test
    public void c13_withOnlySomeNRepsLeft__whenTaskRunnerCreated__onlyRemainingRepsRun_() {
    }

    @Test
    public void c14_taskWithNReps1__runsOnlyOnce_andDisablesItself() {
    }


    // SETTASKINTEVAL SETS TASK INTERVAL
    // ============================================================================================
    @Test
    public void c15_whenSetTaskInteval__taskIntervalIsChanged() {
    }


    // ACTIVATETASK
    // ============================================================================================
    @Test
    public void c16_activateTask__doesNotCallAdjustInterval() {
    }

    @Test
    public void c17_activateTask__makesTaskActive() {
    }


    // FINISHED TASK AUTO-DEACTIVATES
    // ============================================================================================
    @Test
    public void c18_whenNRepsReachZero__taskDeactivates_andIntervalIsAdjusted() {
    }

    @Test
    public void c19_withTasksDependentOnExternalDataFinished__RELEASE_PACKETS_WAITING_deactivates_andIntervalIsAdjusted() {
    }

    @Test
    public void c20_selfSetNextRunTask__deacitivatesItself_andIntervalIsAdjusted() {
    }


    // SAVE RESOURCES - ONLY ADJUST INTERVAL WHEN NECESSARY, ONLY RESTART WHEN NECESSARY
    // ============================================================================================
    @Test
    public void c21_whenNewIntervalSame__adjustInterval__doesNothing() {
    }

    @Test
    public void c22_whenEnable_andNewIntervalDifferentFromCurrentInterval__thenIntervalIsAdjusted() {
    }

    @Test
    public void c23_whenDisable_andNewIntervalDifferentFromCurrentInterval__thenIntervalIsAdjusted() {
    }

    @Test
    public void c24_whenIntervalUnchanged__thenAdjustIntervalDoesntCallRestart() {
    }

    @Test
    public void c25_intervalIsDefinedOnlyBy_active_andGreaterThanZeroNReps_tasks() {
    }


    // INTERVAL ADJUSTS AUTOMATICALLY
    // ============================================================================================
    @Test
    public void c26_whenNRepsTask_GetsDownToZero__adjustIntervalIsCalled() {
    }

    @Test
    public void c27_whenSelfSetNextRunTask_turnsItselfOff__adjustIntervalIsCalled() {
    }


    // ON CREATE AND ON START RUN IMMEDIATELY EXPIRED TIME TASKS
    // ============================================================================================
    @Test
    public void c28_whenTasrRunnerCreated__tasksWithoutSaveTime_runImmediately() {
//        when created TaskRunner then all tasks with no saveTime run
//        when created TaskRunner then all tasks with saveTime run if time due
    }

    @Test
    public void c29_whenTaskRunnerCreated__saveTimeTasks_dontRunUnlessDue() {
//        when stopped and started TaskRunner then only tasks with timeNextRun expired run   others dont
    }

    @Test
    public void c30_whenStopAndStart__TasksWithoutSaveTime_dontRunUnlessDue() {
    }

    @Test
    public void c31_whenStopAndStart__saveTimeTasks_dontRunUnlessDue() {
    }


    // RUN CONSTANTLY AT INTERVALS
    // ============================================================================================
    @Test
    public void c32_tasksRun_withDifferentIntervals() {
    }


    // RUN ONLY QUALIFIED TASKS
    // ============================================================================================
    @Test
    public void c33_onlyActiveTasks_run() {
    }

    @Test
    public void c34_onlyTimeDueTasks_run() {
    }

    @Test
    public void c35_onlyNRepsGreaterThanZeroTasks_run() {
    }


    // STOP ALL TASKS ON STOP
    // ============================================================================================
    @Test
    public void c36_whenTaskRunnerStop__allTasksStopRunning() {
    }


    // SELFSETNEXTRUN + NREPS TASKS KEEP RUNNING AFTER FAILURE
    // ============================================================================================
    @Test
    public void c37_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure() {
    }

    @Test
    public void c38_taskWith_selfSetNextRun_andNReps__stopsAfterSuccess() {
    }
}
