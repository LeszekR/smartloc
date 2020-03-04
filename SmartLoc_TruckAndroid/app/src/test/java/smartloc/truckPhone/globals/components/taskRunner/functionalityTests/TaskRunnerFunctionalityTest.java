package smartloc.truckPhone.globals.components.taskRunner.functionalityTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerFunctionalityTest {

    private final String TAG = getClass().getSimpleName();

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
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c02_activeTask__whenDisabled__stopsRunning() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c03_activeTask__whenEnabled__doesntCallAdjustInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // FORCE RESTART
    // ============================================================================================
    @Test
    public void c04_activeTask__whenEnabledWithNReps_andNoForceRestart__doesntChangeNReps_onlyFinishesPrevSetOfReps() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c05_activeTask__whenEnabledWithNReps_andForceRestart__changesNReps() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c06_activeTask__whenEnabledWithForceRestart__restartsEngine() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // RUN INSTANTLY IF RUNONSTART
    // ============================================================================================
    @Test
    public void c07_runOnStart_withNoForceRestart__doesntRunTaskInstantly() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c08_runOnStart_withForceRestart__runsTaskInstantly() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c09_withVoid_enabledWithRunOnStart__runsImmediately() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c10_withNotVoid__enabledWithRunOnStart__runsMaxAfter2S_andWithNewValue() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // TASK WITH NREPS RUNS ONLY NREPS
    // ============================================================================================
    @Test
    public void c11_afterNReps__taskDeactivates() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    //(notCreatedYet:StoreReps)
    @Test
    public void c13_withOnlySomeNRepsLeft__whenTaskRunnerCreated__onlyRemainingRepsRun_() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c14_taskWithNReps1__runsOnlyOnce_andDisablesItself() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // SETTASKINTEVAL SETS TASK INTERVAL
    // ============================================================================================
    @Test
    public void c15_whenSetTaskInteval__taskIntervalIsChanged() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // ACTIVATETASK
    // ============================================================================================
    @Test
    public void c16_activateTask__doesNotCallAdjustInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c17_activateTask__makesTaskActive() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // FINISHED TASK AUTO-DEACTIVATES
    // ============================================================================================
    @Test
    public void c18_whenNRepsReachZero__taskDeactivates_andIntervalIsAdjusted() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c19_withTasksDependentOnExternalDataFinished__RELEASE_PACKETS_WAITING_deactivates_andIntervalIsAdjusted() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c20_selfSetNextRunTask__deacitivatesItself_andIntervalIsAdjusted() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // SAVE RESOURCES - ONLY ADJUST INTERVAL WHEN NECESSARY, ONLY RESTART WHEN NECESSARY
    // ============================================================================================
    @Test
    public void c21_whenNewIntervalSame__adjustInterval__doesNothing() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c22_whenEnable_andNewIntervalDifferentFromCurrentInterval__thenIntervalIsAdjusted() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c23_whenDisable_andNewIntervalDifferentFromCurrentInterval__thenIntervalIsAdjusted() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c24_whenIntervalUnchanged__thenAdjustIntervalDoesntCallRestart() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c25_intervalIsDefinedOnlyBy_active_andGreaterThanZeroNReps_tasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // INTERVAL ADJUSTS AUTOMATICALLY
    // ============================================================================================
    @Test
    public void c26_whenNRepsTask_GetsDownToZero__adjustIntervalIsCalled() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c27_whenSelfSetNextRunTask_turnsItselfOff__adjustIntervalIsCalled() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // ON CREATE AND ON START RUN IMMEDIATELY EXPIRED TIME TASKS
    // ============================================================================================
    @Test
    public void c28_whenTasrRunnerCreated__tasksWithoutSaveTime_runImmediately() {
//        when created TaskRunner then all tasks with no saveTime run
//        when created TaskRunner then all tasks with saveTime run if time due
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c29_whenTaskRunnerCreated__saveTimeTasks_dontRunUnlessDue() {
//        when stopped and started TaskRunner then only tasks with timeNextRun expired run   others dont
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c30_whenStopAndStart__TasksWithoutSaveTime_dontRunUnlessDue() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c31_whenStopAndStart__saveTimeTasks_dontRunUnlessDue() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // RUN CONSTANTLY AT INTERVALS
    // ============================================================================================
    @Test
    public void c32_tasksRun_withDifferentIntervals() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // RUN ONLY QUALIFIED TASKS
    // ============================================================================================
    @Test
    public void c33_onlyActiveTasks_run() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c34_onlyTimeDueTasks_run() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c35_onlyNRepsGreaterThanZeroTasks_run() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // STOP ALL TASKS ON STOP
    // ============================================================================================
    @Test
    public void c36_whenTaskRunnerStop__allTasksStopRunning() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // SELFSETNEXTRUN + NREPS TASKS KEEP RUNNING AFTER FAILURE
    // ============================================================================================
    @Test
    public void c37_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c38_taskWith_selfSetNextRun_andNReps__stopsAfterSuccess() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
