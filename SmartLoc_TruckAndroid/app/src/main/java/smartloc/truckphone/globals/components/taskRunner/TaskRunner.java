package smartloc.truckphone.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;

import static smartloc.truckphone.testTools.MyLog.cleanName;
import static smartloc.truckphone.testTools.MyLog.logTaskRunner;
import static smartloc.truckphone.test_helpers.TestUtils.getTimeMs;
import static smartloc.truckphone.test_helpers.TestUtils.getTimeMsNs;
import static smartloc.truckphone.test_helpers.TestUtils.getTimeNs;

/**
 * Runs periodic and single {@link LoopTask}s.
 * <br><br>
 * Its method {@link TaskRunner#runAllTasks(Object)} is triggered
 * by its {@link TaskRunnerEngine} periodically. The run-interval is adjusted to the shortest necessary
 * for all the tasks to keep their pace set by their <tt>interval</tt>. {@link LoopTask} with longer
 * interval will only run every few calls to <tt>runAllTasks()</tt>.
 * <br><br>
 * Running task just once is controlled by the {@link LoopTask#getNReps()} = 1. In such a case the <tt>LoopTask</tt>
 * will be disabled in {@link TaskRunner#setAllTasksNrepsIntervalTime(ArrayList, long)}.
 * <br>
 * Running task immediately is controlled by the {@link TaskEnableParams#taskRestart} = TRUE.
 * Task enabled with such params will run after {@link Config#DELAY_INSTANT_RUN_ONCE} ms.
 * <br><br>
 * After each run of <tt>runAllTasks()</tt> - and after each {@link TaskRunner#enableTask(IELoopTask, TaskEnableParams)},
 * or {@link TaskRunner#disableTask(IELoopTask)} - <tt>loopInterval</tt> is adjusted in
 * {@link TaskRunner#adjustEngineSpeedIfShould(boolean, ProblemArr, Long)}. If any task is due at this moment
 * then the {@link TaskRunnerEngine} is restarted immediately with just mimimum delay of
 * {@link Config#DELAY_INSTANT_RUN_ONCE}, and then immediately adjusted again to one of the following two:
 * either {@link LoopTask#getTimeNextRun()} less <tt>System.currentTimeMillis()</tt> or
 * {@link LoopTask#getInterval()} depending which is shorter.
 * <br><br>
 * <tt>TaskRunner</tt> implementation may pass an argument to its {@link LoopTask#callback}s. It
 * can be <tt>null</tt> and then <tt>T</tt> must be set to <tt>Void</tt>. The {@link TaskRunnerEngine}
 * must be parametrized with the same <tt>T</tt>. The <tt>TaskRunnerEngine</tt> implementation
 * must pass the argument to <tt>TaskRunner.runAllTasks(T)</tt>.
 * <br><br>
 * In order to minimize frequency of {@link TaskRunnerEngine} restarts <tt>TaskRunner</tt> observes the following rules:
 * <ul>
 *     <li> If freshly enabled {@link LoopTask} is enabled with {@link TaskEnableParams#taskRestart}=FALSE
 *     and its <tt>timeNextRun</tt> falls BETWEEN <tt>TaskRunner.loopNextTime</tt> and
 *     <tt>loopNextTime</tt> + <tt>loopInterval</tt> then the task will run
 *     at the closest call to {@link TaskRunner#runAllTasks(Object)}, and then will fall into its
 *     rythm set by its <tt>interval</tt>,</li>
 *
 *     <li>If freshly enabled {@link LoopTask} is enabled with {@link TaskEnableParams#taskRestart}=FALSE
 *     and its <tt>timeNextRun</tt> falls AFTER <tt>loopNextTime</tt> + <tt>loopInterval</tt>
 *     then the task will wait and run at the call to {@link TaskRunner#runAllTasks(Object)} which directly
 *     precedes the <tt>LoopTask.nextTimeRun</tt> and then will fall into its
 *     rythm set by its <tt>interval</tt>,</li>
 *
 *     <li>To qualify <tt>LoopTask</tt> for current {@link TaskRunner#runAllTasks(Object)} <tt>TaskRunner</tt>
 *     checks if the task is due now. This is done in {@link TaskRunner#isTaskDue(LoopTask, long)}
 *     where <tt>TaskRunner</tt> attempts to accommodate for clock imprecision by adding
 *     {@link Config#INTERVAL_MARGIN} to current {@link System#currentTimeMillis()}. Unless the
 *     time difference caused by the clock is bigger than <tt>Config.INTERVAL_MARGIN</tt> this will
 *     prevent skipping a task as not due while only computer's clock or {@link TaskRunnerEngine}
 *     (like <tt>java.utilTimer</tt>) runs a little early (and Java docs state openly that <tt>Timers</tt>
 *     do not guarantee exact time, neither do computer processors). It may be important when
 *     <tt>TaskRunner.loopInterval</tt> is long (like 1 hr), when delaying a task so much should not happen.
 *     </li>
 *
 *     <li>If {@link LoopTask} enabled earlier, now active, has {@link LoopTask#getInterval()}
 *     longer than current {@link TaskRunner#loopInterval} then it will always run one <tt>loopInterval</tt>
 *     early of time set by its last run time and its own <tt>interval</tt>. It is the result of running
 *     tasks taking always a chunk of time and {@link TaskRunnerEngine} (like <tt>java.util.Timer</tt>)
 *     scheduling next call to {@link TaskRunner#runAllTasks(Object)} only after previous call finished. Thus
 *     previously calculated time of next loop for the long-interval-task, when <tt>TaskRunner</tt>
 *     runs on shorter <tt>loopInterval</tt>, will fall before actual call to the click of
 *     <tt>TaskRunnerEngine</tt> planned for it at the time of its run (the click will have been delayed
 *     by time consumed by <tt>runAllTasks()</tt> between subsequent calls to the long-interval task). So during last
 *     call to {@link TaskRunner#adjustEngineSpeedIfShould(boolean, ProblemArr, Long)} preceding
 *     the oringinally planned call for the task its <tt>timeNextRun</tt> falls short of the
 *     next run, so it gets called sooner. For this reason you should consider settint <tt>Looptask.getInterval()</tt>
 *     slightly longer (by 5-10%) than actually required to run - the excess time in <tt>interval</tt>
 *     in most cases will make the task timeNextRun fall in the loopInterval-window which just follows the
 *     intended point in time of the task run, what will make it run at exactly this time. However
 *     this solution in case <tt>TaskRunner.loopInterval</tt> actually equals the <tt>task's interval</tt>
 *     it will run at its full <tt>interval</tt> (extended by the 5-10%). </li>
 * </ul>
 * <br>
 * EXAMPLES of time-scenarios while enabling tasks.
 * <br>(Here are some basic variations. Combining start loop, stop loop, enable task, disableAutoActivation task -
 * result in more variations but all governed by the same rules.)
 * <br>(See also scearios in <tt>..test.java.smartloc.truckphone.globals.components.taskRunner.functionalityTests</tt> and <tt>....methodTests</tt>)
 * <br>
 * <br> LEGEND
 * <br> T - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
 * <br> S - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
 * <br> i - engine restarts once with interval = shortest task interval
 * <br>
 * <br> 0 - task is enabled but does not run
 * <br> 1 - task is enabled and runs immediately
 * <br> 2 - task runs sooner than its interval
 * <br><br><code>
 * <br> NO RUN-ON-START
 * <br> engine       ---\-----------\--\--\--\--\--\--\-
 * <br> interval__4  ---\-----------\--------2--------2-
 * <br> interval__2  -------------0-2--\--\--\--\--\--\-
 * <br>
 * <br> engine       ---\-----------\-S--\--\--\--\--\--
 * <br> interval: 4  ---\-----------\----------2--------
 * <br> interval: 1  -----------------1--\--\--\--\--\--
 * <br>
 * <br> engine       --\--\--\--\--\--\--\--\--\--\--\--
 * <br> interval: 4  -------0---------2--------2--------
 * <br> interval: 1  --\--\--\--\--\--\--\--\--\--\--\--
 * <br>
 * <br>
 * <br> WITH RUN-ON-START
 * <br> engine       ---\---------T-i--\--\--\--\--\--\-
 * <br> interval: 4  ---\-----------\--------2--------2-
 * <br> interval: 1  -------------1-2--\--\--\--\--\--\-
 * <br>
 * <br> engine       ---\-----------\-S--\--\--\--\--\--
 * <br> interval: 4  ---\-----------\----------2--------
 * <br> interval: 1  -----------------1--\--\--\--\--\--
 * <br>
 * <br> engine       --\--\-S--\--\--\--\--\--\--\--\--\
 * <br> interval: 4  -------1--------2--------2--------2
 * <br> interval: 1  --\--\-2--\--\--\--\--\--\--\--\--\
 * </code>
 * <br><br>
 *
 * @param <T> type of argument passed in {@link TaskRunner#runAllTasks(Object)}
 */
public abstract class TaskRunner<T> {

    private final String TAG = cleanName(this);

    public String getMyId() {
        return "(" + getClass().getSimpleName().split("\\$")[0] + ") TaskRunner-" + idTime + "-ns";
    }

    final long idTime = getTimeNs(6);


    protected final Config config;
    private final UtilsTime utilsTime;
    private final TaskRunnerEngine<T> engine;
    private final TaskRunnerStorage storage;

    private boolean isVoidInputType;
    protected boolean isInputNullable;

    protected final ArrayList<LoopTask> tasks = new ArrayList<>();
    protected final ArrayList<LoopTask> tasksToRun = new ArrayList<>();
    protected long loopInterval;
    protected long loopNextTime;


    /**
     * For implementations whose callbacks need input data.
     * <br><br>Is set every time <tt>runAllTasks</tt> or <tt>runTask</tt> is called,
     * by <tt>{@link TaskRunnerEngine}</tt>, (here: <tt>engine</tt>) in <tt>runListenerTasks()</tt>.
     * <br><br>Is set immediately before running sinlge task or all tasks who will then
     * get their input data from it.
     * <br><br>(Before setting its type is checked - if it is not  <tt>T</tt>  then <tt>Exception</tt> is thrown.)
     * <br><br>Example:<br><tt>Location</tt> for <tt>{@link LocTracker}</tt>.
     */
    protected T input;


    // ABSTRACT
    // ==============================================================================================

    /**
     * Here all <tt>{@link LoopTask}s</tt> must be created with the use of:
     * <ul>
     * <li>{@link TaskRunner#addSingleRunTask(IELoopTask, long, Long, Class, Runnable, boolean)} </li>
     * <li>{@link TaskRunner#addRepsLimitedTask(IELoopTask, long, Long, Class, Runnable, Integer, boolean)} </li>
     * <li>{@link TaskRunner#addRepsUnlimitedTask(IELoopTask, long, Long, Class, Runnable, boolean)} </li>
     * <li>{@link TaskRunner#addPermanentTask(IELoopTask, long, Long, Class, Runnable)} </li>
     * </ul>
     */
    protected abstract void createTasks();


    /**
     * If given implementation of <tt>TaskRunner</tt> can only run its <tt>{@link TaskRunnerEngine}</tt>
     * when some conditions are satisfieed (like e.g. <tt>{@link LocTracker}</tt>) then
     * <tt>checkProblems()</tt> must:
     * <ul>
     *     <li>call <tt>{@link AppState}</tt> to get list of current <tt>{@link EProblem}</tt> associated
     *     with this <tt>TaskRunner</tt> implementation preventing its engine from running,</li>
     *      <li>if problems were found - call associated method in <tt>{@link Info}</tt>
     *      asking the user to fix the problems,</li>
     *      <li>if no problems were found - call associated method in <tt>{@link Info}</tt> to
     *      remove any information about problems currently being shown to the user.</li>
     * </ul>
     *
     * @return <tt>ArrayList</tt>  containg  <tt>EProblem</tt> that block this <tt>TaskRunner</tt>'s
     * <tt>{@link TaskRunnerEngine}</tt>.
     */
    protected abstract ProblemArr checkProblems();

    private final List<ILoopTaskSuccessChecker> runSettersList;


    /** CONSTRUCTOR, INIT */
    // ==============================================================================================

    /**
     * @param config
     * @param storage
     * @param utilsTime
     * @param engine
     * @param runSettersArr nullable if no <tt>LoopTasks</tt> in this implementation of <tt>TaskRunner</tt>
     *                      use <tt>nextRunSetters</tt>; otherwise all <tt>ILoopTaskSuccessCheckers</tt>
     *                      needed for this <tt>TaskRunner LoopTasks</tt> must be passed here.
     */
    public TaskRunner(
            @NotNull Config config,
            @NotNull TaskRunnerStorage storage,
            @NotNull UtilsTime utilsTime,
            @NotNull TaskRunnerEngine<T> engine,
            @Nullable ILoopTaskSuccessChecker... runSettersArr) {

        this.config = config;
        this.utilsTime = utilsTime;
        this.engine = engine;
        this.storage = storage;

        runSettersList = Arrays.asList(runSettersArr);

        setIsVoidInputType();
        engine.setListener(this);

        createTasks();
        restoreTaskParamsFromStorage();
    }


    /** RUN, STOP */
    // ==============================================================================================

    /**
     * 1. calculates loopoInterval and <br>
     * 2. starts TaskRunnerEngine with this loopInterval.
     * <br><br>
     * See also: {@link TaskRunner#getMinIntervalOfActiveTasks}
     *
     * @param problems {@link ProblemArr} of problems preventing this <tt>TaskRunner</tt> from running
     */
    public /*final*/ void startTaskLoop(ProblemArr problems) {
        adjustEngineSpeedIfShould(true, problems, timeMillisNow());
    }

    /**
     * Implementations MUST call <tt>super.stop()</tt>.
     * <br>Otherwise the {@link TaskRunnerEngine} may keep running with unpredictable consequences
     */
    public void stop() {
        // TODO test-cleanup: remove log after tests
        logTaskRunner(TAG, "++ TaskRunner stop() time; " + getTimeMsNs() + " ++");

        engine.stopLoop();
    }


    /**
     * CREATE, DELETE, ENABLE, DISABLE TASKS
     */
    // ==============================================================================================
    protected final void addPermanentTask(
            @NotNull IELoopTask id,
            long interval,
            @Nullable Long failInterval,
            @Nullable Class<? extends ILoopTaskSuccessChecker> nextRunSetterClass,
            @NotNull Runnable callback) {

        tasks.add(new LoopTaskPermanent(storage, id, callback, engine.getDelayInstant(), failInterval, findRunSetter(nextRunSetterClass), interval));
    }

    protected final void addSingleRunTask(
            @NotNull IELoopTask id,
            long interval,
            Long failInterval,
            @Nullable Class<? extends ILoopTaskSuccessChecker> nextRunSetterClass,
            @NotNull Runnable callback,
            boolean active) {

        tasks.add(new LoopTaskSingleRun(storage, id, callback, engine.getDelayInstant(), failInterval, findRunSetter(nextRunSetterClass), interval, active));
    }

    protected final void addRepsLimitedTask(
            @NotNull IELoopTask id,
            long interval,
            Long failInterval,
            @Nullable Class<? extends ILoopTaskSuccessChecker> nextRunSetterClass,
            @NotNull Runnable callback,
            @NotNull Integer nReps,
            boolean active) {

        tasks.add(new LoopTaskRepsLimited(storage, id, callback, engine.getDelayInstant(), failInterval, findRunSetter(nextRunSetterClass), interval, nReps, active));
    }

    protected final void addRepsUnlimitedTask(
            @NotNull IELoopTask id,
            long interval,
            @Nullable Long failInterval,
            @Nullable Class<? extends ILoopTaskSuccessChecker> nextRunSetterClass,
            @NotNull Runnable callback,
            boolean active) {

        tasks.add(new LoopTaskRepsUnlimited(storage, id, callback, engine.getDelayInstant(), failInterval, findRunSetter(nextRunSetterClass), interval, active));
    }


    /**
     * RUN TASKS
     */
    // ==============================================================================================

    /**
     * Utility method for implementations of {@link TaskRunner} parametrized with <tt>Void</tt>.
     * <br>Example of such implementation: {@link MainLoop}.
     * <br><br>Will throw when used with implementations requiring non-null input.
     */
    public final synchronized void runAllTasks() {
        if (!isVoidInputType)
            throw MException.get(EProdException.NULL_INPUT_FOR_NONNULL_TASK_RUNNER, TAG);
        runAllTasks(null);
    }

    /**
     * <tt>Synchronized</tt> in case like {@link LocTracker} who has 2 engines to toggle between.
     * If one egine runs tasks (in its <tt>Thread</tt>), and at this moment the other is started
     * then they can get race conditions in <tt>runAllTasks()</tt>.
     *
     * @param input
     */
    public final synchronized void runAllTasks(T input) {
        setInput(input);

        // TODO test-cleanup: remove log after tests
        logTaskRunner(TAG, "*** TaskRuner.runAllTasks() ==> time: " + getTimeMsNs() + " ****************");

        long timeNow = timeMillisNow();

        /*ArrayList<LoopTask> runList = */
        getRunList(timeNow);

        // time has changed, but for now we plan with old interval
        loopNextTime = timeNow + loopInterval;

        // TODO test-cleanup: remove log after tests
        logTaskRunner(TAG, "\t----- running -> time: " + getTimeMsNs() + " -----------------");
        for (LoopTask loopTask : tasksToRun)
            if (loopTask.isActive())   // the task may have just been disabled by another task
                loopTask.callback.run();

        setAllTasksNrepsIntervalTime(tasksToRun, timeNow);

        // tasksToRun must be cleared for enableTask() with runOnStart to be called immediately
        // between calls to runAllTasks() - such task checks if it is already in tasksToRun and
        // does not run if it is
        tasksToRun.clear();

        adjustEngineSpeedIfShould(false, null, timeNow);
    }

    /**
     * Collects only tasks that should run now.
     * <br>
     * Sets each <tt>task.getTimeNextRun()</tt> by adding <tt>task.getInterval()</tt> to <tt>timeNow</tt>
     *
     * @param timeNow time when {@link TaskRunner#runAllTasks(Object)} started. This time-point is passed
     *                along to {@link TaskRunner#isTaskDue(LoopTask, long)} where it is used
     *                as reference time-point for calculating {@link LoopTask#getTimeNextRun()}.
     *                <br><br>
     *                Every time <tt>runAllTasks()</tt> finished its tasks-run-loop it calls
     *                {@link TaskRunner#adjustEngineSpeedIfShould(boolean, ProblemArr, Long)}.
     *                There {@link TaskRunner#loopInterval} is compared with <tt>timeNextRun</tt>
     *                of each active <tt>LoopTask</tt>. If any active <tt>LoopTask</tt> should be
     *                run earlier than would happen with current <tt>loopInterval</tt> unchanged then
     *                <tt>loopInterval</tt> is shortened accordingly. To avoid this happening
     *                EVERY TIME after <tt>runAllTasks()</tt> (running tasks always takes time) - time
     *                of <tt>runAllTasks()</tt> start is passed as reference point.
     * @return <tt>ArrayList</tt> of {@link LoopTask}s that should run now - not used in <tt>TaskRunner</tt>
     * but used in tests
     */
    protected ArrayList<LoopTask> getRunList(long timeNow) {
//        ArrayList<LoopTask> tasksReadyToRun = new ArrayList<>();

        synchronized (this) {
            // TODO test-cleanup: remove log after tests
            logTaskRunner(TAG, "  === TaskRuner.getRunList() ==> time: " + getTimeMs() + " =================");

            for (LoopTask task : tasks)
                if (task.isActive() && isTaskDue(task, timeNow))
                    tasksToRun.add(task);
        }
        return tasksToRun;
    }

    /**
     * VERSION 1:
     * <br>We check if <tt>task.getTimeNextRun()</tt> falls between this and next <tt>runAllTasks()</tt>
     * call times. If it does - we will speed-up the <tt>task</tt> call to run it now and by doing so
     * to level its period with already running <tt>tasks</tt> periods. This will spare
     * {@link TaskRunnerEngine#restartLoop(ProblemArr, long)} calls.
     * <br><br>
     * VERSION 2:
     * <br>We compare <tt>task.getTimeNextRun()</tt> shortened arbitrarily by
     * <tt>{@link Config#INTERVAL_MARGIN}</tt> ms to make sure that <tt>runAllTasks()</tt> runs the
     * task even when slightly imprecise time is returned by the OS (computer clock does not
     * guarantee full precision).
     *
     * @param task    <tt>LoopTask</tt> being checked if should run now
     * @param timeNow time of current call to <tt>runAllTasks()</tt>
     * @return <tt>true</tt> if <tt>Looptask.getTimeNextRun()</tt> is due
     */
    private boolean isTaskDue(@NotNull LoopTask task, long timeNow) {
        // TODO test-cleanup: remove log after tests
        final boolean due = task.getTimeNextRun() < timeNow + loopInterval + config.INTERVAL_MARGIN;
        logTaskRunner(TAG, "isTaskDue() = " + due + ": timeNow " + timeNow % 100000 + ", timeNextRun " + task.getTimeNextRun() % 100000 + ", " + task.id);

        return task.getTimeNextRun() < timeNow + loopInterval + config.INTERVAL_MARGIN;
    }

    /**
     * Runs immediately single <tt>LoopTask</tt> that is waiting for fresh <tt>input</tt>.
     * <br><br>
     * Examples of use (in <tt>{@link LocTracker}</tt>):
     * <ul>
     *     <li>last <tt>Location</tt> is fresh enough - run now the task with this <tt>Location</tt></li>
     *     <li>it is impossible to get fresh <tt>Location</tt> - run now the task with <tt>Location = null</tt></li>
     * </ul>
     *
     * @param id    <tt>LoopTask</tt> id
     * @param input <tt>input</tt> to be used by the <tt>LoopTask</tt>
     */
    @VisibleForTesting(otherwise = VisibleForTesting.PROTECTED)
    public final void runTask(@NotNull IELoopTask id, @Nullable T input) {
        setInput(input);
        getTask(id).callback.run();
    }

    private void runTaskInstantly(@NotNull LoopTask task, long timeNow) {
        if (!isVoidInputType) {
            // DO NOT run input-dependent task DIRECTLY - instead make it due now - that will restart
            // TaskRunnerEngine which will first yield input for the task before running it.
            task.setTimeNextRun(-1);
        }
        // for task enabled by another task during TaskRunner.runAllTasks() with runOnStart=true
        // to check if it should be called immediately or not because it is already in tasksToRun,
        // what will make it run just now anyway (we prevent double-run this way)
        else if (!tasksToRun.contains(task)) {
            runTask(task.id, null);
            setTaskNrepsIntervalTime(task, timeNow);
        }

        //        if (isVoidInputType) {
//            runTask(task.id, null);
//            setTaskNrepsIntervalTime(task, timeNow);
//        } else {
//            // DO NOT run input-dependent task DIRECTLY - instead make it due now - that will restart
//            // TaskRunnerEngine which will first yield input for the task before running it.
//            task.setTimeNextRun(-1);
//        }
    }


    /**
     * SET NEXT RUN FOR TASKS AFTER RUN
     */
    // ==============================================================================================
    @VisibleForTesting
    protected void setAllTasksNrepsIntervalTime(ArrayList<LoopTask> tasksReadyToRun, long timeNow) {
        for (LoopTask task : tasksReadyToRun)
            setTaskNrepsIntervalTime(task, timeNow);
    }

    private void setTaskNrepsIntervalTime(LoopTask task, long timeNow) {
        if (task.nextRunSetter != null)
            setSuccessDependantTask(task, timeNow);
        else if (task.getNReps() != null)
            setNRepsDependantTask(task);

        if (task.isActive())
            task.setTimeNextRun(timeNow + task.getInterval());
    }

    /**
     * SuccessDependantTask is guaranteed to have its <tt>failInterval</tt> set by <tt>Exception</tt>
     * in {@link LoopTask} constructor
     */
    @SuppressWarnings("ConstantConditions")
    private void setSuccessDependantTask(LoopTask task, long timeNow) {
        final boolean isTaskSuccess = task.nextRunSetter.hasSuccess(task.id);
        final boolean isSuccessInterval = task.getInterval() == task.successInterval;

        // TODO test-cleanup: remove log after test
//        logTaskRunner(TAG, "\t^^ setSuccessDependantTask 0: interval: " + task.getInterval() + ", successInterval: " + task.successInterval + ", task: " + task.id);
//        logTaskRunner(TAG, "\t^^ setSuccessDependantTask 1: isTaskSuccess: " + isTaskSuccess + ", isSuccessInterval: " + isSuccessInterval + ", task: " + task.id);

        if (task.getNReps() != null)
            if (isTaskSuccess)
                setNRepsDependantTask(task);

        // TODO test-cleanup: remove log after test
//        if (!task.isActive()) logTaskRunner(TAG, "\t^^ setSuccessDependantTask 2: task got DISABLED, task: " + task.id);

        if (!task.isActive())
            return;

        if (isTaskSuccess && !isSuccessInterval) {
            task.setInterval(task.successInterval);
            // TODO test-cleanup: remove log after test
//            logTaskRunner(TAG, "\t^^ setSuccessDependantTask 3: task gets its SUCCESS_INTERVAL, task: " + task.id);

        } else if (!isTaskSuccess && isSuccessInterval) {
            task.setInterval(task.failedInterval);
            // TODO test-cleanup: remove log after test
//            logTaskRunner(TAG, "\t^^ setSuccessDependantTask 4: task gets INTERVAL_BASE interval: " + config.INTERVAL_BASE + " , task: " + task.id);
        }
    }

    private void setNRepsDependantTask(@NotNull LoopTask task) {
        assert task.getNReps() != null;
        task.setNReps(task.getNReps() - 1);
        task.setActive(task.getNReps() > 0);

        // TODO test-cleanup: remove log after test
        logTaskRunner(TAG, "\t @@ " + task.id + " nReps: " + task.getNReps());
    }


    /**
     * ADJUST ENGINE
     */
    // ==============================================================================================
    protected synchronized void adjustEngineSpeedIfShould(boolean engineRestart,
                                                          @Nullable ProblemArr problems,
                                                          @NotNull Long timeNow) {

        if (noTasksToRun()) {
            engine.stopLoop();
            return;
        }

        long minInterval = getMinIntervalOfActiveTasks(timeNow);

        // You must check isRunning() for the following case:
        // -> TaskRunner has been started
        // -> TaskRunner.loopInterval has been set at DELAY_INSTANT_RUN_ONCE
        // -> TaskRunner has been then stopped before loopInterval could be set to other
        // -> now some task was enabled calling enableTask() / adjustEngineSpeedIfShould(FALSE, ...)
        // -> the task.getTimeNextRun() was closer than now() + DELAY_INSTANT_RUN_ONCE hence loopInterval
        // is set to DELAY_INSTANT_RUN_ONCE
        // ... as a result minInterval==loopInterval AND the engine is NOT running so without
        // checking if engine.isRunning() the engine will not be started
        if ((timeNow + minInterval) == loopNextTime && engine.isRunning() && !engineRestart)
            return;

        // TODO test-cleanup: remove log after test
        long intervalBefore = loopInterval;

        loopInterval = minInterval;
        loopNextTime = timeNow + loopInterval;

        // TODO test-cleanup: remove log after test
        logTaskRunner(TAG, getMyId() + " => adjustEngineSpeedIfShould().minInterval: " + minInterval + ", loopInterval before/after: " + intervalBefore + "/" + loopInterval);

        if (problems == null)
            problems = checkProblems();

        // TODO test-cleanup: remove log after test
        logTaskRunner(TAG, getMyId() + " => adjustEngineSpeedIfShould().restartLoop() time: " + getTimeMs() + ", interval: " + minInterval + ", engineRestart: " + engineRestart);

        // if problems prevent engine from running it should stop here - check the TaskRunnerEngine implementation
        engine.restartLoop(problems, minInterval);
    }

    private boolean noTasksToRun() {
        for (LoopTask task : tasks)
            if (task.isActive())
                return false;
        return true;
    }

    /**
     * Calculates the <tt>loopInterval</tt>.
     *
     * @param timeNow point in time from which remaining time is calculated for the next run of
     *                each active {@link LoopTask}. <br>Possible times:
     *                <ul><li>time of start of last {@link #runAllTasks(Object)} - the same time for
     *                all run tasks - used for planning next run,
     *                <li>current time - used in {@link #startTaskLoop(ProblemArr)} (start after
     *                <tt>TaskRunner</tt> was stopped) and in {@link #disableTask(IELoopTask)}
     *                </ul>
     * @return If any task exists whose timeNextRun has expired returns to minimum which is
     * {@link Config#DELAY_INSTANT_RUN_ONCE}.
     * <br>Otherwise returns difference between closest active {@link LoopTask#getTimeNextRun()}
     * and <tt>now()</tt>.
     */
    private long getMinIntervalOfActiveTasks(long timeNow) {
        long minInterval = Long.MAX_VALUE;
        long timeLeft;

        // TODO test-cleanup: remove log after tests
//        logTaskRunner(TAG, getMyId() + " => getMinIntervalOfActiveTasks: timeNow: " + timeNow % 10000);

        for (LoopTask task : tasks) {

            if (!task.isActive())
                continue;

            // TODO test-cleanup: remove log after tests
//            logTaskRunner(TAG, "\t(task.getInterval(): " + task.getInterval() + ", minInterval: " + minInterval + ", task.id: " + task.id + ")");
            if (task.getInterval() < minInterval)
                minInterval = task.getInterval();

            timeLeft = timeToNextRun(task, timeNow);
            // TODO test-cleanup: remove log after tests
//            logTaskRunner(TAG, "\t\t(timeLeft: " + timeLeft + ", minInterval: " + minInterval + ", task.id: " + task.id + ")");
            if (timeLeft < minInterval)
                minInterval = timeLeft;
        }

        return minInterval;
    }

    /**
     * Returned time must be doable for <tt>{@link TaskRunnerEngine}</tt> so in case it is less
     * than zero or less than assumed shortest possible interval - we return the shortest possible
     * one.
     * <br>One of the reasons: {@link TaskRunnerEngine} can use {@link java.util.Timer} which will
     * run repeatable {@link java.util.TimerTask}s with some <tt>interval</tt> in ms. <tt>Time</tt>
     * returned here will be passed as <tt>interval</tt> to the <tt>Timer</tt>. If the <tt>interval</tt>
     * is 0 the <tt>Timer</tt> will crash.
     *
     * @param task    <tt>LoopTask</tt> being checked
     * @param timeNow current time of this adjust interval call
     * @return interval for <tt>TaskRunnerEngine</tt>
     */
    private long timeToNextRun(@NotNull LoopTask task, long timeNow) {
        // TODO test-cleanup: remove log after tests
        logTaskRunner(TAG, "\t=> timeNow: " + timeNow % 10000 + ", timeNextRun: " + task.getTimeNextRun() % 10000 + ", task: " + task.id);

        return Math.max(
                task.getTimeNextRun() - timeNow,
                engine.getDelayInstant());
    }


    /**
     * ENABLE / DISABLE TASKS
     */
    // =============================================================================================

    /**
     * Default <tt>{@link TaskEnableParams}</tt> if <tt>params = null</tt> is passed here:
     * <ul>
     * <li><tt></tt>runOnStart = false</li>
     * <li><tt>nReps = null</tt></li>
     * <li><tt>taskRestart = false</tt></li>
     * </ul>
     * <br><br>
     * See also:<ul>
     *     <li>{@link TaskEnableParams#runOnStart}</li>
     *     <li>{@link TaskEnableParams#nReps}</li>
     *     <li>{@link TaskEnableParams#taskRestart}</li>
     * </ul>
     *
     * @param id     <tt>{@link LoopTask}</tt> id
     * @param params <tt>{@link TaskEnableParams}</tt> enable params
     */
    private synchronized void enableTask(@NotNull IELoopTask id, @Nullable TaskEnableParams params) {
        // TODO test-cleanup: remove log after tests
        logTaskRunner(TAG, getMyId() + " => TaskRunner enableTask()  time " + getTimeMsNs() + " , task: " + id);

        // default params in the absence of specified ones
        if (params == null)
            params = new TaskEnableParams();

        LoopTask task = getTask(id);
        if (task.isActive() && engine.isRunning() && !params.taskRestart)
            return;

        task.setActive(true);
        if (task.hasNReps()) task.setNReps(params.nReps);
        long timeNow = timeMillisNow();

        if (params.runOnStart)
            runTaskInstantly(task, timeNow);
        else
            task.setTimeNextRun(timeNow + task.getInterval());

        if (task.isActive())
            adjustEngineSpeedIfShould(false, null, timeNow);
    }

//    // TODO 9: test it
//    public void instantRunPermanentTask(@NotNull IELoopTask id) {
//        if (!(getTask(id) instanceof LoopTaskPermanent))
//            throw MException.get(EProdException.FORBIDDEN_TASK_TYPE_FOR_INSTANT_PERMANENT, TAG);
//        enableTask(id, new TaskEnableParams(true, null, true));
//    }

    // TODO 9: test it
    public void restartPermanentTask(@NotNull IELoopTask id) {
//    public void restartPermanentTask(@NotNull IELoopTask id, long interval) {
        if (!(getTask(id) instanceof LoopTaskPermanent))
            throw MException.get(EProdException.FORBIDDEN_TASK_TYPE_FOR_INSTANT_PERMANENT, TAG);
//        getTask(id).setInterval(interval);
        enableTask(id, new TaskEnableParams(true, null, true));
    }

    // TODO 9: test it
    public final void enableTaskRepsLimited(@NotNull IELoopTask id, boolean runOnStart, @NotNull Integer nReps, boolean taskRestart) {
        if (!(getTask(id) instanceof LoopTaskRepsLimited))
            throw MException.get(EProdException.FORBIDDEN_TASK_TYPE_FOR_ENABLE_LIMITED, TAG);
        enableTask(id, new TaskEnableParams(runOnStart, nReps, taskRestart));
    }

    // TODO 9: test it
    public final void enableTaskRepsUnlimited(@NotNull IELoopTask id, boolean runOnStart, boolean taskRestart) {
        if (!(getTask(id) instanceof LoopTaskRepsUnlimited))
            throw MException.get(EProdException.FORBIDDEN_TASK_TYPE_FOR_ENABLE_UNLIMITED, TAG);
        enableTask(id, new TaskEnableParams(runOnStart, null, taskRestart));
    }

    // TODO 9: test it
    // "final" prevents it from Mockito.doNothing()
    // Yet PowerMock cannot be used in Android tests because of missing dependencies in JavaBeans
    // used by Google in Android
    public /*final*/ void enableTaskSingleRun(@NotNull IELoopTask id, boolean runOnStart, boolean taskRestart) {
        if (!(getTask(id) instanceof LoopTaskSingleRun))
            throw MException.get(EProdException.FORBIDDEN_TASK_TYPE_FOR_ENABLE_SINGLERUN, TAG);
        enableTask(id, new TaskEnableParams(runOnStart, 1, taskRestart));
    }

    /**
     * Only use from outside {@link TaskRunner#runAllTasks()} - intended for other objects to
     * control task active state.
     * <br><br>If some task in <tt>runAllTasks</tt> needs to disable another task then get the task
     * with {@link TaskRunner#getTask(IELoopTask)} and call its {@link LoopTask#setActive(boolean)}
     * - to avoid calling twice  {@link TaskRunner#adjustEngineSpeedIfShould(boolean, ProblemArr, Long)}.
     * <br>(Otherwise it will be called both in <tt>disableTask()</tt> and at the end of
     * {@link TaskRunner#runAllTasks(Object)} immediately one by one)
     *
     * @param id
     */
    public /*final*/ synchronized void disableTask(@NotNull IELoopTask... taskIds) {

//        if (!getTask(id).isActive())
//            return;

        boolean doAdjust = false;

        for (IELoopTask id : taskIds)
            if (getTask(id).isActive()) {
                // TODO test-cleanup: remove log after tests
                logTaskRunner(TAG, getMyId() + " => TaskRunner disableTask()  time " + getTimeMsNs() + " , task: " + id);
                doAdjust = true;
                getTask(id).setActive(false);
            }

        if (doAdjust && engine.isRunning())
            adjustEngineSpeedIfShould(false, null, timeMillisNow());
    }


    /**
     * TASK-RUNNER'S INPUT TYPE
     */
    // =============================================================================================
    private void setInput(T input) {
        checkInputValid(input);
        this.input = input;
    }

    private void checkInputValid(@Nullable T input) {
        if (isVoidInputType) {
            if (input == null)
                return;
        } else {
            if (isInputNullable || input != null)
                return;
        }

        // Exception
        String inputClass = (input == null) ? "Void" : input.getClass().getSimpleName();
        throw MException.get(EProdException.BAD_INPUT_FOR_TASK_RUNNER,
                "Implementation.class: " + this.getClass().getSimpleName() +
                        ", input required: " + getInputClassName() + " => received: " + inputClass,
                TAG);
    }

    private void setIsVoidInputType() {
        Class<T> type = getParameterClass();
        isVoidInputType = type.equals(Void.class);
    }

    private String getInputClassName() {
        return getParameterClass().getSimpleName();
    }

    /**
     * Only protected for test implementation
     */
    protected Class<T> getParameterClass() {
        return (Class<T>)
                ((ParameterizedType) getClass().getGenericSuperclass())
                        .getActualTypeArguments()[0];
    }


    /**
     * INTERNAL TOOLS
     */
    // =============================================================================================

    /**
     * Use this method in {@link TaskRunner#createTasks()} to retrieve the one
     * {@link ILoopTaskSuccessChecker} which has to be set as {@link LoopTask#nextRunSetter} in given
     * <tt>LoopTask</tt>
     * <br><br>We cannot pass ready objects to <tt>createTasks</tt> since <tt>TaskRunner</tt> is generic
     * and concrete objects will only be set in its implementations in any number and type as needed
     * by them. Hence we only set <tt>runSetterClass</tt> for the implementation to look it up in
     * its array of runSetters passed to constructor.
     *
     * @param runSetterClass class of the <tt>ILoopTaskSuccessChecker</tt> we want to get from the array
     * @return one <tt>ILoopTaskSuccessChecker</tt>
     */
    @Nullable
    private ILoopTaskSuccessChecker findRunSetter(@Nullable Class<? extends ILoopTaskSuccessChecker> runSetterClass) {

        if (runSetterClass == null)
            return null;

        for (ILoopTaskSuccessChecker runSetter : runSettersList)
            if (runSetterClass.isAssignableFrom(runSetter.getClass()))
                return runSetter;

        throw MException.get(EProdException.RUN_SETTER_NOT_FOUND, " runSetterClass: " + runSetterClass.getSimpleName(), TAG);
    }

    // TODO 9: android test tasks' params at creation and then at app-kill -> recreation
    protected final void restoreTaskParamsFromStorage() {
        for (LoopTask task : tasks)
            task.readParams();
    }

    protected LoopTask getTask(@NotNull IELoopTask id) {
        for (LoopTask task : tasks)
            if (task.id.equals(id))
                return task;

        throw MException.get(EProdException.LOOP_TASK_NOT_FOUND, "id: " + id.name(), TAG);
    }

    /**
     * Private clock of the task-runner - unifies time reads for all its purposes.
     */
    protected final long timeMillisNow() {
        return utilsTime.nowMillis(); // timeNowMillis();
    }

    protected final long timeSecondsNow() {
        return utilsTime.currentTimestamp(); // timeNowMillis();
    }

//    // source:
//    //https://www.javacodegeeks.com/2013/12/advanced-java-generics-retreiving-generic-type-arguments.html
//    private Class<?> findSuperClassParameterType(Object instance, Class<?> classOfInterest, int parameterIndex) {
//        Class<?> subClass = instance.getClass();
//        while (subClass != classOfInterest) {
//            // instance.getClass() is no subclass of classOfInterest or instance is a direct instance of classOfInterest
//            subClass = subClass.getSuperclass();
//            if (subClass == null) throw new IllegalArgumentException();
//        }
//        ParameterizedType parameterizedType = (ParameterizedType) subClass.getGenericSuperclass();
//        assert parameterizedType != null;
//        return (Class<?>) parameterizedType.getActualTypeArguments()[parameterIndex];
//    }
}
