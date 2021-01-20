package smartloc.globals.components.taskRunner.methodTests;

import org.junit.Test;

import smartloc.exceptions.MException;
import smartloc.globals.components.taskRunner.TaskEnableParams;
import smartloc.globals.components.taskRunner.testImplementation.EFakeTask;
import smartloc.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.test_helpers.waiting_counters.WaitingThread;
import smartloc.test_helpers.waiting_counters.WaitingUtils;
import smartloc.unitTestTools.EUnitTestException;
import smartloc.unitTestTools.TestUtils;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class TaskRunnerMeth_enableDisableTask_Test extends TaskRunnerMeth {

//    @Before
//    public void setUp() throws Exception {
//    }


    // ENABLE DISABLE TASKS
    // ============================================================================================
    @Test
    public void c01_notActiveTask__whenEnabled__taskStartsRunning() {
        // with
        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_3, void_1);
        TestUtils.prepTask(true, null, 0, FakeConfig.UNIT_3, void_3_nReps_1_storeTime);
        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_4, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        // when

        // TIME CALCULATION:
        // (TaskRunner calls adjustloopInterval - this is how startLoop() works)
        // + create TimerTask (10)
        // + delay (= DELAY_INSTANT_RUN_ONCE)
        // (==> only void_3 runs, void_1 is not active)
        // (TaskRunner adjusts loopInterval - from instant run to void_3.interval)
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + void_3.interval
        // (==> only void_3 runs, void_1 is not active)
        // + void_3 interval / 2
        // (... activate void_1, which has the same interval as void_3 ...)
        // (... both tasks are active now ...)
        // + void_3 interval / 2
        // (==> both tasks run)
        // + void_3 interval
        // (==> both tasks run)
        // + void_3 interval / 2 (...stop and verify here)
        final int void3interval = (int) void_3_nReps_1_storeTime.interval;
        int timeoutMs_SMALL = 10 + (int) fConfig.DELAY_INSTANT_RUN_ONCE
                + 10 + void3interval
                + void3interval / 2;
        int timeoutMs_BIG = timeoutMs_SMALL
                + (10 + void3interval / 2)
                + void3interval
                + 10 + void3interval / 2;

        WaitingThread waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, void3interval / 8);
        WaitingThread waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, void3interval / 8);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        verify(taskOwner, times(2)).VOID_1_action();
        verify(taskOwner, times(4)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(2)).startLoop(any(), anyLong());
    }


//    @Test
//    public void c01_notActiveTask__whenEnabled__taskStartsRunning() {
//        // with
//        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_3, void_1);
//        TestUtils.prepTask(true, null, 0, FakeConfig.UNIT_3, void_3_nReps_1_storeTime);
//        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_4, void_4_nReps_3_storeTime_runSetter);
//        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);
//
//        // when
//
//        // TIME CALCULATION:
//        // (TaskRunner calls adjustloopInterval - this is how startLoop() works)
//        // + create TimerTask (10)
//        // + delay (= DELAY_INSTANT_RUN_ONCE)
//        // (... only void_3 is active now ...)
//        // (==> only void_3 runs, void_1 is not active)
//        // (TaskRunner adjusts loopInterval - from instant run to void_3.interval)
//        // + create TimerTask on TaskRunnerEngine restart (10)
//        // + void_3.interval
//        // (==> only void_3 runs, void_1 is not active)
//        // + void_3 interval / 2
//        // (... activate void_1, which has the same interval as void_3 ...)
//        // (... both tasks are active now ...)
//        // (TaskRunner adjusts loopInterval - from instant run to void_3.interval)
//        // + create TimerTask on TaskRunnerEngine restart (10)
//        // + void_3 interval / 2
//        // (==> void_3 runs)
//        // (TaskRunner adjusts loopInterval - from instant run to void_3.interval)
//        // + create TimerTask on TaskRunnerEngine restart (10)
//        // + void_3 interval / 2
//        // (==> void_1 runs)
//        // (TaskRunner adjusts loopInterval - from instant run to void_3.interval)
//        // + create TimerTask on TaskRunnerEngine restart (10)
//        // + void_3 interval / 2
//        // (==> void_3 runs)
//        // (TaskRunner adjusts loopInterval - from instant run to void_3.interval)
//        // + create TimerTask on TaskRunnerEngine restart (10)
//        // + void_3 interval / 2
//        // (==> void_1 runs)
//        // (TaskRunner adjusts loopInterval - from instant run to void_3.interval)
//        // + create TimerTask on TaskRunnerEngine restart (10)
//        // + void_3 interval / 4 (...stop and verify here)
//        final int void3interval = (int) void_3_nReps_1_storeTime.interval;
//        int timeoutMs_SMALL = 10 + (int) fConfig.DELAY_INSTANT_RUN_ONCE
//                + 10 + void3interval
//                + void3interval / 2;
//        int timeoutMs_BIG = timeoutMs_SMALL
//                + (10 + void3interval / 2) * 4
//                + 10 + void3interval / 4;
//
//        WaitingThread waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, void3interval / 8);
//        WaitingThread waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, void3interval / 8);
//        runnerVoid.startTaskLoop(null);
//        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
//        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
//        WaitingUtils.joinWaitingThread(waitingThread_BIG);
//        runnerVoid.stopTaskLoop();
//
//        // then
//        assertFalse(engineVoid.isRunning());
//        verify(taskOwner, times(2)).VOID_1_action();
//        verify(taskOwner, times(4)).VOID_3_NREPS_1_STORETIME_action();
//        verify(engineVoid, times(7)).startLoop(any(), anyLong());
//    }
//
//
    @Test
    public void c02_activeTask__whenDisabled__taskStopsRunning() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    @Test
    public void c03_activeTask__whenEnabled__doesntCalladjustEngineSpeed_ifShould() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}