package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.globals.components.taskRunner.TaskEnableParams;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.unitTestTools.TestUtils.prepTask;
import static smartloc.unitTestTools.TestUtils.prepTaskWithInterval;


public class TaskRunnerFunc_runOnStart_Test extends TaskRunnerFunc {


    // RUN INSTANTLY IF RUN-ON-START
    // ============================================================================================
    /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c01_notActiveTask__whenEnabled__taskStartsRunning} */
//    @Test
//    public void c07_runOnStart_withNoTaskRestart__doesntRunTaskInstantly() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }

    /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes} cases: 4,5,6 */
//    @Test
//    public void c08_runOnStart_withTaskRestart__runsTaskInstantly() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }

    /**
     * TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes} cases: 4,5,6
     */
//    @Test
//    public void c09_withVoid_enabledWithRunOnStart__runsImmediately() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }
    @Test
    public void c10_withInput__enabledWithRunOnStart__runsAfter_DELAY_INSTANT_andWithNewValue() {
        int actual1, actual3;

        // LEGEND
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

        // with
        prepTask(fConfig, false, null, 0, input_1);
        prepTaskWithInterval(fConfig, true, null, 0, interval3, input_3);

        // when
        // ...........................................................
        // engine_____  --S----T--i--\-  -\--\--\--\--\--\--
        // interval: 1  -------1--\--\-  -\--\--\--\--\--\--
        // interval: 3  --\-------2----  -2-----2-----2-----
        //              --1----23-4--5-  -------------------

        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 * 2;
        timeoutMs_MID = timeoutMs_SHORT
                /* 2 */ + timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 3 */ + interval1 / 2;
        timeoutMs_LONG = timeoutMs_MID
                /* 4 */ + interval1 / 2 + timeRunTasks + timeNewTimerTask
                /* 5 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 4;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerInput.enableTask(input_1.id, new TaskEnableParams(true, null, true));
        // ............
        // then-1
        // - task enabled with runOnStart - runs immediately (after approx. DELAY_INSTANT_RUN_TASK)
        joinWaitingThread(waitingThread_MID);
        nInput1 += 1;
        verify(taskOwner, times(nInput1)).INPUT_1_NREPS_action(acInteger1.capture());
        actual1 = acInteger1.getValue();
        assertEquals(2, actual1);
        System.out.println("\t|||||| input_1 SHOULD HAVE RUN HERE ||||||");
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerInput.stopTaskLoop();
        assertFalse(engineInput.isRunning());

        // then-2
        // - tasks run expected n times
        // - runAllTasks() received correct input
        // - engine is restarted on enableTask()
        assertEquals(interval1, runnerInput.getLoopInterval());
        nInput1 += 2;
        nInput3 += 2;
        nStartLoop += 5;
        verify(taskOwner, times(nInput1)).INPUT_1_NREPS_action(acInteger1.capture());
        verify(taskOwner, times(nInput3)).INPUT_3_action(acInteger3.capture());

        actual1 = acInteger1.getValue();
        actual3 = acInteger3.getValue();
        assertEquals(4, actual1);
        assertEquals(3, actual3);

        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());

    }
}
