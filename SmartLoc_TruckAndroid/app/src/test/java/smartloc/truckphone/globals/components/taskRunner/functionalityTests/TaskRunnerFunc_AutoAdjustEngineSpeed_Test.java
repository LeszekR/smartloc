package smartloc.truckphone.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBase_TaskRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.truckphone.utilsForUnitTests.unitTestTools.UnitTestUtils.prepTask;
import static smartloc.truckphone.utilsForUnitTests.unitTestTools.UnitTestUtils.prepTaskWithInterval;


public class TaskRunnerFunc_AutoAdjustEngineSpeed_Test extends UnitTestBase_TaskRunner {

    /** LEGEND */
    // T - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
    // S - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
    // c - engine restarts once with interval = time to closest task
    // i - engine restarts once with interval = shortest task interval
    //
    // 0 - task is enabled but does not run
    // 1 - task is enabled and runs immediately
    // 2 - task runs sooner than its interval
    // 3 - task runs its last rep and gets disabled
    // x - task is disabled


    /**
     * INTERVAL ADJUSTS AUTOMATICALLY
     */
    // =============================================================================================
    @Test
    public void c26_whenNRepsTask_getsDownToZero__adjustEngineSpeed_isCalled() {

        // ...........................................................
        // engine_____  --S--c-----i--------\--  ------\----
        // interval: 1  --\--3-----------------  -----------
        // interval: 3  --\--------\--------\--  ------\----
        //              --1-23-----4--------5--  -----------

        // with - 1 rep
        prepTask(fConfig, true, 2, 0, void_1_nReps_2);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 / 2;
        timeoutMs_D = timeoutMs_A
                /* 3 */ + interval1 / 2 + timeRunTasks
                /* 4 */ + timeNewTimerTask + (interval3 - interval1) + timeRunTasks
                /* 5 */ + interval3 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_A);
        assertEquals(interval1, runnerVoid.getLoopInterval());  // small loopInterval
        // ...........
        joinWaitingThread(waitingThread_D);
        runnerVoid.stopTaskLoop();
        // ...........
        assertFalse(engineVoid.isRunning());

        // then
        // - loopInterval is adjusted
        // - finished nReps task is disabled
        // - finished nReps task stops running after nReps
        // - engine restarts when nReps-task gets disabled
        assertEquals(interval3, runnerVoid.getLoopInterval());
        assertFalse(void_1_nReps_2.isActive());
        nVoid1 += 2;
        nVoid3 += 3;
        nStartLoop += 4;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    /**
     * TESTED IN: {@link TaskRunnerFunc_AutoAdjustEngineSpeed_Test#c26_whenNRepsTask_getsDownToZero__adjustEngineSpeed_isCalled()}
     */
    //    @Test
    //    public void c18_whenNRepsReachZero__taskDeactivates_andIntervalIsAdjusted() {
    //        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    //    }
    @Test
    public void c27_whenSelfSetNextRunTask_turnsItselfOff__adjustEngineSpeed_isCalled() {

        // ...........................................................
        // IMPORTANT:
        // This engine flow model shows "x" BEFORE the call to runAllTasks() where void_4 gets disabled.
        // This is for test purposes only. Actually disabling hasSuccess-dependant task is done by TaskRunner
        // IN THE NEXT CALL to runAllTasks(), BEFORE actually running them, by checking with task's
        // owner whether the task succeeded. It is done in shouldRunTask().
        // Hence this test does NOT actually disableAutoActivation the task on "x" but changes its should-run answer to
        // "false" in the task's test-double owner. That results in correct behaviour of TaskRunner -
        // the task is run one last time and disabled.
        // ...........................................................
        // engine_____  --S--\--\--\--c--------i-  ------------
        // interval: 4  --\--------2-----------\-  ----------\--
        // success?: 4  --\--\--\--\-x\----------  -------------
        //              --1--2--3--4-56--------7-  -------------

        // with - 1 rep
        void_1_unlimit.setInterval(interval4);
        prepTaskWithInterval(fConfig, true, 0, interval4, void_1_unlimit);
        prepTask(fConfig, false, 0, 0, void_1_nReps_2);
        prepTask(fConfig, false, 100, 0, void_3_nReps_1);
        prepTask(fConfig, true, 1, 0, void_4_nReps_3_runSetter);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_runSetter.id, false);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 + timeRunTasks
                /* 5 */ + interval1 / 2;
        timeoutMs_D = timeoutMs_A
                /* 6 */ + interval1 / 2 + timeRunTasks
                /* 7 */ + timeNewTimerTask + (interval4 - interval1) + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_A);
        assertEquals(interval1, runnerVoid.getLoopInterval());  // small loopInterval
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_runSetter.id, true);
        System.out.println("taskOwnerWithSuccess ==> void_4_nReps_3_storeTime_runSetter SUCCESS = true");
        // ...........
        joinWaitingThread(waitingThread_D);
        runnerVoid.stopTaskLoop();
        // ...........
        assertFalse(engineVoid.isRunning());

        // then
        // - loopInterval is adjusted
        // - finished task with nextRunSetter gets disabled after hasSuccess
        // - engine restarts when nReps-task gets disabled
        assertEquals(interval4, runnerVoid.getLoopInterval());
        assertFalse(void_4_nReps_3_runSetter.isActive());
        nVoid1 += 3;
        nVoid4 += 5;
        nStartLoop += 4;
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }


    @Test
    public void c20_selfSetNextRunTask__deacitivatesItself_andIntervalIsAdjusted() {
        /** TESTED IN: {@link TaskRunnerFunc_AutoAdjustEngineSpeed_Test#c26_whenNRepsTask_getsDownToZero__adjustEngineSpeed_isCalled()} */
        System.out.println("Tested in another TaskRunner test");
    }
}
