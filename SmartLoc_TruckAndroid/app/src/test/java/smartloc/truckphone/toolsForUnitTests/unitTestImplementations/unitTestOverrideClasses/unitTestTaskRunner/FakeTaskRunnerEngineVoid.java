package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.TimerTask;

import lombok.Setter;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;

import static smartloc.truckphone.test_helpers.TestUtils.getTimeMsNs;


public class FakeTaskRunnerEngineVoid extends MainLoopEngine {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    @Setter private FakeTaskRunnerEngineVoid thisEngine;
    private long interval;


    // declaration for Mockito to create mocks
    public FakeTaskRunnerEngineVoid(@NotNull Config config) {
        super(config);
    }

    // declaration for Mockito to verify times()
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
