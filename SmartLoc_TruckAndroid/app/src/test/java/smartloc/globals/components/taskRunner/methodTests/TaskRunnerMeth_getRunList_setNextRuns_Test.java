package smartloc.globals.components.taskRunner.methodTests;

import org.junit.Test;

import smartloc.globals.components.taskRunner.testImplementation.EFakeTask;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static smartloc.unitTestTools.TestUtils.prepTask;

public class TaskRunnerMeth_getRunList_setNextRuns_Test extends TaskRunnerMeth {

    @Test
    public void j44_withSuccessDependantTask__whenFailed__doesntDisableTheTask() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        long otherInterval = interval3;
        long expInterval = interval2;
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_1, fConfig);
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_3_nReps_1_storeTime, fConfig);

        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        // with null nReps
        // ...........................................................
        prepTask(true, null, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);

        // with multi nReps
        // ...........................................................
        prepTask(true, 10, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);

        // with 1 nReps
        // ...........................................................
        prepTask(true, 1, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
    }

    @Test
    public void j46_withSuccesDependantTask__whenSucceded__onlyIfNRepsFinished_disablesTheTask() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        long otherInterval = interval3;
        long expInterval = interval2;
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_1, fConfig);
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_3_nReps_1_storeTime, fConfig);

        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);

        // with null nReps - TASK KEEPS RUNNING
        // ...........................................................
        prepTask(true, null, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);

        // with multi nReps - TASK KEEPS RUNNING
        // ...........................................................
        prepTask(true, 10, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);

        // with 1 nReps - ONLY HERE TASK GETS DISABLED
        // ...........................................................
        prepTask(true, 1, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
    }

    @Test
    public void j48_withSuccessDependantTask__whenFailedOnFirstRun__taskInterval_and_timeNextRun_areBasedOn_INTERVAL_BASE() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        long otherInterval = interval3;
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_1, fConfig);
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_3_nReps_1_storeTime, fConfig);

        long void4interval = void_4_nReps_3_storeTime_runSetter.interval;
        long baseInterval = fConfig.INTERVAL_BASE;
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        // with null nReps
        // ...........................................................
        prepTask(true, null, timeNow + void4interval, void4interval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(void4interval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(timeNow + void4interval, void_4_nReps_3_storeTime_runSetter.timeNextRun);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);

        // with multi nReps
        // ...........................................................
        prepTask(true, 10, timeNow + void4interval, void4interval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(void4interval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(timeNow + void4interval, void_4_nReps_3_storeTime_runSetter.timeNextRun);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);

        // with 1 nReps
        // ...........................................................
        prepTask(true, 1, timeNow + void4interval, void4interval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(void4interval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(timeNow + void4interval, void_4_nReps_3_storeTime_runSetter.timeNextRun);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);
    }

    @Test
    public void j50_withSuccessDependantTask_thatFailed__whenStillFails__taskInterval_and_timeNextRun_areBasedOn_INTERVAL_BASE() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        long otherInterval = interval3;
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_1, fConfig);
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_3_nReps_1_storeTime, fConfig);

        long void4interval = void_4_nReps_3_storeTime_runSetter.interval;
        long baseInterval = fConfig.INTERVAL_BASE;
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        // with null nReps
        // ...........................................................
        prepTask(true, null, baseInterval + timeNow, baseInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);

        // with multi nReps
        // ...........................................................
        prepTask(true, 10, baseInterval + timeNow, baseInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);

        // with 1 nReps
        // ...........................................................
        prepTask(true, 1, baseInterval + timeNow, baseInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);
    }

    @Test
    public void j52_withSuccessDependantTask_thatFailed__whenSucceded__taskInterval_and_timeNextRun_areBasedOn_successInterval() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        final long timeNow = 90000L;
        long otherInterval = interval3;
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_1, fConfig);
        prepTask(true, null, timeNow + otherInterval, otherInterval, void_3_nReps_1_storeTime, fConfig);

        long successInterval = void_4_nReps_3_storeTime_runSetter.interval;
        long baseInterval = fConfig.INTERVAL_BASE;
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);

        // with null nReps - TASK KEEPS RUNNING WITH SUCCESS_INTERVAL
        // ...........................................................
        prepTask(true, null, baseInterval + timeNow, baseInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(successInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(successInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);

        // with multi nReps - TASK KEEPS RUNNING WITH SUCCESS_INTERVAL
        // ...........................................................
        prepTask(true, 10, baseInterval + timeNow, baseInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(successInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(successInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);

        // with 1 nReps - TASK GETS DISABLED, INTERVAL AND TIMENEXTRUN REMAIN UNCHANGED
        // ...........................................................
        prepTask(true, 1, baseInterval + timeNow, baseInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);
        runnerVoid.getRunList_andSetNextRuns(timeNow);
        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(baseInterval, void_4_nReps_3_storeTime_runSetter.interval);
        assertEquals(baseInterval + timeNow, void_4_nReps_3_storeTime_runSetter.timeNextRun);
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
//        prepTask(true, null, timeNow + otherInterval, otherInterval, void_3_nReps_1_storeTime, fConfig);
//        prepTask(true, 1, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
//        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);
//        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
//
//        // when
//        runnerVoid.getRunList_andSetNextRuns(timeNow);
//
//        // then
//        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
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
//        prepTask(true, null, timeNow + interval4, interval4, void_3_nReps_1_storeTime, fConfig);
//
//        final boolean notActive = false;
//        prepTask(notActive, null, timeNow + newInterval, newInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
//        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
//
//        runnerVoid.setLoopInterval(oldInterval);
//        assertEquals(oldInterval, runnerVoid.getLoopInterval());
//
//        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);
//
//        // when
//        runnerVoid.getRunList_andSetNextRuns(timeNow);
//
//        // then
//        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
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
//        prepTask(true, null, timeNow + otherInterval, otherInterval, void_3_nReps_1_storeTime, fConfig);
//        prepTask(false, null, timeNow + expInterval, expInterval, void_4_nReps_3_storeTime_runSetter, fConfig);
//        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);
//        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
//
//        // when
//        runnerVoid.getRunList_andSetNextRuns(timeNow);
//
//        // then
//        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
//    }
}