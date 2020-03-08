package smartloc.truckPhone.globals.components.taskRunner.testImplementation;

import java.util.Timer;
import java.util.TimerTask;

import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;


// =================================================================================================
public class FakeTaskRunnerEngineVoid extends TaskRunnerEngine<Void> {

    private Timer timer = new Timer();

    private FakeTaskRunnerEngineVoid thisEngine = this;

    private TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            thisEngine.runListenerTasks(null);
        }
    };

    // =============================================================================================
    @Override
    public void startLoop(ProblemArr problems, long interval) {
        timer.schedule(timerTask, 0, interval);
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    public void stopLoop() {
        timer.cancel();
    }
}
