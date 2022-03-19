//package smartloc.truckphone.globals.components.taskRunner;
//
//import org.junit.Ignore;
//
//
//@Ignore("UiAutomator crashes on app kill - cannot test it this way. " +
//        "Underlying logic is tested in TaskRunnerMeth_constructor_Test." +
//        "Once you find a way of testing quit/kill the app without testCrash - finish the tests.")
//public class TaskRunnerFunc_nReps_UiAuto_Test {
//
//    // TODO 2: UiAutomator TaskRunner tests - up till noww this seemed impossible to test since this
//    //  action kills the app - UIAutomator cannot cope withSimple this situation.
//
//    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();
//
//    // LEGEND
//    // T - engine restarts twice withSimple interval = DELAY_INSTANT_RUN_ONCE => time to closest task
//    // S - engine restarts twice withSimple interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
//    // c - engine restarts once withSimple interval = time to closest task
//    // i - engine restarts once withSimple interval = shortest task interval
//    // x - engine is stopped
//    // y - TaskRunner runs last reps and stops engine
//    // _ - engine is stopped
//    //
//    // 0 - task is enabled but does not run
//    // 1 - task is enabled and runs immediately
//    // 2 - task runs sooner than its interval
//    // 3 - task runs its last rep and gets disabled
//    // x - task is disabled
//
//
//    // TASK WITH NREPS RUNS ONLY NREPS
//    // =============================================================================================
////    @Test
////    public void c13_withOnlySomeNRepsLeft__whenTaskRunnerCreated__onlyRemainingRepsRun() {
////        // Store reps + test withSimple UiAutomator turning app off => on
////        //  - look to: TaskRunnerFunc_nReps_Test.c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun
////        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
////    }
////
////
////    // ON CREATE AND ON START RUN IMMEDIATELY EXPIRED TIME TASKS
////    // =============================================================================================
////    @Test  // TODO 1: make test
////    public void c28_whenTaskRunnerCreated__tasksWithNoStoreTime_runImmediately() {
//////        when created TaskRunner then all tasks withSimple no storeTime run
//////        when created TaskRunner then all tasks withSimple storeTime run if time due
////        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
////    }
////
////    @Test  // TODO 1: make test
////    public void c29_whenTaskRunnerCreated__storeTimeTasks_dontRunUnlessDue() {
////        //  when stopped and started TaskRunner then only tasks withSimple timeNextRun expired run others dont
////        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
////    }
////
////
////    // ALL TASK PARAMS ARE RESTORED AFTER APP KILL / START
////    // =============================================================================================
////    @Test  // TODO 1: make test
////    public void v64_whenAppKilled_andRestarted__taskRestores_active_state() {
////        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
////    }
////
////    @Test  // TODO 1: make test
////    public void v66_whenAppKilled_andRestarted__taskRestores_nReps_state() {
////        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
////    }
////
////    @Test  // TODO 1: make test
////    public void v68_whenAppKilled_andRestarted__taskRestores_interval_state() {
////        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
////    }
////
////    @Test  // TODO 1: make test
////    public void v70_whenAppKilled_andRestarted__taskRestores_timeNextRun_state() {
////        throw MException.get(EInstrTestException.UNIMPLEMENTED_UIAUTOMATOR_TEST, TAG);
////    }
//}
