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

//    private ScheduledExecutorService executorService;
//    protected TimeUnit timeUnit = TimeUnit.SECONDS;
//    protected long shutDownDelay = 5;
//    private final Runnable runnable;


    @Inject
    public MainLoopEngine() {
//        runnable = makeRunnable();
    }


    // TASK_RUNNER_ENGINE
    // =============================================================================================
    @Override
    public void startLoop(@Nullable ProblemArr problems, long interval) {
        if (problems != null) {
            // TODO implement specific reaction to problems here
            return;
        }

//        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);
//        executorService.scheduleAtFixedRate(runnable, interval, interval, timeUnit);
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

        // source:
        // https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/ExecutorService.html#shutdownNow--

//        if (executorService == null)
//            return;
//
//        // Disable new tasks from being submitted
//        executorService.shutdown();
//
//        try {
//            if (!executorService.awaitTermination(shutDownDelay, timeUnit)) {
//                // Cancel currently executing tasks
//                executorService.shutdownNow();
//                // Wait a while for tasks to respond to being cancelled
//                if (!executorService.awaitTermination(shutDownDelay, timeUnit))
//                    // TODO implement correct behaviour in case MainLoop task did not stop here - possibly just ignore it? or else?
//                    System.err.println("Pool did not terminate");
//            }
//        } catch (InterruptedException ie) {
//            // (Re-)Cancel if current thread also interrupted
//            executorService.shutdownNow();
//            // Preserve interrupt status
//            // TODO implement correct behaviour here - should you restore ..interrupt() ?
////            Thread.currentThread().interrupt();
//        }
//        executorService = null;
    }

    @Override
    public boolean isRunning() {
//        return executorService != null && !executorService.isShutdown();
        return timer != null;
    }

//    /**
//     * Extracted to method for test implementation to be able to replace the runnable with test-one.
//     */
//    @NotNull
//    protected Runnable makeRunnable() {
//        return () -> loopTimer.runListenerTasks(null);
//    }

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
