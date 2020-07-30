package smartloc.truckPhone.main.controller.main.mainLoop;

import java.util.Timer;
import java.util.TimerTask;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;


// =================================================================================================
@Singleton
public class MainLoopTimer extends TaskRunnerEngine<Void> {

    private final String TAG = getClass().getSimpleName();

    private Timer timer;

    private MainLoopTimer loopTimer = this;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public MainLoopTimer() {
    }


    // TASK_RUNNER_ENGINE
    // =============================================================================================
    @Override
    public void startLoop(ProblemArr problems, long interval) {
        timer = new Timer();
        timer.schedule(makeTimerTask(), 0, interval);
    }


    @Override
    public void stopLoop() {
        if (timer != null) timer.cancel();
    }


    private TimerTask makeTimerTask() {
        return new TimerTask() {
            @Override
            public void run() {
                loopTimer.runListenerTasks(null);
            }
        };
    }
}
