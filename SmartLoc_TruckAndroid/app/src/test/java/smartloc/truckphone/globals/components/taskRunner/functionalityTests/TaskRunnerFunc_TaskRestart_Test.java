package smartloc.truckphone.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.EFakeTask;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBase_TaskRunner;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.prepTask;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.printCaseSeparator;


public class TaskRunnerFunc_TaskRestart_Test extends UnitTestBase_TaskRunner {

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
    public void activeTask__enabledWithNReps_andNoTaskRestart__doesNotChangeNReps_onlyFinishesPrevSetOfReps() {

        // WITH RUN-ON-START & TASK-RESTART
        // ...........................................................
        // engine       --S--\--\--\--i--------\-  -------
        // interval: 1  --\--\--\0-\--3----------  -------
        // interval: 3  --\-----2-----2--------\-  -------
        //              --1--2--3456--7--------8-  -------

        // with
        prepTask(fConfig, true, 5, 0, void_1_nReps_2);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 4;
        timeoutMs_B = timeoutMs_A
                /* 5 */ + interval1 / 4;
        timeoutMs_D = timeoutMs_B
                /* 6 */ + interval1 / 2 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 * 3 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_A);
        runnerVoid.enableTaskRepsLimited(void_1_nReps_2.id, false, 5, false);
        // ............
        joinWaitingThread(waitingThread_B);
        nVoid1 += 3;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_D);
        runnerVoid.stop();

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
    public void activeTaskVoid__enabledWithNReps_andTaskRestart_andRunOnStart__changesNReps() {

        // TASK VOID, NO RUN-SETTER
        // ...........................................................
        printCaseSeparator(1);

        // engine       --S--\--\i--\--\--c------i--
        // interval: 1  --\--\--\1--\--\--3---------  // void_1 does NOT run its original 10 nReps
        // interval: 3  --\-----2------2---------\--
        //              --1--2--34-56--7--8------9--

        // with
        prepTask(fConfig, true, 10, 0, void_1_nReps_2);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 4;
        timeoutMs_B = timeoutMs_A
                /* 5 */ + timeNewTimerTask + timeRunTasks + interval1 / 2;
        timeoutMs_D = timeoutMs_B
                /* 6 */ + interval1 / 4 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeNewTimerTask + timeRunTasks
                /* 9 */ + interval3 - interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_A);
        runnerVoid.enableTaskRepsLimited(void_1_nReps_2.id, true, 4, true);
        // ............
        joinWaitingThread(waitingThread_B);
        nVoid1 += 4;
        nVoid3 += 2;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_D);
        runnerVoid.stop();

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

        // engine       --S-------ci--------\--------\--
        // interval: 3  --\--------\--------\--------\--
        // interval: 4  --\-------1---------3-----------  // void_4 does NOT run its original 10 nReps
        //              --1-------A3--B-----5--------6-C

        // with
        prepTask(fConfig, false, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);
        prepTask(fConfig, true, 10, 0, void_4_nReps_3_runSetter);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* A */ + interval3 - (interval1 / 3);
        timeoutMs_B = timeoutMs_A
                /* 3 */ + timeNewTimerTask + interval1 / 3 + timeRunTasks + timeNewTimerTask
                /* B */ + interval1;
        timeoutMs_C = timeoutMs_B
                /* 5 */ + (interval3 - interval1) + timeRunTasks
                /* 6 */ + interval3 + timeRunTasks
                /* C */ + interval1 / 2;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_C = justStartWaiting(timeoutMs_C, waitInterval);
        // ............
        /**/ verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_A);
        /**/ nStartLoop += 2;
        // FIXME 1: fixt test
        /**/ verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        runnerVoid.enableTaskRepsLimited(void_4_nReps_3_runSetter.id, true, 2, true);
        // ............
        joinWaitingThread(waitingThread_B);
        nVoid3 += 2;
        nVoid4 += 2;
        nStartLoop += 0;
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_C);
        runnerVoid.stop();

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
    public void activeTaskInput__enabledWithNReps_andTaskRestart_andRunOnStart__changesNReps() {

        // TASK INPUT, NO RUN-SETTER
        // ...........................................................
        printCaseSeparator(1);

        // engine       --S--\--\S--\--\--\--\-
        // interval: 2  --\--2--21--2--3-------  // void_1 does NOT run its original 10 nReps
        // interval: 1  --\--\--\2--1--1--1--1-
        //              --1--2--34-56--7--8--9-

        // with
        prepTask(fConfig, true, 10, 0, input_2_nReps_2);
        prepTask(fConfig, true, 0, input_1_unlimit);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;  // enable input_2
        timeoutMs_B = timeoutMs_A
                /* 5 */ + timeNewTimerTask + timeRunTasks + timeNewTimerTask + interval1 / 2;
        timeoutMs_D = timeoutMs_B
                /* 6 */ + interval1 / 2 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRunTasks
                /* 9 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_A);
        runnerInput.enableTaskRepsLimited(input_2_nReps_2.id, true, 3, true);
        // ............
        joinWaitingThread(waitingThread_B);
        nInput2 += 4;
        nInput1 += 4;
        nStartLoop = 4;  // restart counter - we just switched to runnerInput
        verify(taskOwner, times(nInput2)).INPUT_2_NREPS_2_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_D);
        runnerInput.stop();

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

        // engine       --S--\--\S--\--\--\--\-
        // interval: 2  --\--\--\1--\--3-------  // void_1 does NOT run its original 10 nReps
        // interval: 1  --\--\--\2--1--1--1--1-
        //              --1--2--34-56--7--8--9-

        // with
        taskOwnerWithSuccess.getSuccessMap().put(input_1_unlimit_runSetter.id, true);
        prepTask(fConfig, true, 10, 0, input_1_nReps_9_runSetter);
        prepTask(fConfig, true, 0, input_1_unlimit);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;  // enable input_2
        timeoutMs_B = timeoutMs_A
                /* 5 */ + timeNewTimerTask + timeRunTasks + timeNewTimerTask + interval1 / 2;
        timeoutMs_D = timeoutMs_B
                /* 6 */ + interval1 / 2 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRunTasks
                /* 9 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_A);
        runnerInput.enableTaskRepsLimited(input_1_nReps_9_runSetter.id, true, 3, true);
        // ............
        joinWaitingThread(waitingThread_B);
        nInput1_rs = 4;
        nInput1 += 4;
        nStartLoop += 4;  // restart counter - we just switched to runnerInput
        verify(taskOwnerWithSuccess, times(nInput1_rs)).INPUT_1_NREPS_9_RUNSETTER_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_D);
        runnerInput.stop();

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
    public void activeTaskVoid__enabledWithNReps_andTaskRestart_andNoRunOnStart__changesNReps() {

        // TASK VOID, NO RUN-SETTER
        // ...........................................................
        printCaseSeparator(1);

        // with
        prepTask(fConfig, true, 10, 0, void_1_nReps_2);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* A */ + interval1 / 4;
        timeoutMs_B = timeoutMs_A
                /* B */ + timeNewTimerTask + interval1 / 4;
        timeoutMs_C = timeoutMs_B
                /* C */ + interval1 / 2 + timeRunTasks + interval1 / 2;
        timeoutMs_D = timeoutMs_C
                /* 4*/ + interval1 / 2 + timeRunTasks
                /* 5 */ + interval1 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks + timeNewTimerTask
                /* 7 */ + interval3 + timeRunTasks
                /* test */ + interval1 / 2;

        // engine       --S--\--\i--\--\--\--i--------\-
        // interval: 1  --\--\--\0--1--\--\--3----------  // void_1 does NOT run its original 10 nReps
        // interval: 3  --\-----2------2-----2--------\-
        //              --1--2--3AB---C4--5--6--------7-

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_C = justStartWaiting(timeoutMs_C, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_A);
        /* A */
        runnerVoid.enableTaskRepsLimited(void_1_nReps_2.id, false, 4, true);
        // ............
        joinWaitingThread(waitingThread_B);
        /* B */
        nVoid1 += 3;
        nVoid3 += 2;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_C);
        /* C */
        nVoid1 += 1;
        nVoid3 += 0;
        nStartLoop += 0;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_D);
        runnerVoid.stop();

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

        // cleanup
        prepTask(fConfig, false, 10, 0, void_1_nReps_2);
        prepTask(fConfig, false, 1000, 0, void_3_nReps_1);
        reset(taskOwner, taskOwnerWithSuccess, engineVoid);


        // TASK VOID, WITH RUN-SETTER
        // ...........................................................
        printCaseSeparator(2);

        // with
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);
        prepTask(fConfig, true, 10, 0, void_4_nReps_3_runSetter);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* A */ + interval3 - (interval1 / 3);
        timeoutMs_B = timeoutMs_A
                /* 3 */ + timeNewTimerTask + interval1 / 3 + timeRunTasks + timeNewTimerTask
                /* B */ + interval1;
        timeoutMs_C = timeoutMs_B
                /* 5 */ + (interval3 - interval1) + timeRunTasks
                /* 6 */ + interval3 + timeRunTasks
                /* 7 */ + interval3 + timeRunTasks
                /* test */ + interval2;

        // engine       --S--------\--------\--------\--------\-----
        // interval: 3  --\--------\--------\--------\--------\-----
        // interval: 1  --\-------0---------2--------3--------------  // void_4 does NOT run its original 10 nReps
        //              --1-------A3--B-----5--------6--------7----C

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_C = justStartWaiting(timeoutMs_C, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_A);
        runnerVoid.enableTaskRepsLimited(void_4_nReps_3_runSetter.id, false, 2, true);
        // ............
        joinWaitingThread(waitingThread_B);
        nVoid3 = 2;
        nVoid4 = 1;
        nStartLoop = 2;
//        nStartLoop = 4;
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_C);
        runnerVoid.stop();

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
    public void activeTaskInput__enabledWithNReps_andTaskRestart_andNoRunOnStart__changesNReps() {

        // TASK INPUT, NO RUN-SETTER
        // ...........................................................
        printCaseSeparator(1);

        // with
        prepTask(fConfig, true, 10, 0, input_2_nReps_2);
        prepTask(fConfig, true, 0, input_1_unlimit);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* A */ + interval1 / 4;  // enable input_2
        timeoutMs_B = timeoutMs_A
                /* 4 */ + interval1 / 4 * 3 + timeRunTasks
                /* B */ + interval1 / 2;
        timeoutMs_D = timeoutMs_B
                /* 5 */ + interval1 / 2 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        // engine       --S--\--\--\--\--\--\--\-
        // interval: 2  --\--2--20----2--2--3----  // void_1 does NOT run its original 10 nReps
        // interval: 1  --\--\--\--\--\--\--\--\-
        //              --1--2--3A-4B-5--6--7--8-

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_A);
        runnerInput.enableTaskRepsLimited(input_2_nReps_2.id, false, 3, true);
        // ............
        joinWaitingThread(waitingThread_B);
        /* B */
        nInput2 += 3;
        nInput1 += 4;
        nStartLoop = 2;  // restart counter - we just switched to runnerInput
        verify(taskOwner, times(nInput2)).INPUT_2_NREPS_2_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_D);
        runnerInput.stop();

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
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* A */ + interval1 / 4;  // enable input_2
        timeoutMs_B = timeoutMs_A
                /* B */ + interval1 / 4;
        timeoutMs_D = timeoutMs_B
                /* 4 */ + interval1 / 2 + timeRunTasks
                /* 5 */ + interval1 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        // engine       --S--\--\--\--\--\--\--\-
        // interval: 1  --\--\--\0-\--\--3-------  // input_1 does NOT run its original 10 nReps
        // interval: 1  --\--\--\--\--\--\--\--\-
        //              --1--2--3AB4--5--6--7--8-

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        // ............
        runnerInput.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_A);
        runnerInput.enableTaskRepsLimited(input_1_nReps_9_runSetter.id, false, 3, true);
        // ............
        joinWaitingThread(waitingThread_B);
        /* B */
        nInput1_rs += 3;
        nInput1 += 3;
        nStartLoop += 2;  // restart counter - we just switched to runnerInput
        verify(taskOwnerWithSuccess, times(nInput1_rs)).INPUT_1_NREPS_9_RUNSETTER_action(any());
        verify(taskOwner, times(nInput1)).INPUT_1_UNLIMIT_action(any());
        verify(engineInput, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_D);
        runnerInput.stop();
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

    @Test
    public void activeTask__enabledWithTaskRestart__restartsEngine() {
        // DO NOT ASSERT: engine restart is tested in all scenarios in other tests here
        System.out.println("Tested in another TaskRunner test");
    }
}
