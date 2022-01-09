package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner;

import org.jetbrains.annotations.NotNull;

import java.util.Timer;
import java.util.TimerTask;

import lombok.Getter;
import lombok.Setter;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.truckphone.globals.configuration.Config;

import static smartloc.truckphone.test_helpers.TestUtils.getTimeMsNs;


public class FakeTaskRunnerEngineInput extends TaskRunnerEngine<Integer> {

    @Setter private FakeTaskRunnerEngineInput thisEngine;
    private long interval;

    private Timer timer;
    private TimerTask timerTask;
    @Setter
    @Getter
    private int input = 0;


    // declaration for Mockito to create mocks
    public FakeTaskRunnerEngineInput(@NotNull Config config) {
        super(config);
    }

    // declaration for Mockito to verify times()
    @Override
    public void restartLoop(ProblemArr problems, long interval) {
        super.restartLoop(problems, interval);
    }

    @Override
    public void startLoop(ProblemArr problems, long interval) {
        System.out.println("++ FakeTaskRunnerEngineINPUT start, interval: " + interval + "  ++");
        this.interval = interval;
        if (problems != null)
            return;
        timer = new Timer();
        timerTask = makeTimerTask();
        timer.schedule(timerTask, interval, interval);
    }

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
                long thId = Thread.currentThread().getId();
                System.out.println("#### [" + thId + "] (TaskRunnerEngineINPUT.runListenerTasks(), time: " + getTimeMsNs() + ", interval: " + interval + ") ####");
                thisEngine.runListenerTasks(++input);
            }
        };
    }
}
