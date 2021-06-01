package smartloc.truckphone.globals.components.taskRunner;

import org.junit.Test;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utils.EInstrTestException;


public class TaskRunnerFunc_nReps_UiAuto_Test {


    private final String TAG = getClass().getSimpleName();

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

    // TODO 1: UiAutomator TaskRunner tests


    // TASK WITH NREPS RUNS ONLY NREPS
    // =============================================================================================
    @Test
    public void c13_withOnlySomeNRepsLeft__whenTaskRunnerCreated__onlyRemainingRepsRun_() {
        // TODO 1: implement : notCreatedYet:StoreReps + test with UiAutomator turning app off => on
        //  - look to: TaskRunnerFunc_nReps_Test.c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun
        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
    }


    // ON CREATE AND ON START RUN IMMEDIATELY EXPIRED TIME TASKS
    // =============================================================================================
    @Test
    public void c28_whenTaskRunnerCreated__tasksWithNoStoreTime_runImmediately() {
        // TODO 9: test with UiAutomator - turn app off => on
//        when created TaskRunner then all tasks with no storeTime run
//        when created TaskRunner then all tasks with storeTime run if time due
        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
    }

    @Test
    public void c29_whenTaskRunnerCreated__storeTimeTasks_dontRunUnlessDue() {
        // TODO 1: test with UiAutomator - turn app off => on
        //  when stopped and started TaskRunner then only tasks with timeNextRun expired run others dont
        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
    }


    // ALL TASK PARAMS ARE RESTORED AFTER APP KILL / START
    // =============================================================================================
    @Test
    public void v64_whenAppKilled_andRestarted__taskRestores_active_state() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
    }

    @Test
    public void v66_whenAppKilled_andRestarted__taskRestores_nReps_state() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
    }

    @Test
    public void v68_whenAppKilled_andRestarted__taskRestores_interval_state() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
    }

    @Test
    public void v70_whenAppKilled_andRestarted__taskRestores_timeNextRun_state() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
    }
}
