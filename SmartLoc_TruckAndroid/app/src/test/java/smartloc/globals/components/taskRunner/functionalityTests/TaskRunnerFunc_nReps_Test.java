package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.unitTestTools.TaskRunnerTestBase;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.unitTestTools.TestUtils.prepTask;
import static smartloc.unitTestTools.TestUtils.prepTaskWithInterval;
import static smartloc.unitTestTools.TestUtils.printCaseSeparator;


public class TaskRunnerFunc_nReps_Test extends TaskRunnerTestBase {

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


    // TASK WITH NREPS RUNS ONLY NREPS
    // =============================================================================================

    /**
     * TESTED IN: {@link TaskRunnerFunc_AutoAdjustEngineSpeed_Test#c26_whenNRepsTask_getsDownToZero__adjustEngineSpeed_isCalled()}
     */
//    @Test
//    public void c11_afterNReps__taskDeactivates() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }
    @Test
    public void c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun() {

        printCaseSeparator(1);

        // SOME TASKS DUE AT START AFTER ENGINE PAUSE - LONG PAUSE (TASKS GET OVERDUE)
        // ...........................................................
        // engine_____  --S--\-x_____________S--\--\--y____________
        // interval: 1  --\--\---------------\--\--\--3------------
        // interval: 3  --\------------------\-----3---------------
        //              --1--2-3-------------4--5--6--7------------

        // with
        prepTask(fConfig, true, 6, 0, void_1_nReps_2);
        prepTask(fConfig, true, 3, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 / 2;
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + interval1 * 5;
        timeoutMs_LONG = timeoutMs_MID
                /* 4 */ + timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 5 */ + interval1 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* test */ + interval1 * 4;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ...........
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.stopTaskLoop();
        System.out.println("_____ TaskRunnerEngine STOPPED ______");
        assertFalse(engineVoid.isRunning());
        nVoid1 += 2;
        nVoid3 += 1;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_MID);
        runnerVoid.startTaskLoop(null);
        assertTrue(engineVoid.isRunning());
        // ...........
        joinWaitingThread(waitingThread_LONG);

        // then
        // - after pause only remaining nReps run for each task
        // - finished nReps tasks get disabled
        // - engine stops after last task finished -> when engine stops all tasks stop running
        nVoid1 += 4;
        nVoid3 += 2;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        assertFalse(void_1_nReps_2.isActive());
        assertFalse(void_3_nReps_1.isActive());
        assertFalse(engineVoid.isRunning());


        printCaseSeparator(2);

        // SOME TASKS DUE AT START AFTER ENGINE PAUSE - SHORT PAUSE (TASKS GET CALLED EARLY)
        // ...........................................................
        // engine_____  --S--\xT--i--\--y____________
        // interval: 1  --\--\-2--\--\--3------------
        // interval: 3  --\-------2-----3------------
        //              --1--234--5--6--7------------

        // with - 1 rep
        prepTask(fConfig, true, 6, 0, void_1_nReps_2);
        prepTask(fConfig, true, 3, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 / 4;
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + interval1 / 4; /* stop task loop */
        timeoutMs_LONG = timeoutMs_MID
                /* 4 */ + timeNewTimerTask + timeRunTasks + timeNewTimerTask /* start task loop */
                /* 5 */ + interval1 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* test */ + interval1 * 4;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ...........
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.stopTaskLoop();
        System.out.println("_____ TaskRunnerEngine STOPPED ______");
        assertFalse(engineVoid.isRunning());
        nVoid1 += 2;
        nVoid3 += 1;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_MID);
        runnerVoid.startTaskLoop(null);
        assertTrue(engineVoid.isRunning());
        // ...........
        joinWaitingThread(waitingThread_LONG);

        // then
        // - after pause only remaining nReps run for each task
        // - finished nReps tasks get disabled
        // - engine stops after last task finished
        nVoid1 += 4;
        nVoid3 += 2;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        assertFalse(void_1_nReps_2.isActive());
        assertFalse(void_3_nReps_1.isActive());
        assertFalse(engineVoid.isRunning());


        printCaseSeparator(3);

        // NO TASK IS DUE IMMEDIATELY AT START AFTER ENGINE PAUSE - ENGINE DOES NOT RUN TASKS AT START
        // ...........................................................
        // engine_____  --S-x__c---i--------y___________
        // interval: 1  --\--------\--------3-----------
        // interval: 3  --\--------2--------3-----------
        //              --1-2--34--5--------6-----------

        // with - 1 rep
        prepTaskWithInterval(fConfig, true, 3, 0, interval3, void_1_nReps_2);
        prepTaskWithInterval(fConfig, true, 3, 0, interval4, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 / 2;
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + interval1;
        timeoutMs_MID_2 = timeoutMs_MID
                /* 3 */ + timeNewTimerTask
                /* 4 */ + interval1 / 2;
        timeoutMs_LONG = timeoutMs_MID_2
                /* 5 */ + interval1 + +timeNewTimerTask + timeRunTasks
                /* 6 */ + interval3 + timeRunTasks
                /* test */ + interval1 * 4;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_MID_2 = justStartWaiting(timeoutMs_MID_2, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ...........
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.stopTaskLoop();
        System.out.println("_____ TaskRunnerEngine STOPPED ______");
        assertFalse(engineVoid.isRunning());
        nVoid1 += 1;
        nVoid3 += 1;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_MID);
        runnerVoid.startTaskLoop(null);
        assertTrue(engineVoid.isRunning());
        nStartLoop += 1;
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        // tasks are NOT been run at engine start - they were not due yet
        // - tasks with storeTime do not run unless due at engine start (here: void_1)
        // - tasks with NO storeTime do not run unless due at engine start (here: void_3)
        joinWaitingThread(waitingThread_MID_2);
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        // ...........
        joinWaitingThread(waitingThread_LONG);

        // then
        // - after pause only remaining nReps run for each task
        // - finished nReps tasks get disabled
        // - engine stops after last task finished
        nVoid1 += 2;
        nVoid3 += 2;
        nStartLoop += 1;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        assertFalse(void_1_nReps_2.isActive());
        assertFalse(void_3_nReps_1.isActive());
        assertFalse(engineVoid.isRunning());
    }

    @Test
    public void c14_taskWithNReps1__runsOnlyOnce_andDisablesItself() {
        printCaseSeparator(1);

        // with
        prepTask(fConfig, false, 0, void_1_nReps_2);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval3 + timeRunTasks
                /* 3 */ + interval1 / 4;
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + timeNewTimerTask
                /* 4 */ + interval1 / 4;
        timeoutMs_LONG = timeoutMs_MID
                /* 5 */ + interval1 / 4 * 3 + timeRunTasks + timeNewTimerTask
                /* 6 */ + (interval3 - interval1 / 2 - interval1 - timeNewTimerTask * 2) + timeRunTasks + timeNewTimerTask
                /* 7 */ + interval3 + timeRunTasks
                /* test */ + interval1;

        // Used symbols are explained at the beginning of this class
        // ...........................................................
        // engine_____  --S--------\c--c---i--------\--
        // interval: 1  ------------0--3---------------
        // interval: 3  --\--------\-------\--------\--
        //              --1--------234-5---6--------7--

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ...........
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTaskRepsLimited(void_1_nReps_2.id, false, 1, true);
        // ...........
        joinWaitingThread(waitingThread_MID);
        nVoid3 += 2;
        nStartLoop += 3;
        verify(taskOwner, never()).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();
        assertFalse(engineVoid.isRunning());

        // then
        // - after pause only remaining nReps run for each task
        // - finished nReps tasks get disabled
        // - engine stops after last task finished
        nVoid1 += 1;
        nVoid3 += 2;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        assertFalse(void_1_nReps_2.isActive());
        assertTrue(void_3_nReps_1.isActive());


        // SINGLE-RUN TASK INITIALLY FAILING, THEN SUCCESSFUL
        // ...........................................................
        printCaseSeparator(2);

        // with
        taskOwnerWithSuccess.getSuccessMap().put(void_2_single_runSetter.id, false);
        prepTask(fConfig, false, 0, 0, void_2_single_runSetter);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval3 + timeRunTasks
                /* 3 */ + interval1 / 4;
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + timeNewTimerTask
                /* 4 */ + interval1;
        timeoutMs_MID_2 = timeoutMs_MID
                /* 5 */ + (interval2 - interval1) + timeRunTasks + timeNewTimerTask
                /* 6 */ + interval1 / 4;
        timeoutMs_LONG = timeoutMs_MID_2
                /* 7 */ + interval1 / 4 * 3 + timeRunTasks + timeNewTimerTask
                /* 8 */ + interval3 - (interval1 + timeRunTasks + timeNewTimerTask + interval1 / 2) + timeRunTasks + timeNewTimerTask
                /* test */ + interval1;

        // Used symbols are explained at the beginning of this class
        // ...........................................................
        // engine_____  --S--------\i-----i--c-----i--
        // interval: 1  ------------0-----\--3--------
        // interval: 3  --\--------\------2--------\--
        //              --1--------23--4--56-7-----8--

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_MID_2 = justStartWaiting(timeoutMs_MID_2, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ...........
        runnerVoid.startTaskLoop(null);
        // ...........
        /* 3 */
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTaskSingleRun(void_2_single_runSetter.id, false, true);
        // ...........
        /* 4 */
        joinWaitingThread(waitingThread_MID);
        nVoid3 += 2;
        nStartLoop += 3;
        verify(taskOwnerWithSuccess, never()).VOID_2_SINGLE_RUNSETTER_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        /* 6 */
        joinWaitingThread(waitingThread_MID_2);
        taskOwnerWithSuccess.getSuccessMap().put(void_2_single_runSetter.id, true);
        nVoid2 += 1;
        nVoid3 += 1;
        nStartLoop += 1;
        verify(taskOwnerWithSuccess, times(nVoid2)).VOID_2_SINGLE_RUNSETTER_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();
        assertFalse(engineVoid.isRunning());

        // then
        // - after pause only remaining nReps run for each task
        // - finished nReps tasks get disabled
        nVoid2 += 1;
        nVoid3 += 1;
        nStartLoop += 2;
        verify(taskOwnerWithSuccess, times(nVoid2)).VOID_2_SINGLE_RUNSETTER_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        assertFalse(void_2_single_runSetter.isActive());
        assertTrue(void_3_nReps_1.isActive());


        // SINGLE-RUN VOID-TASK COMPLETED SUCCESSFULLY AT ENABLE WITH RUN-ON-START
        // ...........................................................
        printCaseSeparator(3);

        // with
        taskOwnerWithSuccess.getSuccessMap().put(void_2_single_runSetter.id, true);
        void_2_single_runSetter.setInterval(void_2_single_runSetter.successInterval);
        prepTask(fConfig, false, 0, 0, void_2_single_runSetter);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval3 + timeRunTasks
                /* 3 */ + interval1 / 4;
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + timeRunTasks
                /* 4 */ + interval1 / 4;
        timeoutMs_LONG = timeoutMs_MID_2
                /* 7 */ + interval1 - (timeRunTasks + interval1 / 4) + timeRunTasks + timeNewTimerTask
                /* test */ + interval1;

        // Used symbols are explained at the beginning of this class
        // ...........................................................
        // engine_____  --S--------\--------\--
        // interval: 1  ------------3----------
        // interval: 3  --\--------\--------\--
        //              --1--------234------5--

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ...........
        runnerVoid.startTaskLoop(null);
        // ...........
        /* 3 */
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTaskSingleRun(void_2_single_runSetter.id, true, true);
        // ...........
        /* 4 */
        joinWaitingThread(waitingThread_MID);
        assertFalse(void_2_single_runSetter.isActive());
        nVoid2 += 1;
        nVoid3 += 2;
        nStartLoop += 2;
        verify(taskOwnerWithSuccess, times(nVoid2)).VOID_2_SINGLE_RUNSETTER_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();
        assertFalse(engineVoid.isRunning());

        // then
        // - finished singleRun tasks get disabled
        nVoid3 += 1;
        verify(taskOwnerWithSuccess, times(nVoid2)).VOID_2_SINGLE_RUNSETTER_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        assertFalse(void_1_nReps_2.isActive());
        assertTrue(void_3_nReps_1.isActive());


        // SINGLE-RUN INPUT-TASK COMPLETED SUCCESSFULLY AT ENABLE WITH RUN-ON-START
        // ...........................................................
        printCaseSeparator(4);

        // with
        taskOwnerWithSuccess.getSuccessMap().put(input_2_single_runSetter.id, true);
        input_2_single_runSetter.setInterval(input_2_single_runSetter.successInterval);
        prepTask(fConfig, false, 0, input_2_single_runSetter);
        input_2_nReps_2.setNReps(100);
        prepTaskWithInterval(fConfig, true, 0, interval3, input_2_nReps_2);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval3 + timeRunTasks
                /* 3 */ + interval1 / 4;
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + timeNewTimerTask + timeRunTasks + timeNewTimerTask
                /* 4 */ + interval1 / 4;
        timeoutMs_LONG = timeoutMs_MID_2
                /* 7 */ + interval1 - (timeRunTasks + interval1 / 4) + timeRunTasks + timeNewTimerTask
                /* test */ + interval1;

        // Used symbols are explained at the beginning of this class
        // ...........................................................
        // engine_____  --S--------\T-------i--
        // interval: 1  ------------3----------
        // interval: 3  --\--------\--------\--
        //              --1--------234------5--

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ...........
        runnerInput.startTaskLoop(null);
        // ...........
        /* 3 */
        joinWaitingThread(waitingThread_SHORT);
        runnerInput.enableTaskSingleRun(input_2_single_runSetter.id, true, true);
        // ...........
        /* 4 */
        joinWaitingThread(waitingThread_MID);
        assertFalse(input_2_single_runSetter.isActive());
        nInput2 = 1;
        nInput3 += 2;
        nStartLoop = 4;
        verify(taskOwnerWithSuccess, times(nInput2)).INPUT_2_SINGLE_RUNSETTER_action(any());
        verify(taskOwner, times(nInput3)).INPUT_2_NREPS_2_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_LONG);
        runnerInput.stopTaskLoop();
        assertFalse(engineInput.isRunning());

        // then
        // - finished singleRun tasks get disabled
        nInput3 += 1;
        nStartLoop += 1;
        verify(taskOwnerWithSuccess, times(nInput2)).INPUT_2_SINGLE_RUNSETTER_action(any());
        verify(taskOwner, times(nInput3)).INPUT_2_NREPS_2_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        assertFalse(input_2_single_runSetter.isActive());
        assertTrue(input_2_nReps_2.isActive());
    }

    // ON CREATE AND ON START RUN IMMEDIATELY EXPIRED TIME TASKS
    // =============================================================================================
    @Test
    public void c30_whenStopAndStart__tasksWithNoStoreTime_dontRunUnlessDue() {
        /** TESTED IN: {@link TaskRunnerFunc_nReps_Test#c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun} - case 3 */
        System.out.println("Tested in another TaskRunner test");
    }

    @Test
    public void c31_whenStopAndStart__storeTimeTasks_dontRunUnlessDue() {
        /** TESTED IN: {@link TaskRunnerFunc_nReps_Test#c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun} - case 3 */
        System.out.println("Tested in another TaskRunner test");
    }


    // RUN ONLY QUALIFIED TASKS
    // =============================================================================================
    @Test
    public void c35_only_nullNReps_and_NRepsGreaterThanZero_tasksRun() {
        /** TESTED IN: {@link TaskRunnerFunc_nReps_Test#c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun()} */
        System.out.println("Tested in another TaskRunner test");
    }


    // STOP ALL TASKS ON STOP
    // =============================================================================================
    @Test
    public void c36_whenTaskRunnerStop__allTasksStopRunning() {
        /** TESTED IN: {@link TaskRunnerFunc_nReps_Test#c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun()} */
        System.out.println("Tested in another TaskRunner test");
    }
}
