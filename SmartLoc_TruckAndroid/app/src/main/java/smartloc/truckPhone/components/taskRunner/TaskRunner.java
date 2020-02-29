package smartloc.truckPhone.components.taskRunner;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.components.problemList.ProblemArr;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.info.infoForPhoneUser.controller.Info;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.Problems;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.utils.Util;


// =================================================================================================
// TODO test the whole class after implementing as LocTaskRunner or / and MainLoop
public abstract class TaskRunner<T> implements TaskRunnerListener<T> {

    private static final String TAG = "TaskRunner";

    @Getter
    private ArrayList<LoopTask> tasks = new ArrayList<>();

    private int loopInterval;

    private TaskRunnerEngine<T> engine;
    private StorageBase storage;
    private Util util;

    private T input;


    // ABSTRACT
    // =============================================================================================

    /**
     * Here all <tt>{@link LoopTask}-s</tt> must be created.
     */
    protected abstract void createTasks();

    /**
     * Allows implementations to run their specific checks to establish which <tt>{@link LoopTask}s</tt>
     * are done and should be disabled - necessary to properly adjust <tt>interval</tt> if given
     * implementation runs <tt>LoopTasks</tt> that do not automatically disable.
     * <br>Example: <tt>{@link LocTracker} RELEASE_PACKETS_WITH_POSITION</tt>.
     * <br><br>Leave unimplemented if redundant for given implementation.
     */
    protected abstract void disableInactiveTasks();

    /**
     * If this implementation of <tt>TaskRunner</tt> can only run its loop when some conditions
     * are fulfilled (like e.g. <tt>{@link LocTracker}</tt>) then
     * <ul>
     *     <li>it must call associated method in <tt>{@link AppState}</tt> to get list of current
     *     <tt>{@link Problems}</tt> preventing it from fulfilling this task,</li>
     *      <li>if problems were found - must call associated method in <tt>{@link Info}</tt>
     *      to call the user to fix the problems.</li>
     *      <li>if no problems were found - must call <tt>{@link Info}</tt> to remove any previously shown
     *      information to the user about problems with tracking if such one exists.</li>
     * </ul>
     * @return
     */
    protected abstract ProblemArr checkProblems();



        // CONSTRUCTOR, INIT
    // =============================================================================================
    // Do NOT inject dependencies here - DI will be done in implementing classes
    public TaskRunner(
            @NonNull StorageBase storage,
            @NonNull TaskRunnerEngine<T> engine,
            @NonNull Util util) {

        this.engine = engine;
        this.storage = storage;
        this.util = util;
        createTasks();
    }


    // CREATE, DELETE, ENABLE, DISABLE TASKS
    // =============================================================================================
    public void addNewTask(
            @NonNull Enum id,
            int interval,
            boolean active,
            @Nullable Integer nReps,
            boolean storeTime,
            boolean selfSetNextRun,
            boolean runOnceAndRemove,
            @NonNull Runnable callback) {

        long timeNextRun = readTaskTime(id);

        tasks.add(new LoopTask(
                id, interval,
                active, timeNextRun, nReps,
                storeTime, selfSetNextRun, runOnceAndRemove,
                callback));
    }

//    // ----------------------------------------------------------------------------------------------
//    public void deleteTask(@NonNull Enum id) {
//        tasks.remove(getTask(id));
//    }

    // ----------------------------------------------------------------------------------------------
    public void enableOneRunTask(@NonNull Enum id) {
        TaskParams params = new TaskParams(false, 1, false);
        enableTask(id, params);
    }

    // ----------------------------------------------------------------------------------------------
    /**
     * Default <tt>{@link TaskParams}</tt> if <tt>null</tt> passed here:
     * <ul>
     * <li><tt></tt>runOnStart = false</li>
     * <li><tt>nReps = null</tt></li>
     * <li><tt>forceRestart = false</tt></li>
     * </ul>
     * @param id <tt>{@link LoopTask}</tt> id
     * @param params <tt>LoopTask</tt> enable params
     */
         public void enableTask(@NonNull Enum id, @Nullable TaskParams params) {
        if (params == null)
            params = new TaskParams();


        LoopTask task = getTask(id);

        if (task.active && !params.forceRestart)
            return;

        long tNext = util.getCurrentTimestamp() + task.interval;

        task.active = true;
        task.nReps = params.nReps;
        task.timeNextRun = tNext;

        if (task.storeTime)
            storeTaskTime(task, tNext);

        if (params.runOnStart)
            task.callback.run();

        adjustInterval();
    }

    // ---------------------------------------------------------------------------------------------
    public void disableTask(@NonNull Enum id) {
        LoopTask task = getTask(id);

        task.active = false;

        task.timeNextRun = Long.MAX_VALUE;

        if (task.storeTime)
            storeTaskTime(task, task.timeNextRun);

        adjustInterval();
    }

    // ----------------------------------------------------------------------------------------------
    public void setTaskTimeNext(@NonNull Enum id, int interval) {
        LoopTask task = getTask(id);
        task.interval = interval;
        setTaskTime(task, util.getCurrentTimestamp() + interval);
        adjustInterval();
    }

    // ---------------------------------------------------------------------------------------------
    public void setTaskInterval (@NonNull Enum id, int interval) {
        getTask(id).interval = interval;
        adjustInterval();
    }

    // RUN TASK TOOLS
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
     * @param id <tt>LoopTask</tt> id
     * @param input <tt>input</tt> to be used by the <tt>LoopTask</tt>
     */
    protected void runTask(@NonNull Enum id, T input) {
        this.input = input;
        getTask(id).callback.run();
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    public void runAllTasks(T input) {
        this.input = input;

        for (LoopTask task : getRunList())
            task.callback.run();

        adjustInterval();
    }

    // ----------------------------------------------------------------------------------------------
    public void adjustInterval() {
        disableInactiveTasks();
        int minInterval = getMinInterval();

        if (minInterval == loopInterval)
            return;

        loopInterval = minInterval;
        ProblemArr problems = checkProblems();
        engine.restartLoop(problems, minInterval);
    }

    // ----------------------------------------------------------------------------------------------
    public void setTaskNextRun(@NonNull LoopTask task, long timeNow) {

        setTaskTime(task, timeNow + task.interval);

        if (task.nReps != null) {

            task.nReps--;

            if (task.nReps == 0)
                adjustInterval();

            if (task.nReps < 0)
                throw MException.get(EProdException.LOOP_TASK_NREPS_LESS_ZERO, task.nReps.toString(), TAG);
        }
    }

    // ----------------------------------------------------------------------------------------------

    /**
     * See {@link LoopTask} <br><br>
     * Here is where <tt>LoopTask.sefSetNextRun</tt> is checked.
     * <br><br>
     * <tt>LoopTaskS</tt> like <tt>EMainTask.TRY_SEND_NOW</tt> should try repeatedly, others, e.g. -
     * <tt>Reminders</tt> will only succeed if app is visible, if not then <tt>TaskRunner</tt> should
     * keep <tt.nReps and <tt>tNext</tt> unchanged, otherwise after one failure task like
     * <tt>Reminders</tt> will not show when it becomes possible.
     * Those must have <tt>selfSetNextRun = true</tt>.
     * <br><br>
     * <tt>LoopTaskS</tt> that have <tt>selfSetNextRun = true</tt> must be deactivated manually or have non-null
     * <tt>nReps</tt> or they will run forever (e.g. <tt>Reminders</tt> must call <tt>setTaskNextRun()</tt>
     * in its <tt>onStart()</tt> callback).
     *
     * @param task    <tt>LoopTask</tt> in question
     * @param timeNow current time of this call to <tt>runAllTasks</tt>
     * @return <tt>true</tt>: task should run, <tt>false</tt>: should not
     */
    public boolean shouldRunTask(@NonNull LoopTask task, long timeNow) {
        if (!task.active)
            return false;

        if (taskRepsFinished(task))
            return false;

        if (task.timeNextRun > timeNow)
            return false;

        // TODO make sure REMINDERS call mainLoop.setTaskNextRun() in its onStart()
        if (!task.selfSetNextRun)
            setTaskNextRun(task, timeNow);

        return true;
    }

    // ----------------------------------------------------------------------------------------------
    public boolean hasActiveTask() {
        for (LoopTask task : tasks)
            if (task.active && !taskRepsFinished(task))
                return true;
        return false;
    }


    // PRIVATE
    // =============================================================================================
    private LoopTask getTask(@NonNull Enum id) {
        for (LoopTask task : tasks)
            if (task.id.equals(id))
                return task;

        throw MException.get(EProdException.LOOP_TASK_NOT_FOUND, "id: " + id.name(), TAG);
    }

    // ----------------------------------------------------------------------------------------------
    private ArrayList<LoopTask> getRunList() {

        ArrayList<LoopTask> runList = new ArrayList<>();
        ArrayList<LoopTask> removeList = new ArrayList<>();

        long timeNow = util.getCurrentTimestamp();

        synchronized (this) {
            for (LoopTask task : tasks) {
                if (!shouldRunTask(task, timeNow)) continue;
                runList.add(task);
                if (task.runOnceAndRemove) removeList.add(task);
            }
            tasks.removeAll(removeList);
        }
        return runList;
    }

    // ---------------------------------------------------------------------------------------------
    private int getMinInterval() {
        int minInterv = Integer.MAX_VALUE;

        for (LoopTask task : tasks) {
            if (!task.active)
                continue;
            if (taskRepsFinished(task))
                continue;
            if (task.interval < minInterv)
                minInterv = task.interval;
        }
        return minInterv;
    }

    // ---------------------------------------------------------------------------------------------
    // TODO make nextTimeRun independent from TimeZone
    private void setTaskTime(LoopTask task, long timeNextRun) {
        task.timeNextRun = timeNextRun;
        if (task.storeTime)
            storeTaskTime(task, timeNextRun);
    }

    // ----------------------------------------------------------------------------------------------
    private boolean taskRepsFinished(@NonNull LoopTask task) {
        return task.nReps != null && task.nReps <= 0;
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
    private String getTaskStorageId(@NonNull Enum id) {
        return id.name() + "_timeNextRun";
    }
}
