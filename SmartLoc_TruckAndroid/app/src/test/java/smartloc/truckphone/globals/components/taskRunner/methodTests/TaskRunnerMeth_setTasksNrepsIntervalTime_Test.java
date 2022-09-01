package smartloc.truckphone.globals.components.taskRunner.methodTests;

import org.junit.Test;

import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBase_TaskRunner;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.EFakeTask;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.prepTask;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.prepTaskWithInterval;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.restoreTaskSuccessInterval;

public class TaskRunnerMeth_setTasksNrepsIntervalTime_Test extends UnitTestBase_TaskRunner {

    @Test
    public void j44_taskWithNextRunSetter__whenFails__doesntDisableTheTask() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        prepTask(fConfig, true, timeNow, void_1_unlimit);
        prepTask(fConfig, true, 100, timeNow, void_3_nReps_1);

        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, false);

        // with null nReps
        // ...........................................................
        prepTask(fConfig, true, 100, timeNow, void_4_nReps_3_runSetter);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());

        // with multi nReps
        // ...........................................................
        restoreTaskSuccessInterval(void_4_nReps_3_runSetter);
        prepTask(fConfig, true, 10, timeNow, void_4_nReps_3_runSetter);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());

        // with 1 nReps
        // ...........................................................
        restoreTaskSuccessInterval(void_4_nReps_3_runSetter);
        prepTask(fConfig, true, 1, timeNow, void_4_nReps_3_runSetter);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());
    }

    @Test
    public void j46_taskWithNextRunSetter__whenSucceeds__onlyIfNRepsFinished_disablesTheTask() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        prepTask(fConfig, true, timeNow, void_1_unlimit);
        prepTask(fConfig, true, 100, timeNow, void_3_nReps_1);

        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);

        // with null nReps - TASK KEEPS RUNNING
        // ...........................................................
        prepTask(fConfig, true, 100, timeNow, void_4_nReps_3_runSetter);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());

        // with multi nReps - TASK KEEPS RUNNING
        // ...........................................................
        prepTask(fConfig, true, 10, timeNow, void_4_nReps_3_runSetter);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());

        // with 1 nReps - ONLY HERE TASK GETS DISABLED
        // ...........................................................
        prepTask(fConfig, true, 1, timeNow, void_4_nReps_3_runSetter);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertFalse(void_4_nReps_3_runSetter.isActive());
    }

    @Test
    public void j48_taskWithNextRunSetter__whenFailsOnFirstRun__taskInterval_and_timeNextRun_areBasedOn_INTERVAL_BASE() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        prepTaskWithInterval(fConfig, true, timeNow, interval3, void_1_unlimit);
        prepTask(fConfig, true, 100, timeNow, void_3_nReps_1);

        long baseInterval = fConfig.INTERVAL_FAILED_TASK_COMMON;
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, false);

        // with null nReps
        // ...........................................................
        prepTask(fConfig, true, 100, timeNow, void_4_nReps_3_runSetter);
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        assertEquals(baseInterval, void_4_nReps_3_runSetter.getInterval());
        assertEquals(baseInterval + timeNow, void_4_nReps_3_runSetter.getTimeNextRun());

        // with multi nReps
        // ...........................................................
        restoreTaskSuccessInterval(void_4_nReps_3_runSetter);
        prepTask(fConfig, true, 10, timeNow, void_4_nReps_3_runSetter);
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        assertEquals(baseInterval, void_4_nReps_3_runSetter.getInterval());
        assertEquals(baseInterval + timeNow, void_4_nReps_3_runSetter.getTimeNextRun());

        // with 1 nReps
        // ...........................................................
        restoreTaskSuccessInterval(void_4_nReps_3_runSetter);
        prepTask(fConfig, true, 1, timeNow, void_4_nReps_3_runSetter);
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        assertEquals(baseInterval, void_4_nReps_3_runSetter.getInterval());
        assertEquals(baseInterval + timeNow, void_4_nReps_3_runSetter.getTimeNextRun());
    }

    @Test
    public void j50_taskWithNextRunSetter_thatFailed__whenStillFails__taskInterval_and_timeNextRun_areBasedOn_INTERVAL_BASE() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        prepTaskWithInterval(fConfig, true, timeNow, interval3, void_1_unlimit);
        prepTask(fConfig, true, 100, timeNow, void_3_nReps_1);

        long baseInterval = fConfig.INTERVAL_FAILED_TASK_COMMON;
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, false);

        // with null nReps
        // ...........................................................
        prepTask(fConfig, true, 100, timeNow, void_4_nReps_3_runSetter);
        void_4_nReps_3_runSetter.setInterval(baseInterval);
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        assertEquals(baseInterval, void_4_nReps_3_runSetter.getInterval());
        assertEquals(baseInterval + timeNow, void_4_nReps_3_runSetter.getTimeNextRun());

        // with multi nReps
        // ...........................................................
        restoreTaskSuccessInterval(void_4_nReps_3_runSetter);
        prepTask(fConfig, true, 10, timeNow, void_4_nReps_3_runSetter);
        void_4_nReps_3_runSetter.setInterval(baseInterval);
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        assertEquals(baseInterval, void_4_nReps_3_runSetter.getInterval());
        assertEquals(baseInterval + timeNow, void_4_nReps_3_runSetter.getTimeNextRun());

        // with 1 nReps
        // ...........................................................
        restoreTaskSuccessInterval(void_4_nReps_3_runSetter);
        prepTask(fConfig, true, 1, timeNow, void_4_nReps_3_runSetter);
        void_4_nReps_3_runSetter.setInterval(baseInterval);
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        assertEquals(baseInterval, void_4_nReps_3_runSetter.getInterval());
        assertEquals(baseInterval + timeNow, void_4_nReps_3_runSetter.getTimeNextRun());
    }

    @Test
    public void j52_taskWithNextRunSetter_thatFailed__whenSucceeds__taskInterval_and_timeNextRun_areBasedOn_successInterval() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        prepTaskWithInterval(fConfig, true, timeNow, interval3, void_1_unlimit);
        prepTask(fConfig, true, 100, timeNow, void_3_nReps_1);

        long successInterval = void_4_nReps_3_runSetter.getInterval();
        long baseInterval = fConfig.INTERVAL_FAILED_TASK_COMMON;
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);

        // with null nReps - TASK KEEPS RUNNING WITH SUCCESS_INTERVAL
        // ...........................................................
        prepTask(fConfig, true, 100, timeNow, void_4_nReps_3_runSetter);
        void_4_nReps_3_runSetter.setInterval(baseInterval);
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        assertEquals(successInterval, void_4_nReps_3_runSetter.getInterval());
        assertEquals(successInterval + timeNow, void_4_nReps_3_runSetter.getTimeNextRun());

        // with multi nReps - TASK KEEPS RUNNING WITH SUCCESS_INTERVAL
        // ...........................................................
        prepTask(fConfig, true, 10, timeNow, void_4_nReps_3_runSetter);
        void_4_nReps_3_runSetter.setInterval(baseInterval);
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertTrue(void_4_nReps_3_runSetter.isActive());
        assertEquals(successInterval, void_4_nReps_3_runSetter.getInterval());
        assertEquals(successInterval + timeNow, void_4_nReps_3_runSetter.getTimeNextRun());

        // with 1 nReps - TASK GETS DISABLED, INTERVAL AND TIMENEXTRUN REMAIN UNCHANGED
        // ...........................................................
        prepTask(fConfig, true, 1, timeNow, void_4_nReps_3_runSetter);
        void_4_nReps_3_runSetter.setInterval(baseInterval);
        runnerVoid.setAllTasksNrepsIntervalTime(runnerVoid.getRunListForTest(timeNow), timeNow);
        assertFalse(void_4_nReps_3_runSetter.isActive());
        assertEquals(baseInterval, void_4_nReps_3_runSetter.getInterval());
        assertEquals(timeNow, void_4_nReps_3_runSetter.getTimeNextRun());
    }


//    @Test
//    public void h38_whenSuccesDependantTask_active_andFinished__disablesTheTask() {
//        doNothing().when(engineVoid).restartLoop(any(), anyLong());
//
//        // with
//        final long timeNow = 90000L;
//        long otherInterval = interval3;
//        long expInterval = interval2;
//        runnerVoid.setLoopInterval(expInterval);
//        assertEquals(expInterval, runnerVoid.getLoopInterval());
//
//        prepTask(true, null, timeNow + otherInterval, otherInterval, void_1, fConfig);
//        prepTask(true, 100, timeNow + otherInterval, otherInterval, void_3_nReps_1_storeTime, fConfig);
//        prepTask(true, 1, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
//        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);
//        assertTrue(void_4_nReps_3_storeTime_runSetter.isActive());
//
//        // when
//        runnerVoid.fillRunList(timeNow);
//
//        // then
//        assertFalse(void_4_nReps_3_storeTime_runSetter.isActive());
//    }
//    @Test
//    public void j48_whenSuccesDependantTask_notActive_andShouldRun__enablesTheTask_andAdjustsInterval() {
//        doNothing().when(engineVoid).restartLoop(any(), anyLong());
//
//        // with
//        final long timeNow = 80000L;
//        long oldInterval = interval3;
//        long newInterval = interval2;
//
//        prepTask(true, null, timeNow + oldInterval, oldInterval, void_1, fConfig);
//        prepTask(true, 100, timeNow + interval4, interval4, void_3_nReps_1_storeTime, fConfig);
//
//        final boolean notActive = false;
//        prepTask(notActive, null, timeNow + newInterval, newInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
//        assertFalse(void_4_nReps_3_storeTime_runSetter.isActive());
//
//        runnerVoid.setLoopInterval(oldInterval);
//        assertEquals(oldInterval, runnerVoid.getLoopInterval());
//
//        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);
//
//        // when
//        runnerVoid.fillRunList(timeNow);
//
//        // then
//        assertTrue(void_4_nReps_3_storeTime_runSetter.isActive());
//        assertEquals(newInterval, runnerVoid.getLoopInterval());
//    }

//    @Test
//    public void j46_whenSuccesDependantTask_withNReps_notActive_andJustFinished__doesntEnableTheTask() {
//        doNothing().when(engineVoid).restartLoop(any(), anyLong());
//
//        // with
//        final long timeNow = 90000L;
//        long otherInterval = interval3;
//        long expInterval = interval2;
//        runnerVoid.setLoopInterval(otherInterval);
//        assertEquals(otherInterval, runnerVoid.getLoopInterval());
//
//        prepTask(true, null, timeNow + otherInterval, otherInterval, void_1, fConfig);
//        prepTask(true, 100, timeNow + otherInterval, otherInterval, void_3_nReps_1_storeTime, fConfig);
//        prepTask(false, null, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
//        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);
//        assertFalse(void_4_nReps_3_storeTime_runSetter.isActive());
//
//        // when
//        runnerVoid.fillRunList(timeNow);
//
//        // then
//        assertFalse(void_4_nReps_3_storeTime_runSetter.isActive());
//    }
}