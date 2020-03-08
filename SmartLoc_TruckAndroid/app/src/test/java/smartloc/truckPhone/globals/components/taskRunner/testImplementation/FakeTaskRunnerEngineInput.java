package smartloc.truckPhone.globals.components.taskRunner.testImplementation;

import java.util.Timer;
import java.util.TimerTask;

import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;


// =================================================================================================
public class FakeTaskRunnerEngineInput extends TaskRunnerEngine<Integer> {

    private Timer timer = new Timer();

    private FakeTaskRunnerEngineInput thisEngine = this;

    private TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            thisEngine.runListenerTasks(1);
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
