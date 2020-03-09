package smartloc.truckPhone.globals.components.taskRunner.testImplementation;

import java.util.Timer;
import java.util.TimerTask;

import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.truckPhone.globals.components.utils.Utils;


// =================================================================================================
public class FakeTaskRunnerEngineVoid extends TaskRunnerEngine<Void> {


    private final String TAG = getClass().getSimpleName();

    private Timer timer;

    private FakeTaskRunnerEngineVoid thisEngine = this;

    private TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            Utils.logNamePid(TAG,"TIMER RUNS");
            thisEngine.runListenerTasks(null);
        }
    };

    // =============================================================================================
    @Override
    public void startLoop(ProblemArr problems, long interval) {
        Utils.logNamePid(TAG,"CREATING TIMER");

        // https://docs.oracle.com/javase/8/docs/api/java/util/Timer.html
        // public Timer(boolean isDaemon)
        // isDaemon - true if the associated thread should run as a daemon.
        //
        // Creates a new timer whose associated thread may be specified to run as a daemon.
        // A daemon thread is called for if the timer will be used to schedule repeating
        // "maintenance activities", which must be performed as long as the application is running,
        // but should not prolong the lifetime of the application.
        timer = new Timer(true);

        timer.schedule(timerTask, 0, interval);
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    public void stopLoop() {
        if (timer == null) return;
        timer.cancel();
    }
}
