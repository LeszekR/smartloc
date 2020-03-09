package smartloc.truckPhone.globals.components.taskRunner;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import smartloc.truckPhone.exceptions.EProdException;
import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.info.infoForPhoneUser.controller.Info;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.Problems;
import smartloc.truckPhone.main.model.AppState;


// =================================================================================================
public abstract class TaskRunner<T> {

    private static final String TAG = "TaskRunner";
    private boolean isVoidInputType;

    private ArrayList<LoopTask> tasks = new ArrayList<>();
    private long loopInterval;

    protected Config config;
    private TaskRunnerEngine<T> engine;
    private StorageBase storage;
    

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
    // =============================================================================================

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
    // =============================================================================================
    // Do NOT inject dependencies here - DI will be done in implementing classes
    public TaskRunner(
            @NonNull Config config,
            @NonNull StorageBase storage,
            @NonNull TaskRunnerEngine<T> engine) {

        setIsVoidInputType();
        
        this.config = config;
        this.engine = engine;
        this.storage = storage;

        engine.setListener(this);

        // Special task which will trigger immediate call to runAllTasks when some other task gets
        // enabled and has runOnStart=true but both its interval and current TaskRunner's interval
        // are long so they do not guarantee immediate run.
        // This special task is private on purpose - it is only enabled and disabled by internal
        // calls from within TaskRunner.
        addNewTask(
                EBaseTask.INSTANT_RUN_ONCE,
                config.INTERVAL_INSTANT_RUN_ONCE,
                true, false,
                null,
                this::runAllOnStart);

        createTasks();
    }


    // RUN, STOP
    // =============================================================================================
    public void startTaskLoop(ProblemArr problems) {
        // this also starts TaskRunnerEngine
        adjustEngineSpeed_ifShould(true, problems);
    }

    // ---------------------------------------------------------------------------------------------
    public void stopTaskLoop() {
        engine.stopLoop();
    }


    // CREATE, DELETE, ENABLE, DISABLE TASKS
    // =============================================================================================
    protected void addNewTask(
            @NonNull Enum id,
            long interval,
            boolean active,
            boolean storeTime,
            @Nullable ILoopTaskSuccessChecker nextRunSetter,
            @NonNull Runnable callback) {

        long timeNextRun = storeTime ? readTaskTime(id) : -1;

        tasks.add(new LoopTask(
                id, interval,
                active, timeNextRun,
                null,
                storeTime, nextRunSetter,
                callback));
    }

    // ---------------------------------------------------------------------------------------------

    /**
     * Default <tt>{@link TaskEnableParams}</tt> if <tt>params = null</tt> is passed here:
     * <ul>
     * <li><tt></tt>runOnStart = false</li>
     * <li><tt>nReps = null</tt></li>
     * <li><tt>forceRestart = false</tt></li>
     * </ul>
     *
     * @param id     <tt>{@link LoopTask}</tt> id
     * @param params <tt>{@link TaskEnableParams}</tt> enable params
     */
    public synchronized void enableTask(@NonNull Enum id, @Nullable TaskEnableParams params) {
        if (params == null)
            params = new TaskEnableParams();


        LoopTask task = getTask(id);

        if (task.active && !params.forceRestart)
            return;

        task.active = true;
        setNReps(task, params);

        if (params.runOnStart)
            instantRunTask(task);
        else
            setTaskTime(task, timeMillisNow() + task.interval);

        adjustEngineSpeed_ifShould(false, null);
    }

    // ---------------------------------------------------------------------------------------------
    private void setNReps(@NonNull LoopTask task, @NonNull TaskEnableParams params) {
        if (task.nReps == null && params.nReps != null)
            throw MException.get(EProdException.LOOP_TASK_NREPS_NULL, TAG);
        task.nReps = params.nReps;
    }

    // ---------------------------------------------------------------------------------------------
    private void instantRunTask(@NonNull LoopTask task) {
        if (isVoidInputType) {
            runTask(task.id, null);
            setTaskTime(task, timeMillisNow() + task.interval);
        } else {
            activateInstantRun(true);
            setTaskTime(task, -1);
        }
    }

    // ---------------------------------------------------------------------------------------------
    private void activateInstantRun(boolean active) {
        setTaskActive(EBaseTask.INSTANT_RUN_ONCE, active);
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void disableTask(@NonNull Enum id) {
        getTask(id).active = false;
        adjustEngineSpeed_ifShould(false, null);
    }

    // ---------------------------------------------------------------------------------------------
    protected void setTaskInterval(@NonNull Enum id, long interval) {
        getTask(id).interval = interval;
    }

    // ---------------------------------------------------------------------------------------------
    private void setTaskActive(Enum id, boolean active) {
        getTask(id).active = active;
    }


    // RUN ONE TASK
    // =============================================================================================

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
    public void runTask(@NonNull Enum id, T input) {
        setInput(input);
        getTask(id).callback.run();
    }


    // RUN ALL TASKS
    // =============================================================================================
    public void runAllTasks(T input) {
        setInput(input);

        ArrayList<LoopTask> tasksReadyToRun = getRunList();

        for (LoopTask loopTask : tasksReadyToRun)
            loopTask.callback.run();

        adjustEngineSpeed_ifShould(false, null);
    }

    // ----------------------------------------------------------------------------------------------
    private ArrayList<LoopTask> getRunList() {

        ArrayList<LoopTask> runList = new ArrayList<>();

        long timeNow = timeMillisNow();

        synchronized (this) {
            for (LoopTask task : tasks) {

                if (!shouldRunTask(task, timeNow))
                    continue;

                if (task.nextRunSetter == null)
                    setTaskNextRun(task, timeNow);

                runList.add(task);
            }
        }
        return runList;
    }

    // ----------------------------------------------------------------------------------------------
    private boolean shouldRunTask(@NonNull LoopTask task, long timeNow) {
        if (!task.active)
            return false;

        if (notDueYet(task, timeNow))
            return false;

        if (taskRepsFinished(task))
            return false;

        return true;
    }

    // ---------------------------------------------------------------------------------------------

    /**
     * We compare <tt>task.timeNextRun</tt> shortened arbitrarily by
     * <tt>{@link Config#INTERVAL_MARGIN}</tt> ms to make sure that <tt>runAllTasks()</tt> runs the
     * task even when slightly imprecise time is returned by the OS (computer clock does not
     * guarantee full precision).
     *
     * @param task    <tt>LoopTask</tt> being checked if should run now
     * @param timeNow time of current call to <tt>runAllTasks()</tt>
     * @return
     */
    private boolean notDueYet(@NonNull LoopTask task, long timeNow) {
        return task.timeNextRun - config.INTERVAL_MARGIN > timeNow;
    }

    // ----------------------------------------------------------------------------------------------
    private boolean taskRepsFinished(@NonNull LoopTask task) {
        return task.nReps != null && task.nReps <= 0;
    }

    // ----------------------------------------------------------------------------------------------
    private void setTaskNextRun(@NonNull LoopTask task, long timeNow) {
        if (task.nReps != null) {
            task.nReps--;
            task.active = (task.nReps > 0);    // adjustEngineSpeed_ifShould() will be called after all tasks have run
            throwIfRepsLessZero(task);
        }
        if (task.active)
            setTaskTime(task, timeNow + task.interval);
    }


    // PRIVATE
    // =============================================================================================
    private LoopTask getTask(@NonNull Enum id) {
        for (LoopTask task : tasks)
            if (task.id.equals(id))
                return task;

        throw MException.get(EProdException.LOOP_TASK_NOT_FOUND, "id: " + id.name(), TAG);
    }

    // ---------------------------------------------------------------------------------------------
    private void adjustEngineSpeed_ifShould(boolean forceRestart, @Nullable ProblemArr problems) {
        setSuccessDependantTasks();

        long minInterval = getMinInterval(timeMillisNow());
        if (minInterval == loopInterval && !forceRestart)
            return;
        loopInterval = minInterval;

        if (problems == null)
            problems = checkProblems();

        engine.restartLoop(problems, minInterval);
    }

    // ---------------------------------------------------------------------------------------------
    private void setSuccessDependantTasks() {
        for (LoopTask task : tasks)
            if (task.nextRunSetter != null)
                setTaskActive(task.id, task.nextRunSetter.shouldRun(task.id));
    }

    // ---------------------------------------------------------------------------------------------
    private long getMinInterval(long timeNow) {
        long minInterval = Long.MAX_VALUE;

        for (LoopTask task : tasks) {

            if (!task.active)
                continue;
            if (taskRepsFinished(task))
                continue;

            if (task.interval < minInterval)
                minInterval = task.interval;

            long timeLeft = timeToNextRun(task, timeNow);
            if (timeLeft < minInterval)
                minInterval = timeLeft;
        }
        return minInterval;
    }

    // ---------------------------------------------------------------------------------------------

    /**
     * Returned time must be doable for <tt>{@link TaskRunnerEngine}</tt> so in case it is less
     * than zero or less than assumed shortest possible interval - we return the shortest possible
     * one.
     *
     * @param task    <tt>LoopTask</tt> being checked
     * @param timeNow current time of this adjust interval call
     * @return interval for <tt>TaskRunnerEngine</tt>
     */
    private long timeToNextRun(@NonNull LoopTask task, long timeNow) {
        return Math.max(
                task.timeNextRun - timeNow,
                config.INTERVAL_INSTANT_RUN_ONCE);
    }

    // ----------------------------------------------------------------------------------------------
    // TODO make nextTimeRun independent from TimeZone
    private void setTaskTime(LoopTask task, long timeNextRun) {
        task.timeNextRun = timeNextRun;
        if (task.storeTime) storeTaskTime(task, timeNextRun);
    }

    // ---------------------------------------------------------------------------------------------
    private void storeTaskTime(@NonNull LoopTask task, long timeNextRun) {
        storage.longCommit(getTaskStorageId(task.id), timeNextRun);
    }

    // ---------------------------------------------------------------------------------------------
    private long readTaskTime(@NonNull Enum id) {
        return storage.readLong(getTaskStorageId(id));
    }

    // ---------------------------------------------------------------------------------------------
    private static String getTaskStorageId(@NonNull Enum id) {
        return id.name() + "_timeNextRun";
    }

    // ---------------------------------------------------------------------------------------------
    private void setInput(T input) {
        checkInputValid(input);
        this.input = input;
    }

    // ---------------------------------------------------------------------------------------------
    private void checkInputValid(@Nullable T input) {
        if (isVoidInputType == (input == null))
            return;

        // Exception
        String inputClass = (input == null) ? "Void" : input.getClass().getSimpleName();
        throw MException.get(EProdException.BAD_INPUT_FOR_TASK_RUNNER,
                "Required input: " + this.input.getClass().getSimpleName() +
                        " => received input: " + inputClass,
                TAG);
    }

    // ----------------------------------------------------------------------------------------------

    /**
     * This callback will always only run once since its only action is to set itself inactive.
     * <br><br>Its purpose is to force <tt>adjustEngineSpeed_ifShould</tt> to set <tt>TaskRunner's interval</tt>
     * to minimum in <tt>enableTask</tt>, and thus make it <tt>runAllTasks</tt> immediately.
     * <br><br>
     * This is necessary when some other <tt>{@link LoopTask}</tt> gets enabled and has
     * <tt>runOnStart=true</tt> but its <tt>interval</tt> and current <tt>TaskRunner's interval</tt>
     * are both long so they do not guarantee immediate run.
     */
    private void runAllOnStart() {
        activateInstantRun(false);
    }

    // ---------------------------------------------------------------------------------------------
    private void setIsVoidInputType() {
        Class<T> type = 
                (Class<T>) ((ParameterizedType) getClass()
                .getGenericSuperclass())
                .getActualTypeArguments()[0];

        isVoidInputType = type.equals(Void.class);
    }

    // ---------------------------------------------------------------------------------------------
    private void throwIfRepsLessZero(@NonNull LoopTask task) {
        assert task.nReps != null;
        if (task.nReps < 0)
            throw MException.get(EProdException.LOOP_TASK_NREPS_LESS_ZERO,
                    "task: " + task.id.name() + ", nReps: " + task.nReps.toString(), TAG);
    }

    // ---------------------------------------------------------------------------------------------
    protected long timeMillisNow() {
        return System.currentTimeMillis();
    }


    // FOR TESTS ONLY
    // =============================================================================================
    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    public static void setTaskTimeNext(Enum id, StorageBase storage, long timeNext) {
        storage.longCommit(getTaskStorageId(id), timeNext);
    }

    // ---------------------------------------------------------------------------------------------
    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    public ArrayList<LoopTask> getTaskArr() {
        return tasks;
    }

    // ---------------------------------------------------------------------------------------------
    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    public LoopTask getOneTask(Enum id) {
        return getTask(id);
    }
}
