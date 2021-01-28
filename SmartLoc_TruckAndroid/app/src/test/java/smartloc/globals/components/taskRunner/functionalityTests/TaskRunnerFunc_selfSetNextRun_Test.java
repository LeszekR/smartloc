package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.exceptions.MException;
import smartloc.unitTestTools.EUnitTestException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.unitTestTools.TestUtils.prepTask;


public class TaskRunnerFunc_selfSetNextRun_Test extends TaskRunnerFunc {

    // SELFSETNEXTRUN + NREPS TASKS KEEP RUNNING AFTER FAILURE
    // ============================================================================================
    @Test
    public void c37_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure() {

        // ...........................................................
        // IMPORTANT:
        // This engine flow model shows "x" BEFORE the call to runAllTasks() where void_4 gets disabled.
        // This is for test purposes only. Actualy disabling success-dependant task is done by TaskRunner
        // immediately AFTER the task is run, by checking with task's owner whether the task succeeded.
        // It is done in adjustEngineSpeed() called immediately after running all active tasks.
        // This test does NOT actually disable the task on "x" but changes its should-run answer to
        // "false" in the task's test-double owner. That results in correct behaviour of TaskRunner -
        // the task is run one last time and disabled.
        // ...........................................................
        // engine_____  --S--\--\--\--c------i--  ------------
        // interval: 4  --\--------2----------\--  ---------\--
        // interval: 1  --\--\--\--\-x\----------  ------------
        //              --1--2--3--4-56-------7--  ------------

        // with - 1 rep
        prepTask(true, null, 0, interval4, void_1, fConfig);
        prepTask(false, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);
        prepTask(true, 1, 0, interval1, void_4_nReps_3_storeTime_runSetter, fConfig);
        taskOwnerWithSuccess.getShouldRunMap().put(void_4_nReps_3_storeTime_runSetter.id, true);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 + timeRunTasks
                /* 5 */ + interval1 / 2;
        timeoutMs_LONG = timeoutMs_SHORT
                /* 6 */ + interval1 / 2 + timeRunTasks
                /* 7 */ + timeRestartEngine + (interval4 - interval1) + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, interval1 / 10);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, interval1 / 10);
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_SHORT);
        taskOwnerWithSuccess.getShouldRunMap().put(void_4_nReps_3_storeTime_runSetter.id, false);
        System.out.println("taskOwnerWithSuccess ==> void_4_nReps_3_storeTime_runSetter SUCCESS = false");
        assertEquals(interval1, runnerVoid.getLoopInterval());  // small loopInterval
        // ...........
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();
        // ...........
        assertFalse(engineVoid.isRunning());

        // then
        // - loopInterval is adjusted
        // - finished task with nextRunSetter gets disabled after success
        // - engine restarts when nReps-task gets disabled
        assertEquals(interval4, runnerVoid.getLoopInterval());
        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
        nVoid1 += 3;
        nVoid4 += 5;
        nStartLoop += 4;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void c38_taskWith_selfSetNextRun_andNReps__stopsAfterSuccess() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
