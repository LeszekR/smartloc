package smartloc.globals.components.taskRunner.testImplementation;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.TimerTask;

import smartloc.globals.components.problemList.ProblemArr;
import smartloc.main.controller.main.mainLoop.MainLoopEngine;

import static smartloc.globals.components.test_helpers.TestUtils.getTimeMsNs;


public class FakeTaskRunnerEngineVoid extends MainLoopEngine {

    private final String TAG = getClass().getSimpleName();

    private final FakeTaskRunnerEngineVoid thisEngine = this;
    private long interval;

    @Override
    public void startLoop(@Nullable ProblemArr problems, long interval) {
        System.out.println("++ FakeTaskRunnerEngineVoid start, time: " + getTimeMsNs() + ", interval: " + interval + " ++");
        this.interval = interval;
        super.startLoop(problems, interval);
    }

    @Override
    @NotNull
    protected TimerTask makeTimerTask() {
        return new TimerTask() {
            @Override
            public void run() {
                System.out.println("#### (TaskRunnerEngine.runListenerTasks(), time: " + getTimeMsNs() + ", interval: " + interval + ") ####");
                thisEngine.runListenerTasks(null);
            }
        };
    }
}
