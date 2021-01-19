package smartloc.main.controller.main.mainLoop;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Timer;
import java.util.TimerTask;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.TaskRunnerEngine;


@Singleton
public class MainLoopEngine extends TaskRunnerEngine<Void> {

    private final String TAG = getClass().getSimpleName();

    private Timer timer = null;

    protected final MainLoopEngine loopTimer = this;


    @Inject
    public MainLoopEngine() {}


    // TASK_RUNNER_ENGINE
    // =============================================================================================
    @Override
    public void startLoop(@Nullable ProblemArr problems, long interval) {
        if (problems != null) {
            // TODO implement specific reaction to problems here
            return;
        }

        // https://docs.oracle.com/javase/8/docs/api/java/util/Timer.html
        // public Timer(boolean isDaemon)
        // isDaemon - true if the associated thread should run as a daemon.
        //
        // Creates a new timer whose associated thread may be specified to run as a daemon.
        // A daemon thread is called for if the timer will be used to schedule repeating
        // "maintenance activities", which must be performed as long as the application is running,
        // but should not prolong the lifetime of the application.
        timer = new Timer();
        timer.schedule(makeTimerTask(), interval, interval);
    }

    @Override
    public void stopLoop() {
        if (timer == null)
            return;

        if (isRunning())
            timer.cancel();

        timer = null;
    }

    @Override
    public boolean isRunning() {
        return timer != null;
    }

    @NotNull
    protected TimerTask makeTimerTask() {
        return new TimerTask() {
            @Override
            public void run() {
                loopTimer.runListenerTasks(null);
            }
        };
    }
}
