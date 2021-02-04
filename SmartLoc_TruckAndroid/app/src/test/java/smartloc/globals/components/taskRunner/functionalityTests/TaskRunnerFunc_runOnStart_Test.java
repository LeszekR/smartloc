package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;
import org.junit.function.ThrowingRunnable;

import smartloc.globals.components.taskRunner.TaskEnableParams;
import smartloc.globals.components.taskRunner.testImplementation.EFakeTask;
import smartloc.unitTestTools.TaskRunnerTestBase;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.unitTestTools.TestUtils.prepTaskWithInterval;


public class TaskRunnerFunc_runOnStart_Test extends TaskRunnerTestBase {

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

    @Test
    public void c10_withInput__enabledWithRunOnStart__runsAfter_DELAY_INSTANT_andWithNewValue() {
        int actual1, actual3;

        // with
        prepTaskWithInterval(fConfig, false, 0, 0, interval1, input_2_nReps_2);
        prepTaskWithInterval(fConfig, true, 0, interval3, input_2_unlimit);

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
                /* 3 */ + interval1 / 4;
        timeoutMs_LONG = timeoutMs_MID
                /* 4 */ + interval1 / 4 * 3 + timeRunTasks + timeNewTimerTask
                /* 5 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 4;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerInput.enableTask(input_2_nReps_2.id, new TaskEnableParams(true, 100, true));
        // ............
        // then-1
        // - task enabled with runOnStart - runs immediately (after approx. DELAY_INSTANT_RUN_TASK)
        joinWaitingThread(waitingThread_MID);
        nInput1 += 1;
        verify(taskOwner, times(nInput1)).INPUT_2_NREPS_2_action(acInteger1.capture());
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
        nInput2 += 2;
        nStartLoop += 5;
        verify(taskOwner, times(nInput1)).INPUT_2_NREPS_2_action(acInteger1.capture());
        verify(taskOwner, times(nInput2)).INPUT_2_UNLIMIT_action(acInteger3.capture());

        actual1 = acInteger1.getValue();
        actual3 = acInteger3.getValue();
        assertEquals(4, actual1);
        assertEquals(3, actual3);

        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());

    }


    // PERMANENT TASKS CAN NOT BE DISABLED
    // =============================================================================================
    @Test
    public void t58_permanentTask__throws_onDisableAttempt() {
        doNothing().when(engineVoid).startLoop(any(), anyLong());
        runnerVoid.addVoid_4_permanent(0);

        ThrowingRunnable runnable;

        runnable = () -> runnerVoid.disableTask(EFakeTask.VOID_4_PERMANENT);
        assertThrows(RuntimeException.class, runnable);

        runnable = () -> runnerVoid.enableTask(EFakeTask.VOID_4_PERMANENT, new TaskEnableParams(true, 5, false));
        assertThrows(RuntimeException.class, runnable);

    }

//    @Test
//    public void t60_permanentTask__canNotBeCreated__notActive_or_withNReps() {
//        doNothing().when(engineVoid).startLoop(any(), anyLong());
//        ThrowingRunnable runnable;
//
//        // forbidden for permanent task: NOT ACTIVE
//        runnable = () -> runnerVoid.addNewTask(
//                EFakeTask.VOID_4_PERMANENT, interval4,
//                false, true,
//                null,
//                null, () -> runnerVoid.VOID_4_PERMANENT_callback());
//        assertThrows(RuntimeException.class, runnable);
//
//
//        // forbidden for permanent task: NREPS
//        runnable = () -> runnerVoid.addNewTask(
//                EFakeTask.VOID_4_PERMANENT, interval4,
//                true, true,
//                5,
//                null, () -> runnerVoid.VOID_4_PERMANENT_callback());
//        assertThrows(RuntimeException.class, runnable);
//    }
}