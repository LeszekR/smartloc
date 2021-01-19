package smartloc.globals.components.taskRunner.testImplementation;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.TimerTask;

import smartloc.globals.components.problemList.ProblemArr;
import smartloc.main.controller.main.mainLoop.MainLoopEngine;

import static smartloc.test_helpers.TestUtils.getTimeMsNs;


public class FakeTaskRunnerEngineVoid extends MainLoopEngine {

    private final String TAG = getClass().getSimpleName();

    private final FakeTaskRunnerEngineVoid thisEngine = this;
    private long interval;

    public FakeTaskRunnerEngineVoid() {
        super();
//        timeUnit = TimeUnit.MILLISECONDS;
    }

    @Override
    public void restartLoop(ProblemArr problems, long interval){
        super.restartLoop(problems, interval);
    }

    @Override
    public void startLoop(@Nullable ProblemArr problems, long interval) {
        System.out.println("++ FakeTaskRunnerEngineVoid start, time: " + getTimeMsNs() + ", interval: " + interval + " ++");
        this.interval = interval;
        super.startLoop(problems, interval);
    }

//    @Override
//    @NotNull
//    protected Runnable makeRunnable() {
//        return new Runnable() {
//            @Override
//            public void run() {
//                long thId = Thread.currentThread().getId();
//                System.out.println("#### [" + thId + "] (TaskRunnerEngine.runListenerTasks(), time: " + getTimeMsNs() + ", interval: " + interval + ") ####");
//                thisEngine.runListenerTasks(null);
//            }
//        };
//    }

    @Override
    @NotNull
    protected TimerTask makeTimerTask() {
        return new TimerTask() {
            @Override
            public void run() {
                long thId = Thread.currentThread().getId();
                System.out.println("#### [" + thId + "] (TaskRunnerEngine.runListenerTasks(), time: " + getTimeMsNs() + ", interval: " + interval + ") ####");
                thisEngine.runListenerTasks(null);
            }
        };
    }
}
