package smartloc.truckPhone.components.taskRunner;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.components.problemList.ProblemArr;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.info.infoForPhoneUser.controller.Info;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.Problems;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckPhone.utils.Util;


// =================================================================================================
public abstract class TaskRunner<T> implements TaskRunnerListener<T> {

    private static final String TAG = "TaskRunner";

    private ArrayList<LoopTask> tasks = new ArrayList<>();
    private int loopInterval;

    private TaskRunnerEngine<T> engine;
    private StorageBase storage;
    private Util util;

    /** For implementations whose callbacks need input data.
     * <br><br>Is set every time <tt>runAllTasks</tt> or <tt>runTask</tt> is called,
     * by <tt>{@link TaskRunnerEngine}</tt>, (here: <tt>engine</tt>) in <tt>runListenerTasks()</tt>.
     * <br><br>Is set immediately before running sinlge task or all tasks who will then
     * get their input data from it.
     * <br><br>(Before setting its type is checked - if it is not  <tt>T</tt>  then <tt>Exception</tt> is thrown.)
     * <br><br>Exaple: <tt>Location</tt> for <tt>{@link LocTracker}</tt>.
      */
    protected T input;


    // ABSTRACT
    // =============================================================================================

    /**
     * Here all <tt>{@link LoopTask}-s</tt> must be created.
     */
    protected abstract void createTasks();

    /**
     * Here implementations must run their specific checks to establish which <tt>{@link LoopTask}s</tt>
     * are unfinished and enable them. Necessary to
     * <ul>
     *     <li>restart <tt>{@link LoopTask}s</tt> that depend on conditions other than their <tt>LoopTask's</tt>
     *     parameters after app restart,</li>
     *     <li>properly adjust <tt>interval</tt> if given implementation runs <tt>LoopTasks</tt>
     *     that do not automatically enable while they are added to <tt>tasks</tt> array.</li>
     * </ul>
     * <br>Example: <tt>{@link LocTracker}<tt> - must check whether <tt>{@link SchedulerPositionedWaitingRoom}</tt>
     * is not empty - and if so then must enable  </tt>RELEASE_PACKETS_WITH_POSITION</tt>  task.
     * This can happen if the app was killed while some <tt>Packets</tt> were waiting for fresh
     * <tt>Location</tt>.
     * <br><br>Leave unimplemented if redundant for given implementation.
     */
    protected abstract void enableUnfinishedTasks();

    /**
     * Here implementations must run their specific checks to establish which <tt>{@link LoopTask}s</tt>
     * are done and disable them. Necessary to properly adjust <tt>interval</tt> if given
     * implementation runs <tt>LoopTasks</tt> that do not automatically disable.
     * <br>Example: <tt>{@link LocTracker}'s<tt>  </tt>RELEASE_PACKETS_WITH_POSITION</tt>  task -
     * must check whether <tt>{@link SchedulerPositionedWaitingRoom}</tt> is empty - and if so
     * then must disable the task.
     * <br><br>Leave unimplemented if redundant for given implementation.
     */
    protected abstract void disableFinishedTasks();

    /**
     * If this implementation of <tt>TaskRunner</tt> can only run its loop when some conditions
     * are fulfilled (like e.g. <tt>{@link LocTracker}</tt>) then <tt>checkProblems()</tt> must:
     * <ul>
     *     <li>call <tt>{@link AppState}</tt> to get list of current <tt>{@link Problems}</tt> associated
     *     with this <tt>TaskRunner</tt> implementation preventing it from fulfilling this task,</li>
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
            @NonNull StorageBase storage,
            @NonNull TaskRunnerEngine<T> engine,
            @NonNull Util util) {

        this.engine = engine;
        this.storage = storage;
        this.util = util;
        createTasks();
    }


    // RUN, STOP
    // =============================================================================================
    public void startTaskLoop() {
        enableUnfinishedTasks();

        // this also starts TaskRunnerEngine
        adjustInterval();
    }

    // ---------------------------------------------------------------------------------------------
    public void stopTaskLoop() {
        engine.stopLoop();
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
//            boolean runOnceAndRemove,
            @NonNull Runnable callback) {

        long timeNextRun = storeTime ? readTaskTime(id) : -1;

        tasks.add(new LoopTask(
                id, interval,
                active, timeNextRun, nReps,
                storeTime, selfSetNextRun,
//                runOnceAndRemove,
                callback));
    }

//    // ----------------------------------------------------------------------------------------------
//    public void deleteTask(@NonNull Enum id) {
//        tasks.remove(getTask(id));
//    }

    // ----------------------------------------------------------------------------------------------
    /**
     * Default <tt>{@link TaskParams}</tt> if <tt>null</tt> is passed here:
     * <ul>
     * <li><tt></tt>runOnStart = false</li>
     * <li><tt>nReps = null</tt></li>
     * <li><tt>forceRestart = false</tt></li>
     * </ul>
     * @param id     <tt>{@link LoopTask}</tt> id
     * @param params <tt>LoopTask</tt> enable params
     */
    public synchronized void enableTask(@NonNull Enum id, @Nullable TaskParams params, T input) {
        if (params == null)
            params = new TaskParams();


        LoopTask task = getTask(id);

        if (task.active && !params.forceRestart)
            return;

        task.active = true;
        task.nReps = params.nReps;

        if (task.storeTime)
            setTaskTime(task,util.getCurrentTimestamp() + task.interval);

        if (params.runOnStart)
            runTask(id, input);

        adjustInterval();
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void disableTask(@NonNull Enum id) {
        getTask(id).active = false;
        adjustInterval();
    }

    // ----------------------------------------------------------------------------------------------
    public void enableOneRunTask(@NonNull Enum id, T input) {
        TaskParams params = new TaskParams(false, 1, false);
        enableTask(id, params, input);
    }

    // ----------------------------------------------------------------------------------------------
    public void setTaskTimeNext(@NonNull Enum id, int interval) {
        LoopTask task = getTask(id);
        task.interval = interval;
        setTaskTime(task, util.getCurrentTimestamp() + interval);
        adjustInterval();
    }

    // ---------------------------------------------------------------------------------------------
    public void setTaskInterval(@NonNull Enum id, int interval) {
        getTask(id).interval = interval;
        adjustInterval();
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
    protected void runTask(@NonNull Enum id, T input) {
        setInput(input);
        getTask(id).callback.run();
    }


    // RUN ALL TASKS
    // =============================================================================================
    @Override
    public void runAllTasks(T input) {
        setInput(input);

        ArrayList<LoopTask> tasksReadyToRun = getRunList();

        for (LoopTask task : tasksReadyToRun)
            task.callback.run();

        adjustInterval();
    }

    // ----------------------------------------------------------------------------------------------
    private ArrayList<LoopTask> getRunList() {

        ArrayList<LoopTask> runList = new ArrayList<>();
//        ArrayList<LoopTask> removeList = new ArrayList<>();

        long timeNow = util.getCurrentTimestamp();

        synchronized (this) {
            for (LoopTask task : tasks) {

                if (!shouldRunTask(task, timeNow))
                    continue;

                if (!task.selfSetNextRun)
                    setTaskNextRun(task, timeNow);

                runList.add(task);
//                if (task.runOnceAndRemove) removeList.add(task);
            }
//            tasks.removeAll(removeList);
        }
        return runList;
    }

    // ----------------------------------------------------------------------------------------------
    private boolean shouldRunTask(@NonNull LoopTask task, long timeNow) {
        if (!task.active)
            return false;

        if (task.timeNextRun > timeNow)
            return false;

        if (taskRepsFinished(task))
            return false;

        return true;
    }

    // ----------------------------------------------------------------------------------------------
    private boolean taskRepsFinished(@NonNull LoopTask task) {
        return task.nReps != null && task.nReps <= 0;
    }

    // ----------------------------------------------------------------------------------------------
    public void setTaskNextRun(@NonNull LoopTask task, long timeNow) {

        if (task.nReps != null) {
            task.nReps--;

            if (task.nReps == 0)
                task.active = false;    // adjustInterval() will be called after all tasks have run

            else if (task.storeTime)
                setTaskTime(task, timeNow + task.interval);

            if (task.nReps < 0)
                throw MException.get(EProdException.LOOP_TASK_NREPS_LESS_ZERO,
                        "task: " + task.id.name() + ", nReps: " + task.nReps.toString(), TAG);

        } else
            setTaskTime(task, timeNow + task.interval);
    }

//    // ----------------------------------------------------------------------------------------------
//    public boolean hasActiveTask() {
//        for (LoopTask task : tasks)
//            if (task.active && !taskRepsFinished(task))
//                return true;
//        return false;
//    }


    // PRIVATE
    // =============================================================================================
    private LoopTask getTask(@NonNull Enum id) {
        for (LoopTask task : tasks)
            if (task.id.equals(id))
                return task;

        throw MException.get(EProdException.LOOP_TASK_NOT_FOUND, "id: " + id.name(), TAG);
    }

    // ---------------------------------------------------------------------------------------------
    private void adjustInterval() {
        disableFinishedTasks();

        int minInterval = getMinInterval();

        if (minInterval == loopInterval)
            return;

        loopInterval = minInterval;
        ProblemArr problems = checkProblems();
        engine.restartLoop(problems, minInterval);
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

    // ----------------------------------------------------------------------------------------------
    // TODO make nextTimeRun independent from TimeZone
    private void setTaskTime(LoopTask task, long timeNextRun) {
        task.timeNextRun = timeNextRun;
        storeTaskTime(task, timeNextRun);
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

    // ---------------------------------------------------------------------------------------------
    private void setInput(T input) {
        checkInputIsValid(input);
        this.input = input;
    }

    // ---------------------------------------------------------------------------------------------
    private void checkInputIsValid(@Nullable T input) {
        if (this.input instanceof Void == (input == null))
            return;

        String inputClass = input == null ? "Void" : input.getClass().getSimpleName();
        throw MException.get(EProdException.BAD_INPUT_FOR_TASK_RUNNER,
                "Required input: " + this.input.getClass().getSimpleName() +
                " => received input: " + inputClass,
                TAG);
    }
}
