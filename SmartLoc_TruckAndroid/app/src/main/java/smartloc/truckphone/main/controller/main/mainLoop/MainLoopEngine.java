package smartloc.truckphone.main.controller.main.mainLoop;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Timer;
import java.util.TimerTask;

import javax.inject.Singleton;

import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.truckphone.globals.configuration.Config;


@Singleton
public class MainLoopEngine extends TaskRunnerEngine<Void> {

    private Timer timer = null;
    private TimerTask timerTask;

    private MainLoopEngine THIS;


    // TODO 1: if makes sense - replace Timer with Handler as in InstrTestLocationManager

    public MainLoopEngine(@NotNull Config config) {
        super(config);
        setTHIS();
    }

    /**
     * Setting MainLoopEngine to its <tt>TimerTask</tt> has to be done outside of constructor to
     * make it possible for tests to create correct reference when after creation of
     * spy(MainLoopEngine) loopTimer reference has to point to the spy.
     */
    protected void setTHIS(){
        THIS = this;
    }


    // TASK_RUNNER_ENGINE
    // ==============================================================================================
    @Override
    public void stopLoop() {
        if (timer == null && timerTask == null)
            return;

        if (timer != null)
            timer.cancel();

        if (timerTask != null)
            timerTask.cancel();

        timerTask = null;
        timer = null;
    }

    @Override
    public void startLoop(@Nullable ProblemArr problems, long interval) {
        // MainLoop should ALWAYS run - regardless of any app problems
        // hence we do NOT check problems here, even though we must get them as arg since
        // this is abstract method in the parent class.

        // https://docs.oracle.com/javase/8/docs/api/java/util/Timer.html
        // public Timer(boolean isDaemon)
        // isDaemon - true if the associated thread should run as a daemon.
        //
        // Creates a new timer whose associated thread may be specified to run as a daemon.
        // A daemon thread is called for if the timer will be used to schedule repeating
        // "maintenance activities", which must be performed as long as the application is running,
        // but should not prolong the lifetime of the application.
        timer = new Timer();
        timerTask = makeTimerTask();
        timer.schedule(timerTask, interval, interval);
    }

    @Override
    public boolean isRunning() {
        return timer != null;
    }

    @Override
    public long getDelayInstant() {
        return config.DELAY_INSTANT_RUN_ONCE;
    }

    @NotNull
    protected TimerTask makeTimerTask() {
        return new TimerTask() {
            @Override
            public void run() {
                THIS.runListenerTasks(null);
            }
        };
    }
}
