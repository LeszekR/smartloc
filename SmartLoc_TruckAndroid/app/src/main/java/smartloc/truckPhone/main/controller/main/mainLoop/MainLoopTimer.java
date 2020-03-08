package smartloc.truckPhone.main.controller.main.mainLoop;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.exceptions.EProdException;
import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;


// =================================================================================================
 @Singleton
 public class MainLoopTimer extends TaskRunnerEngine<Void> {

    private final String TAG = getClass().getSimpleName();



    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public MainLoopTimer() {}


    // TASK_RUNNER_ENGINE
    // =============================================================================================
    @Override
    public void startLoop(ProblemArr problems, long interval) {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    public void stopLoop() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
    }
}
