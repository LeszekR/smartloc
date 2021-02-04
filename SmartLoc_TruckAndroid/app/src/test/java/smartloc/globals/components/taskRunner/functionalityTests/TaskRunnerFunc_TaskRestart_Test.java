package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.globals.components.taskRunner.TaskEnableParams;
import smartloc.globals.components.taskRunner.testImplementation.EFakeTask;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.unitTestTools.TestUtils.prepTask;
import static smartloc.unitTestTools.TestUtils.printCaseSeparator;


public class TaskRunnerFunc_TaskRestart_Test extends TaskRunnerFunc_selfSetNextRun_Test {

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


    // FORCE RESTART
    // =============================================================================================
    @Test
    public void c04_activeTask__enabledWithNReps_andNoTaskRestart__doesntChangeNReps_onlyFinishesPrevSetOfReps() {

        // WITH RUN-ON-START & TASK-RESTART
        // ...........................................................
        // engine_____  --S--\--\--\--i--------\-  -------
        // interval: 1  --\--\--\0-\--3----------  -------
        // interval: 3  --\-----2-----2--------\-  -------
        //              --1--2--3456--7--------8-  -------

        // with
        prepTask(fConfig, true, 5, 0, void_1_nReps_2);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 4;
        timeoutMs_MID = timeoutMs_SHORT
                /* 5 */ + interval1 / 4;
        timeoutMs_LONG = timeoutMs_MID
                /* 6 */ + interval1 / 2 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 * 3 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTask(void_1_nReps_2.id, new TaskEnableParams(false, 5, false));
        // ............
        joinWaitingThread(waitingThread_MID);
        nVoid1 += 3;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - task re-enabled with nReps!= null but taskRestart=false only runs remaining reps
        // - re-enabling with taskRestart=false does not restart engine
        assertFalse(engineVoid.isRunning());
        nVoid1 += 2;
        nVoid3 += 4;
        nStartLoop += 1;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void c05_activeTaskVoid__enabledWithNReps_andTaskRestart_andRunOnStart__changesNReps() {

        // TASK VOID, NO RUN-SETTER
        // ...........................................................
        printCaseSeparator(1);

        // engine_____  --S--\--\i--\--\--c------i--
        // interval: 1  --\--\--\1--\--\--3---------  // void_1 does NOT run its original 10 nReps
        // interval: 3  --\-----2------2---------\--
        //              --1--2--34-56--7--8------9--

        // with
        prepTask(fConfig, true, 10, 0, void_1_nReps_2);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 4;
        timeoutMs_MID = timeoutMs_SHORT
                /* 5 */ + timeRestartEngine + timeRunTasks + interval1 / 2;
        timeoutMs_LONG = timeoutMs_MID
                /* 6 */ + interval1 / 4 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRestartEngine + timeRunTasks
                /* 9 */ + interval3 - interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTask(void_1_nReps_2.id, new TaskEnableParams(true, 4, true));
        // ............
        joinWaitingThread(waitingThread_MID);
        nVoid1 += 4;
        nVoid3 += 2;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - task re-enabled with nReps!= null but taskRestart=false only runs remaining reps
        // - re-enabling with taskRestart=false does not restart engine
        assertFalse(engineVoid.isRunning());
        nVoid1 += 3;
        nVoid3 += 2;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        // TASK VOID, WITH RUN-SETTER
        // ...........................................................
        printCaseSeparator(2);

        // engine_____  --S-------ci--------\--------\--
        // interval: 1  --\-------1---------3-----------  // void_4 does NOT run its original 10 nReps
        // interval: 3  --\--------\--------\--------\--
        //              --1-------23--4-----5--------6--

        // with
        prepTask(fConfig, false, 0, void_1_unlimit);

        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);
        prepTask(fConfig, true, 10, 0, void_4_nReps_3_runSetter);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval3 - (interval1 / 3);
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + timeRestartEngine + interval1 / 3 + timeRunTasks + timeRestartEngine
                /* 4 */ + interval1;
        timeoutMs_LONG = timeoutMs_MID
                /* 5 */ + (interval3 - interval1) + timeRunTasks
                /* 6 */ + interval3 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTask(void_4_nReps_3_runSetter.id, new TaskEnableParams(true, 2, true));
        // ............
        joinWaitingThread(waitingThread_MID);
        nVoid4 += 2;
        nVoid3 += 2;
        nStartLoop += 4;
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - task re-enabled with nReps!= null but taskRestart=false only runs remaining reps
        // - re-enabling with taskRestart=false does not restart engine
        assertFalse(engineVoid.isRunning());
        nVoid4 += 1;
        nVoid3 += 2;
        // nStartLoop - no increment, engine has never restarted again here
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void c06_activeTaskInput__enabledWithNReps_andTaskRestart_andRunOnStart__changesNReps() {

        // TASK INPUT, NO RUN-SETTER
        // ...........................................................
        printCaseSeparator(1);

        // engine_____  --S--\--\S--\--\--\--\-
        // interval: 2  --\--2--21--2--3-------  // void_1 does NOT run its original 10 nReps
        // interval: 1  --\--\--\2--1--1--1--1-
        //              --1--2--34-56--7--8--9-

        // with
        prepTask(fConfig, true, 10, 0, input_2_nReps_2);
        prepTask(fConfig, true, 0, input_1_unlimit);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;  // enable input_2
        timeoutMs_MID = timeoutMs_SHORT
                /* 5 */ + timeRestartEngine + timeRunTasks + timeRestartEngine + interval1 / 2;
        timeoutMs_LONG = timeoutMs_MID
                /* 6 */ + interval1 / 2 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRunTasks
                /* 9 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerInput.enableTask(input_2_nReps_2.id, new TaskEnableParams(true, 3, true));
        // ............
        joinWaitingThread(waitingThread_MID);
        nInput2 += 4;
        nInput1 += 4;
        nStartLoop = 4;  // restart counter - we just switched to runnerInput
        verify(taskOwner, times(nInput2)).INPUT_2_NREPS_2_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerInput.stopTaskLoop();

        // then
        // - task re-enabled with nReps!= null but taskRestart=false only runs remaining reps
        // - re-enabling with taskRestart=false does not restart engine
        assertFalse(engineInput.isRunning());
        nInput2 += 2;
        nInput1 += 4;
//        nStartLoop;
        verify(taskOwner, times(nInput2)).INPUT_2_NREPS_2_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());


        // TASK INPUT, WITH RUN-SETTER
        // ...........................................................
        printCaseSeparator(2);

        // engine_____  --S--\--\S--\--\--\--\-
        // interval: 2  --\--\--\1--\--3-------  // void_1 does NOT run its original 10 nReps
        // interval: 1  --\--\--\2--1--1--1--1-
        //              --1--2--34-56--7--8--9-

        // with
        taskOwnerWithSuccess.getSuccessMap().put(input_1_unlimit_runSetter.id, true);
        prepTask(fConfig, true, 10, 0, input_1_nReps_9_runSetter);
        prepTask(fConfig, true, 0, input_1_unlimit);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;  // enable input_2
        timeoutMs_MID = timeoutMs_SHORT
                /* 5 */ + timeRestartEngine + timeRunTasks + timeRestartEngine + interval1 / 2;
        timeoutMs_LONG = timeoutMs_MID
                /* 6 */ + interval1 / 2 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRunTasks
                /* 9 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerInput.enableTask(input_1_nReps_9_runSetter.id, new TaskEnableParams(true, 3, true));
        // ............
        joinWaitingThread(waitingThread_MID);
        nInput1_rs = 4;
        nInput1 += 4;
        nStartLoop += 4;  // restart counter - we just switched to runnerInput
        verify(taskOwnerWithSuccess, times(nInput1_rs)).INPUT_1_NREPS_9_RUNSETTER_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerInput.stopTaskLoop();

        // then
        // - task re-enabled with nReps!= null but taskRestart=false only runs remaining reps
        // - re-enabling with taskRestart=false does not restart engine
        assertFalse(engineInput.isRunning());
        nInput1_rs += 2;
        nInput1 += 4;
//        nStartLoop;
        verify(taskOwnerWithSuccess, times(nInput1_rs)).INPUT_1_NREPS_9_RUNSETTER_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void d07_activeTaskVoid__enabledWithNReps_andTaskRestart_andNoRunOnStart__changesNReps() {

        // TASK VOID, NO RUN-SETTER
        // ...........................................................
        printCaseSeparator(1);

        // with
        prepTask(fConfig, true, 10, 0, void_1_nReps_2);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* A */ + interval1 / 4;
        timeoutMs_MID = timeoutMs_SHORT
                /* B */ + timeRestartEngine + interval1 / 4;
        timeoutMs_MID_2 = timeoutMs_MID
                /* C */ + interval1 / 2 + timeRunTasks + interval1 / 2;
        timeoutMs_LONG = timeoutMs_MID_2
                /* 4*/ + interval1 / 2 + timeRunTasks
                /* 5 */ + interval1 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks + timeRestartEngine
                /* 7 */ + interval3 + timeRunTasks
                /* test */ + interval1 / 2;

        // engine_____  --S--\--\i--\--\--\--i--------\-
        // interval: 1  --\--\--\0--1--\--\--3----------  // void_1 does NOT run its original 10 nReps
        // interval: 3  --\-----2------2-----2--------\-
        //              --1--2--3AB---C4--5--6--------7-

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_MID_2 = justStartWaiting(timeoutMs_MID_2, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        /* A */
        runnerVoid.enableTask(void_1_nReps_2.id, new TaskEnableParams(false, 4, true));
        // ............
        joinWaitingThread(waitingThread_MID);
        /* B */
        nVoid1 += 3;
        nVoid3 += 2;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_MID_2);
        /* C */
        nVoid1 += 1;
        nVoid3 += 0;
        nStartLoop += 0;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - task re-enabled with nReps!= null but taskRestart=false only runs remaining reps
        // - re-enabling with taskRestart=false does not restart engine
        assertFalse(engineVoid.isRunning());
        nVoid1 += 3;
        nVoid3 += 3;
        nStartLoop += 1;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        // TASK VOID, WITH RUN-SETTER
        // ...........................................................
        printCaseSeparator(2);

        // with
        prepTask(fConfig, false, 0, void_1_unlimit);

        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);
        prepTask(fConfig, true, 10, 0, void_4_nReps_3_runSetter);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval3 - (interval1 / 3);
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + timeRestartEngine + interval1 / 3 + timeRunTasks + timeRestartEngine
                /* 4 */ + interval1;
        timeoutMs_LONG = timeoutMs_MID
                /* 5 */ + (interval3 - interval1) + timeRunTasks
                /* 6 */ + interval3 + timeRunTasks
                /* 7 */ + interval3 + timeRunTasks
                /* test */ + interval1 / 2;

        // engine_____  --S-------ci--------\--------\--------\--
        // interval: 1  --\-------0---------2--------3-----------  // void_4 does NOT run its original 10 nReps
        // interval: 3  --\--------\--------\--------\--------\--
        //              --1-------23--4-----5--------6--------7--

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTask(void_4_nReps_3_runSetter.id, new TaskEnableParams(false, 2, true));
        // ............
        joinWaitingThread(waitingThread_MID);
        nVoid4 += 1;
        nVoid3 += 2;
        nStartLoop += 4;
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - task re-enabled with nReps!= null but taskRestart=false only runs remaining reps
        // - re-enabling with taskRestart=false does not restart engine
        assertFalse(engineVoid.isRunning());
        nVoid4 += 2;
        nVoid3 += 3;
        // nStartLoop - no increment, engine has never restarted again here
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void d09_activeTaskInput__enabledWithNReps_andTaskRestart_andNoRunOnStart__changesNReps() {

        // TASK INPUT, NO RUN-SETTER
        // ...........................................................
        printCaseSeparator(1);

        // with
        prepTask(fConfig, true, 10, 0, input_2_nReps_2);
        prepTask(fConfig, true, 0, input_1_unlimit);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* A */ + interval1 / 4;  // enable input_2
        timeoutMs_MID = timeoutMs_SHORT
                /* 4 */ + interval1 / 4 * 3 + timeRunTasks
                /* B */ + interval1 / 2;
        timeoutMs_LONG = timeoutMs_MID
                /* 5 */ + interval1 / 2 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        // engine_____  --S--\--\--\--\--\--\--\-
        // interval: 2  --\--2--20----2--2--3----  // void_1 does NOT run its original 10 nReps
        // interval: 1  --\--\--\--\--\--\--\--\-
        //              --1--2--3A-4B-5--6--7--8-

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerInput.enableTask(input_2_nReps_2.id, new TaskEnableParams(false, 3, true));
        // ............
        joinWaitingThread(waitingThread_MID);
        /* B */
        nInput2 += 3;
        nInput1 += 4;
        nStartLoop = 2;  // restart counter - we just switched to runnerInput
        verify(taskOwner, times(nInput2)).INPUT_2_NREPS_2_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerInput.stopTaskLoop();

        // then
        // - task re-enabled with nReps!= null but taskRestart=false only runs remaining reps
        // - re-enabling with taskRestart=false does not restart engine
        assertFalse(engineInput.isRunning());
        nInput2 += 3;
        nInput1 += 4;
        // nStartLoop - no increment, engine has never restarted again here
        verify(taskOwner, times(nInput2)).INPUT_2_NREPS_2_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());


        // TASK INPUT, WITH RUN-SETTER
        // ...........................................................
        printCaseSeparator(2);

        // with
        taskOwnerWithSuccess.getSuccessMap().put(input_1_nReps_9_runSetter.id, true);
        prepTask(fConfig, true, 10, 0, input_1_nReps_9_runSetter);
        prepTask(fConfig, true, 0, input_1_unlimit);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* A */ + interval1 / 4;  // enable input_2
        timeoutMs_MID = timeoutMs_SHORT
                /* B */  + interval1 / 4;
        timeoutMs_LONG = timeoutMs_MID
                /* 4 */ + interval1 / 2 + timeRunTasks
                /* 5 */ + interval1 / 2 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        // engine_____  --S--\--\--\--\--\--\--\-
        // interval: 2  --\--2--20-2--\--3-------  // void_1 does NOT run its original 10 nReps
        // interval: 1  --\--\--\--\--\--\--\--\-
        //              --1--2--3AB4--5--6--7--8-

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerInput.enableTask(input_1_nReps_9_runSetter.id, new TaskEnableParams(false, 3, true));
        // ............
        joinWaitingThread(waitingThread_MID);
        /* B */
        nInput1_rs += 3;
        nInput1 += 3;
        nStartLoop += 2;  // restart counter - we just switched to runnerInput
        verify(taskOwnerWithSuccess, times(nInput1_rs)).INPUT_1_NREPS_9_RUNSETTER_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerInput.stopTaskLoop();
        // ............
        // then
        // - task re-enabled with nReps!= null but taskRestart=false only runs remaining reps
        // - re-enabling with taskRestart=false does not restart engine
        assertFalse(engineInput.isRunning());
        nInput1_rs += 3;
        nInput1 += 5;
        // nStartLoop - no increment, engine has never restarted again here
        verify(taskOwnerWithSuccess, times(nInput1_rs)).INPUT_1_NREPS_9_RUNSETTER_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
    }

    // DO NOT ASSERT: engine restart is tested in all scenarios in other tests here
//    @Test
//    public void e09_activeTask__enabledWithTaskRestart__restartsEngine() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }
}
