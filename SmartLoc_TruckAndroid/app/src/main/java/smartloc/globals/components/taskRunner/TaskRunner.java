package smartloc.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.features.tracking.controller.LocTracker;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.configuration.Config;
import smartloc.globals.utils.UtilsTime;
import smartloc.info.infoForPhoneUser.controller.Info;
import smartloc.info.infoForPhoneUser.controller.problems.Problems;
import smartloc.main.model.AppState;

import static smartloc.test_helpers.TestUtils.getTimeMs;
import static smartloc.test_helpers.TestUtils.getTimeMsNs;
import static smartloc.test_helpers.TestUtils.getTimeNs;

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
 * After each run of <tt>runAllTasks()</tt> - and after each {@link TaskRunner#enableTask(Enum, TaskEnableParams)},
 * or {@link TaskRunner#disableTask(Enum)} - <tt>loopInterval</tt> is adjusted in
 * {@link TaskRunner#adjustEngineSpeedIfShould(boolean, ProblemArr, Long)}. If any task is due at this moment
 * then the {@link TaskRunnerEngine} is restarted immediately with just mimimum delay of
 * {@link Config#DELAY_INSTANT_RUN_ONCE}, and then immediately adjusted again to one of the following two:
 * either {@link LoopTask#getTimeNextRun()} less <tt>System.currentTimeInMillis()</tt> or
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
 *     checks if the task is due now. This is done in {@link TaskRunner#isDue(LoopTask, long)}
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
 * <br>(Here are some basic variations. Combining start loop, stop loop, enable task, disable task -
 * result in more variations but all governed by the same rules.)
 * <br>(See also scearios in <tt>..test.java.smartloc.globals.components.taskRunner.functionalityTests</tt> and <tt>....methodTests</tt>)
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
 * <br> engine_____  ---\-----------\--\--\--\--\--\--\-
 * <br> interval__4  ---\-----------\--------2--------2-
 * <br> interval__2  -------------0-2--\--\--\--\--\--\-
 * <br>
 * <br> engine_____  ---\-----------\-S--\--\--\--\--\--
 * <br> interval: 4  ---\-----------\----------2--------
 * <br> interval: 1  -----------------1--\--\--\--\--\--
 * <br>
 * <br> engine_____  --\--\--\--\--\--\--\--\--\--\--\--
 * <br> interval: 4  -------0---------2--------2--------
 * <br> interval: 1  --\--\--\--\--\--\--\--\--\--\--\--
 * <br>
 * <br>
 * <br> WITH RUN-ON-START
 * <br> engine_____  ---\---------T-i--\--\--\--\--\--\-
 * <br> interval: 4  ---\-----------\--------2--------2-
 * <br> interval: 1  -------------1-2--\--\--\--\--\--\-
 * <br>
 * <br> engine_____  ---\-----------\-S--\--\--\--\--\--
 * <br> interval: 4  ---\-----------\----------2--------
 * <br> interval: 1  -----------------1--\--\--\--\--\--
 * <br>
 * <br> engine_____  --\--\-S--\--\--\--\--\--\--\--\--\
 * <br> interval: 4  -------1--------2--------2--------2
 * <br> interval: 1  --\--\-2--\--\--\--\--\--\--\--\--\
 * </code>
 * <br><br>
 *
 * @param <T> type of argument passed in {@link TaskRunner#runAllTasks(Object)}
 */
public abstract class TaskRunner<T> {

    public String getMyId() {
        return "TaskRunner @" + idTime;
    }

    final long idTime = getTimeNs(6);

    private final String TAG = getClass().getSimpleName();

    protected Config config;
    private final UtilsTime utilsTime;
    private final TaskRunnerEngine<T> engine;
    private final StorageBase storage;

    private boolean isVoidInputType;
    protected boolean isInputNullable;

    protected final ArrayList<LoopTask> tasks = new ArrayList<>();
    protected long loopInterval;
    protected long loopNextTime;


    /**
     * Special task which will trigger immediate call to <tt>runAllTasks</tt> when some other task
     * gets enabled and has <tt>runOnStart=true</tt> but both the task's <tt>interval</tt> and
     * TaskRunner's current <tt>loopInterval</tt> are long so they do not guarantee immediate run.
     * <br><br>This special task <tt>Enum</tt> is <tt>private</tt> on purpose - it is only enabled
     * and disabled by internal calls from within <tt>TaskRunner</tt>.
     */
    private enum EBaseTask {INSTANT_RUN_ONCE}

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
     * Here all <tt>{@link LoopTask}s</tt> must be created.
     */
    protected abstract void createTasks();


    /**
     * If given implementation of <tt>TaskRunner</tt> can only run its <tt>{@link TaskRunnerEngine}</tt>
     * when some conditions are satisfieed (like e.g. <tt>{@link LocTracker}</tt>) then
     * <tt>checkProblems()</tt> must:
     * <ul>
     *     <li>call <tt>{@link AppState}</tt> to get list of current <tt>{@link Problems}</tt> associated
     *     with this <tt>TaskRunner</tt> implementation preventing its engine from running,</li>
     *      <li>if problems were found - call associated method in <tt>{@link Info}</tt>
     *      asking the user to fix the problems,</li>
     *      <li>if no problems were found - call associated method in <tt>{@link Info}</tt> to
     *      remove any information about problems currently being shown to the user.</li>
     * </ul>
     *
     * @return <tt>ArrayList</tt>  containg  <tt>Problems</tt> that block this <tt>TaskRunner</tt>'s
     * <tt>{@link TaskRunnerEngine}</tt>.
     */
    protected abstract ProblemArr checkProblems();


    // CONSTRUCTOR, INIT
    // ==============================================================================================
    public TaskRunner(
            @NotNull Config config,
            @NotNull StorageBase storage,
            @NotNull UtilsTime utilsTime,
            @NotNull TaskRunnerEngine<T> engine) {

        this.config = config;
        this.utilsTime = utilsTime;
        this.engine = engine;
        this.storage = storage;

        setIsVoidInputType();
        engine.setListener(this);

        createTasks();
        restoreTaskParamsFromStorage();
    }


    // RUN, STOP
    // ==============================================================================================

    /**
     * 1. calculates loopoInterval and <br>
     * 2. starts TaskRunnerEngine with this loopInterval.
     * <br><br>
     * See also: {@link TaskRunner#getMinIntervalOfActiveTasks}
     *
     * @param problems {@link ProblemArr} of problems preventing this <tt>TaskRunner</tt> from running
     */
    public void startTaskLoop(ProblemArr problems) {
        adjustEngineSpeedIfShould(true, problems, timeMillisNow());
    }

    public void stopTaskLoop() {
        // TODO test-cleanup: remove log after tests
        System.out.println("++ TaskRunner stopTaskLoop() time; " + getTimeMsNs() + " ++");
        engine.stopLoop();
    }


    // CREATE, DELETE, ENABLE, DISABLE TASKS
    // ==============================================================================================
    protected void addNewTask(
            @NotNull Enum<?> id,
            long interval,
            boolean active,
            boolean permanent,
            @Nullable Integer nReps,
            @Nullable ILoopTaskSuccessChecker nextRunSetter,
            @NotNull Runnable callback) {

        if (permanent && !active)
            throw MException.get(EProdException.FORBIDDEN_DISABLE_PERMANENT_TASK, "(task: " + id + ")", TAG);

        if (permanent && nReps != null)
            throw MException.get(EProdException.FORBIDDEN_NREPS_PERMANENT_TASK, "(task: " + id + ")", TAG);

        if (interval < config.DELAY_INSTANT_RUN_ONCE)
            throw MException.get(EProdException.BAD_TASK_INTERVAL_TOO_SHORT, "(task: " + id + ")", TAG);

        tasks.add(new LoopTask(
                storage, id, permanent, nextRunSetter, callback,
                active, interval, 0, nReps));
    }


    /**
     * RUN TASKS
     */
    // ==============================================================================================
    public void runAllTasks(T input) {
        setInput(input);

        // TODO test-cleanup: remove log after tests
        System.out.println("*** TaskRuner.runAllTasks() ==> time: " + getTimeMsNs() + " ****************");

        long timeNow = timeMillisNow();

        ArrayList<LoopTask> tasksReadyToRun = getRunList(timeNow);

        // time has changed, but for now we plan with old interval
        loopNextTime = timeNow + loopInterval;

        // TODO test-cleanup: remove log after tests
        System.out.println("\t----- running -> time: " + getTimeMsNs() + " -----------------");
        for (LoopTask loopTask : tasksReadyToRun)
            loopTask.callback.run();

        setAllTasksNrepsIntervalTime(tasksReadyToRun, timeNow);

        adjustEngineSpeedIfShould(false, null, timeNow);
    }

    /**
     * Collects only tasks that should run now.
     * <br>
     * Sets each <tt>task.getTimeNextRun()</tt> by adding <tt>task.getInterval()</tt> to <tt>timeNow</tt>
     *
     * @param timeNow time when {@link TaskRunner#runAllTasks(Object)} started. This time-point is passed
     *                along to {@link TaskRunner#isDue(LoopTask, long)} where it is used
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
     * @return <tt>ArrayList</tt> of {@link LoopTask}s that should run now
     */
    protected ArrayList<LoopTask> getRunList(long timeNow) {
        ArrayList<LoopTask> runList = new ArrayList<>();

        synchronized (this) {
            // TODO test-cleanup: remove log after tests
            System.out.println("  === TaskRuner.getRunList() ==> time: " + getTimeMs() + " =================");

            for (LoopTask task : tasks)
                if (task.isActive() && isDue(task, timeNow))
                    runList.add(task);
        }
        return runList;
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
    private boolean isDue(@NotNull LoopTask task, long timeNow) {
        // TODO test-cleanup: remove log after tests
        System.out.println("isDue(): timeNow: " + timeNow % 100000 + ", task.timeNextRun: " + task.getTimeNextRun() % 100000 + ", task: " + task.id);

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
    public void runTask(@NotNull Enum<?> id, @Nullable T input) {
        setInput(input);
        getTask(id).callback.run();
    }

    private void runTaskInstantly(@NotNull LoopTask task, long timeNow) {
        if (isVoidInputType) {
            runTask(task.id, null);
            setTaskNrepsIntervalTime(task, timeNow);
//            setTimeNextRun(task, timeMillisNow() + task.getInterval());
        } else {
            // DO NOT run input-dependent task DIRECTLY - instead make it late - that will restart
            // TaskRunnerEngine which must first yield input for the task before running it.
            task.setTimeNextRun(-1);
        }
    }

//    /**
//     * This callback will always only run once since its only action is to set itself inactive.
//     * <br><br>Its purpose is to force <tt>InputadjustEngineSpeedIfShould</tt> to set <tt>TaskRunner's interval</tt>
//     * to minimum in <tt>enableTask</tt>, and thus make it <tt>runAllTasks</tt> immediately.
//     * <br><br>
//     * This is necessary when some other <tt>{@link LoopTask}</tt> gets enabled and has
//     * <tt>runOnStart=true</tt> but its <tt>interval</tt> and current <tt>TaskRunner's interval</tt>
//     * are both long so they do not guarantee immediate run.
//     */
//    // TODO make sure this is necessary - any due task at app-start will trigger adjustEngineSpeed
//    //  to Config.DELAY_INSTANT_RUN_TASK without EbaseTask.INSTANT_RUN_ONCE involvement
//    private void runAllOnStart() {
//        activateInstantRun(false);
//    }

    /**
     * Its sole purpose is to make <tt>TaskRunner</tt> immediately run all its {@link LoopTask}s  once.
     *
     * @param active <ul>
     *               <li><tt>true</tt> will shorten <tt>TaskRunner.loopInterval</tt> to nearly zero and restart it,
     *               <li><tt>false</tt> will deactivate <tt>EBaseTask.INSTANT_RUN_ONCE</tt> until next time
     *               it is called to make <tt>TaskRunner</tt> run all its {@link LoopTask}s immediately.
     *               <br>Task deactivation will make <tt>TaskRunner.loopInterval</tt> grow to equal
     *               shortest of its {@link LoopTask#getInterval()}s, that are active and have nReps <tt>null</tt>
     *               or non-zero.
     *               </ul>
     */
    // TODO make sure this is necessary - any due task at app-start will trigger adjustEngineSpeed
    //  to Config.DELAY_INSTANT_RUN_TASK without EbaseTask.INSTANT_RUN_ONCE involvement
    private void activateInstantRun(boolean active) {
        if (active)
            enableTask(EBaseTask.INSTANT_RUN_ONCE, null);
        else
            disableTask(EBaseTask.INSTANT_RUN_ONCE);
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

    private void setSuccessDependantTask(LoopTask task, long timeNow) {
        final boolean isTaskSuccess = task.nextRunSetter.hasSuccess(task.id);
        final boolean isSuccessInterval = task.getInterval() == task.successInterval;

        // TODO test-cleanup: remove log after test
//        System.out.println("\t^^ setSuccessDependantTask 0: interval: " + task.getInterval() + ", successInterval: " + task.successInterval + ", task: " + task.id);
//        System.out.println("\t^^ setSuccessDependantTask 1: isTaskSuccess: " + isTaskSuccess + ", isSuccessInterval: " + isSuccessInterval + ", task: " + task.id);

        if (task.getNReps() != null)
            if (isTaskSuccess)
                setNRepsDependantTask(task);

        // TODO test-cleanup: remove log after test
//        if (!task.isActive()) System.out.println("\t^^ setSuccessDependantTask 2: task got DISABLED, task: " + task.id);

        if (!task.isActive())
            return;

        if (isTaskSuccess && !isSuccessInterval) {
            task.setInterval(task.successInterval);
            // TODO test-cleanup: remove log after test
//            System.out.println("\t^^ setSuccessDependantTask 3: task gets its SUCCESS_INTERVAL, task: " + task.id);

        } else if (!isTaskSuccess && isSuccessInterval) {
            getTask(task.id).setInterval(config.INTERVAL_BASE);
            // TODO test-cleanup: remove log after test
//            System.out.println("\t^^ setSuccessDependantTask 4: task gets INTERVAL_BASE interval: " + config.INTERVAL_BASE + " , task: " + task.id);
        }
    }

    private void setNRepsDependantTask(@NotNull LoopTask task) {
        assert task.getNReps() != null;
        task.setNReps(task.getNReps() - 1);
        task.setActive(task.getNReps() > 0);

        // TODO test-cleanup: remove log after test
        System.out.println("\t @@ " + task.id + " nReps: " + task.getNReps());
    }


    /**
     * ADJUST ENGINE
     */
    // ==============================================================================================
    protected synchronized void adjustEngineSpeedIfShould(boolean engineRestart, @Nullable ProblemArr problems, @NotNull Long timeNow) {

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
        System.out.println(getMyId() + " => adjustEngineSpeedIfShould().minInterval: " + minInterval + ", loopInterval before/after: " + intervalBefore + "/" + loopInterval);

        if (problems == null)
            problems = checkProblems();

        // TODO test-cleanup: remove log after test
        System.out.println(getMyId() + " => adjustEngineSpeedIfShould().restartLoop() time: " + getTimeMs() + ", interval: " + minInterval + ", engineRestart: " + engineRestart);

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
     *                <tt>TaskRunner</tt> was stopped) and in {@link #disableTask(Enum)}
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
//        System.out.println(getMyId() + " => getMinIntervalOfActiveTasks: timeNow: " + timeNow % 10000);

        for (LoopTask task : tasks) {

            if (!task.isActive())
                continue;

            // TODO test-cleanup: remove log after tests
//            System.out.println("\t(task.getInterval(): " + task.getInterval() + ", minInterval: " + minInterval + ", task.id: " + task.id + ")");
            if (task.getInterval() < minInterval)
                minInterval = task.getInterval();

            timeLeft = timeToNextRun(task, timeNow);
            // TODO test-cleanup: remove log after tests
//            System.out.println("\t\t(timeLeft: " + timeLeft + ", minInterval: " + minInterval + ", task.id: " + task.id + ")");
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
        System.out.println("\t=> timeToNextRun: timeNow: " + timeNow % 10000 + ", task.getTimeNextRun(): " + task.getTimeNextRun() % 10000 + ", task: " + task.id);

        return Math.max(
                task.getTimeNextRun() - timeNow,
                config.DELAY_INSTANT_RUN_ONCE);
    }


    /** ENABLE / DISABLE TASKS */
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
    public synchronized void enableTask(@NotNull Enum<?> id, @Nullable TaskEnableParams params) {
        // TODO test-cleanup: remove log after tests
        System.out.println(getMyId() + " => TaskRunner enableTask()  time " + getTimeMsNs() + " , task: " + id);

        if (params == null)
            params = new TaskEnableParams();

        LoopTask task = getTask(id);
        if (task.isActive() && engine.isRunning() && !params.taskRestart)
            return;

        task.setActive(true);
        task.setNReps(params.nReps);
        long timeNow = timeMillisNow();

        if (params.runOnStart)
            runTaskInstantly(task, timeNow);
        else
            task.setTimeNextRun(timeNow + task.getInterval());

        adjustEngineSpeedIfShould(false, null, timeNow);
    }

    public synchronized void disableTask(@NotNull Enum<?> id) {
        // TODO test-cleanup: remove log after tests
        System.out.println(getMyId() + " => TaskRunner disableTask()  time " + getTimeMsNs() + " , task: " + id);

        getTask(id).setActive(false);
        adjustEngineSpeedIfShould(false, null, timeMillisNow());
    }
//
//
//    /**
//     * SET SINGLE TASK FOR NEXT RUN AND STORE ITS STATE IN STORAGE
//     */
//    // =============================================================================================
//    private void setActive(@NotNull LoopTask task, boolean active) {
//        if (task.permanent && !active)
//            throw MException.get(EProdException.FORBIDDEN_DISABLE_PERMANENT_TASK, TAG);
//
//        if (task.permanent)
//            return;
//
//        task.storeActive(active);
////        storeActive(task, active);
//        task.setActive(active)
//    }
//
//    private void setNReps(@NotNull LoopTask task, @Nullable Integer nReps) {
//        if (task.getNReps() == null && nReps != null)
//            throw MException.get(EProdException.LOOP_TASK_NREPS_NULL, TAG);
//
//        if (task.permanent && nReps != null)
//            throw MException.get(EProdException.FORBIDDEN_NREPS_PERMANENT_TASK, "(task: " + task.id + ")", TAG);
//
//        task.storeNreps(nReps);
////        storeNreps(task, nReps);
//        task.getNReps() = nReps;
//    }
//
//    protected void setInterval(@NotNull Enum<?> id, long interval) {
//        getTask(id).storeInterval( interval);
//        getTask(id).interval = interval;
//    }
//
//    // TODO make nextTimeRun independent of TimeZone
//    private void setTimeNextRun(LoopTask task, long timeNextRun) {
//        // TODO uncomment this if long-interval tasks are to run approx at time calculated with full
//        //  interval. Otherwise, when loopInterval is shorter, they will always be called one
//        //  loopInerval earlier - since they will be called once they fall into interval-window, and
//        //  since every runAllTasks() takes a chunk of time, when their time comes close their
//        //  timeNextRun is always earlier than the TaskRunnerEngine n-th tick from their last run
//        //  calculated as number the task's interval divided by loopIntervals.
//        //  BEWARE: this will break many tests, since scenarios calculated there will change (long-interval
//        //  tasks will be called later than now).
////        timeNextRun +=  task.getInterval() * config.TASK_INTERVAL_MAX_EXTENSION;
//
//        // TODO store also those - to guarantee rhythmical action regardless of Android killing
//        //  the app, and the app getting badk up immediately
//        //  - timeNextRun for ALL tasks
//        //  - interval for nextRunSetter tasks
//        //  - nReps
////        if (task.storeTime) storeTime(task, timeNextRun);
//        task.storeTime(timeNextRun);
//        task.getTimeNextRun() = timeNextRun;
//    }


    /**
     * SAVE / READ TASK STATE IN STORAGE
     */
    // =============================================================================================
//    private void storeActive(@NotNull LoopTask task, boolean active) {
//        storage.commitBool(makeStorageId_active(task), active);
//    }
//
//    private boolean readTaskActive(@NotNull LoopTask task) {
//        return storage.readBool(makeStorageId_active(task));
//    }
//
//    private void storeInterval(@NotNull LoopTask task, long interval) {
//        storage.commitLong(makeStorageId_interval(task), interval);
//    }
//
//    private long readTaskInterval(@NotNull LoopTask task) {
//        return storage.readLong(makeStorageId_interval(task));
//    }
//
//    private void storeTime(@NotNull LoopTask task, long timeNextRun) {
//        storage.commitLong(makeStorageId_timeNext(task), timeNextRun);
//    }
//
//    private long readTaskTime(@NotNull LoopTask task) {
//        return storage.readLong(makeStorageId_timeNext(task));
//    }
//
//    private void storeNreps(@NotNull LoopTask task, @Nullable Integer nReps) {
//        if (nReps == null) nReps = -1;
//        storage.commitInt(makeStorageId_nReps(task), nReps);
//    }
//
//    @Nullable
//    private Integer readTaskNreps(@NotNull LoopTask task) {
//        int nReps = storage.readInt(makeStorageId_nReps(task));
//        return nReps == -1 ? null : nReps;
//    }
//
    private boolean readFirstCreation() {
        return storage.readBool(makeStorageId_firstAppCreation(), true);
    }

    private void storeFistCreation() {
        storage.commitBool(makeStorageId_firstAppCreation(), true);
    }

    // ---------------------------------------------------------------------------------------------
    public static String makeStorageId_active(@NotNull LoopTask task) {
        return task.id.name() + "_active";
    }

    public static String makeStorageId_interval(@NotNull LoopTask task) {
        return task.id.name() + "_interval";
    }

    public static String makeStorageId_timeNext(@NotNull LoopTask task) {
        return task.id.name() + "_timeNextRun";
    }

    public static String makeStorageId_nReps(@NotNull LoopTask task) {
        return task.id.name() + "_nReps";
    }

    public String makeStorageId_firstAppCreation() {
        return getClass().getSimpleName() + "_recreation";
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
        if ((isVoidInputType || isInputNullable) == (input == null))
            return;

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

    private Class<T> getParameterClass() {
        return (Class<T>)
                ((ParameterizedType) getClass().getGenericSuperclass())
                        .getActualTypeArguments()[0];
    }


    /**
     * INTERNAL TOOLS
     */
    // =============================================================================================
    private void restoreTaskParamsFromStorage() {
        if (!readFirstCreation()) {
            for (LoopTask task : tasks) {
                task.readParams();

//            for (LoopTask task : tasks) {
//                task.setActive(readTaskActive(task))
//                task.getInterval() = readTaskInterval(task);
//                task.getTimeNextRun() = readTaskTime(task);
//                task.getNReps() = readTaskNreps(task);
//            }
                storeFistCreation();
            }
        }
    }

    protected LoopTask getTask(@NotNull Enum<?> id) {
        for (LoopTask task : tasks)
            if (task.id.equals(id))
                return task;

        throw MException.get(EProdException.LOOP_TASK_NOT_FOUND, "id: " + id.name(), TAG);
    }

    /**
     * Private clock of the task-runner - unifies time reads for all its purposes.
     */
    protected long timeMillisNow() {
        return utilsTime.nowMillis(); // timeNowMillis();
    }

//    private void throwIfRepsLessZero(@NotNull LoopTask task) {
//        assert task.getNReps() != null;
//        if (task.getNReps() < 0)
//            throw MException.get(EProdException.LOOP_TASK_NREPS_LESS_ZERO,
//                    "task: " + task.id.name() + ", nReps: " + task.getNReps().toString(), TAG);
//    }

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
