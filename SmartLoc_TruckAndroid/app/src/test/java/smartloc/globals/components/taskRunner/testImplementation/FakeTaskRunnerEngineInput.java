package smartloc.globals.components.taskRunner.testImplementation;

import java.util.Timer;
import java.util.TimerTask;

import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.TaskRunnerEngine;


// =================================================================================================
public class FakeTaskRunnerEngineInput extends TaskRunnerEngine<Integer> {

    private Timer timer;

    private final FakeTaskRunnerEngineInput thisEngine = this;

    private final TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            thisEngine.runListenerTasks(1);
        }
    };

    // =============================================================================================
    @Override
    public void startLoop(ProblemArr problems, long interval) {
        timer = new Timer(true);
        timer.schedule(timerTask, 0, interval);
    }


    @Override
    public void stopLoop() {
        if (timer == null) return;
        timer.cancel();
    }
}
