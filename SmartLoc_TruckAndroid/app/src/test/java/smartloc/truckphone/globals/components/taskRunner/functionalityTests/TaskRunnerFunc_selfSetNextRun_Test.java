package smartloc.truckphone.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBase_TaskRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.prepTask;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.prepTaskWithInterval;


public class TaskRunnerFunc_selfSetNextRun_Test extends UnitTestBase_TaskRunner {

    // LEGEND
    // T - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
    // S - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
    // c - engine restarts once with interval = time to closest task
    // i - engine restarts once with interval = shortest task interval
    // x - engine is stopped
    // y - TaskRunner runs last reps and stops engine
    // _ - engine is stopped
    //
    // 0 - task is enabled but does not run
    // 1 - task is enabled and runs immediately
    // 2 - task runs sooner than its interval
    // 3 - task runs its last rep and gets disabled
    // x - task is disabled


    // SELFSETNEXTRUN + NREPS TASKS KEEP RUNNING AFTER FAILURE
    // =============================================================================================
    @Test
    public void a03_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure() {

        // ...........................................................
        // IMPORTANT:
        // This engine flow model shows "x" BEFORE the call to runAllTasks() where void_4 gets disabled.
        // This is for test purposes only. Actualy disabling hasSuccess-dependant task is done by TaskRunner
        // immediately AFTER the task is run, by checking with task's owner whether the task succeeded.
        // It is done in adjustEngineSpeed() called immediately after running all active tasks.
        // This test does NOT actually disableAutoActivation the task on "x" but changes its should-run answer to
        // "false" in the task's test-double owner. That results in correct behaviour of TaskRunner -
        // the task is run one last time and disabled.
        // ...........................................................
        // engine       --S--\--\--\--c--------i-----------\-
        // interval: 4  --\--------2-----------2-----------\-
        // success?: 4  --\--\--\--\-x\--------3-------------
        //              --1--2--3--4-5--6------7-8-----------

        // with - 1 rep
        prepTaskWithInterval(fConfig, true, 0, interval4, void_1_unlimit);
        prepTask(fConfig, false, 100, 0, void_3_nReps_1);
        prepTask(fConfig, true, 2, 0, void_4_nReps_3_runSetter);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_runSetter.id, false);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 + timeRunTasks
                /* 5 */ + interval1 / 2;
        timeoutMs_B = timeoutMs_A
                /* 6 */ + interval1 / 2 + interval1 / 2;
        timeoutMs_C = timeoutMs_B
                /* 7 */ + interval4 - (interval1 / 2 * 3) + timeRunTasks + timeNewTimerTask
                /* 8 */ + interval1 / 2;
        timeoutMs_D = timeoutMs_C
                /* 8 */ + interval4 - interval1 / 2 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_A = justStartWaiting(timeoutMs_A, interval1 / 10);
        waitingThread_B = justStartWaiting(timeoutMs_B, interval1 / 10);
        waitingThread_C = justStartWaiting(timeoutMs_C, interval1 / 10);
        waitingThread_D = justStartWaiting(timeoutMs_D, interval1 / 10);
        runnerVoid.startTaskLoop(null);
        // ...........
        /* 5 */
        joinWaitingThread(waitingThread_A);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_runSetter.id, true);
        System.out.println("taskOwnerWithSuccess ==> void_4_nReps_3_storeTime_runSetter SUCCESS = true");
        assertEquals(interval1, runnerVoid.getLoopInterval());  // small loopInterval
        // ...........
        // Task with nextRunSetter should have its timeNextRun set to approx. its interval less INTERVAL_BASE.
        // This should have caused TaskRunner.loopInterval to be set to this timeNextRun for next run.
        /* 6 */
        joinWaitingThread(waitingThread_B);
        assertTrue(runnerVoid.getLoopInterval() > fConfig.INTERVAL_FAILED_TASK_COMMON);  // small loopInterval
        assertTrue(runnerVoid.getLoopInterval() <= interval4 - fConfig.INTERVAL_FAILED_TASK_COMMON);  // small loopInterval
        // ...........
        /* 8 */
        joinWaitingThread(waitingThread_C);
        nVoid1 += 3;
        nVoid4 += 6;
        nStartLoop += 4;
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_D);
        runnerVoid.stop();
        // ...........
        assertFalse(engineVoid.isRunning());

        // then
        // - loopInterval is adjusted
        // - finished task with nextRunSetter gets disabled after hasSuccess
        // - engine restarts when nReps-task gets disabled
        assertEquals(interval4, runnerVoid.getLoopInterval());
        assertFalse(void_4_nReps_3_runSetter.isActive());
        nVoid1 += 1;
        // nVoid4: task Void_4 stopped before, nVoid4 has not changed
        // nStartLoop: engine was not restarted since
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void c38_taskWith_selfSetNextRun_andNReps__stopsAfterSuccess() {
        /** TESTED IN: {@link TaskRunnerFunc_selfSetNextRun_Test#c37_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure()} ()} */
        System.out.println("Tested in another TaskRunner test");
    }


    /**
     * SET TASK PARAMS
     */
    // =============================================================================================
    @Test
    public void c15_whenSetTaskInterval__taskIntervalIsChanged() {
        /** TESTED IN: {@link TaskRunnerFunc_selfSetNextRun_Test#c37_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure()} */
        System.out.println("Tested in another TaskRunner test");
    }
}
