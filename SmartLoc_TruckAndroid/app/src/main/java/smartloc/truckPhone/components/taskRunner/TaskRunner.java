package smartloc.truckPhone.components.taskRunner;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.utils.Util;


// =================================================================================================
// TODO test the whole class after implementing as LocTaskRunner or / and MainTaskRunner
public abstract class TaskRunner {

    private static final String TAG = "TaskRunner";

    @Getter
    private ArrayList<LoopTask> tasks = new ArrayList<>();
    private int loopInterval;
    private StorageBase storage;
    private Util util;


    // ABSTRACT
    // =============================================================================================
    /**
     * Here all tasks must be created by calling <tt>addNewTask</tt> for each.
     */
    protected abstract void createTasks();


    // CONSTRUCTOR, INIT
    // =============================================================================================
    // Do NOT inject dependencies here - DI will be done in implementing classes
    public TaskRunner(
            @NonNull StorageBase storage,
            @NonNull Util util) {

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

    // ----------------------------------------------------------------------------------------------
    public void deleteTask(@NonNull Enum id) {
        tasks.remove(getTask(id));
    }

    // ----------------------------------------------------------------------------------------------
    public int enableOneRunTask(@NonNull Enum id) {
        TaskParams params = new TaskParams(false, 1, false);
        return enableTask(id, params);
    }

    // ----------------------------------------------------------------------------------------------
    public int enableTask(@NonNull Enum id, @Nullable TaskParams params) {
        // defaults:
        // - runOnStart = false;
        // - nReps = null;
        // - forceRestart = false;
        if (params == null)
            params = new TaskParams();


        LoopTask task = getTask(id);

        if (task.active && !params.forceRestart)
            return loopInterval;

        long tNext = util.getCurrentTimestamp() + task.interval;

        task.active = true;
        task.nReps = params.nReps;
        task.timeNextRun = tNext;

        if (task.storeTime)
            storeTaskTime(task, tNext);

        if (params.runOnStart)
            task.callback.run();

        return adjustInterval();
    }

    // ---------------------------------------------------------------------------------------------
    public int disableTask(@NonNull Enum id) {
        LoopTask task = getTask(id);

        task.active = false;
//        task.timeNextRun = null;
//
//        if (task.storeTime)
//            storeTaskTime(task, null);

        return adjustInterval();
    }


    // RUN TASK TOOLS
    // =============================================================================================
    protected void runTask(@NonNull Enum id) {
        getTask(id).callback.run();
    }

    // ---------------------------------------------------------------------------------------------
    protected void runAllTasks() {
        ArrayList<LoopTask> runList = getRunList();
        for (LoopTask task : runList)
            task.callback.run();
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

    // ----------------------------------------------------------------------------------------------
    public int adjustInterval() {
        int minInterv = Integer.MAX_VALUE;

        for (LoopTask task : tasks) {
            if (!task.active)
                continue;
            if (taskRepsFinished(task))
                continue;
            if (task.interval < minInterv)
                minInterv = task.interval;
        }
        if (minInterv != loopInterval)
            loopInterval = minInterv;

        // TODO remove the following line (came from project) - at the time of implementation it seems redundant
        // MAIN_LOOP.memCheckReqsInterval_ML(miniterv);

        return loopInterval;
    }

    // ----------------------------------------------------------------------------------------------
    public void setTaskNextRun(@NonNull LoopTask task, long timeNow) {
        long tNext = timeNow + task.interval;
        task.timeNextRun = tNext;

        if (task.storeTime)
            storeTaskTime(task, tNext);

        if (task.nReps != null)
            task.nReps--;

        if (task.nReps != null && task.nReps < 0)
            throw MException.get(EProdException.LOOP_TASK_NREPS_LESS_ZERO, task.nReps.toString(), TAG);
    }

    // ----------------------------------------------------------------------------------------------
    /**
     * See {@link LoopTask} <br><br>
     * Here <tt>LoopTask.sefSetNextRun</tt> is checked.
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
     * @param task <tt>LoopTask</tt> in question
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

        // task like sendNow should try repeatedly, others, e.g. - REMINDERS will only succeed
        // if app is visible, if not then TASK_RUNNER should keep nReps and tNext unchanged,
        // otherwise after one failure REMINDERS will not show when it becomes possible
        //
        // Tasks that do selfSetNextRun must be deactivated manually or have nReps or will run forever
        // E.g. REMINDERS must call setTaskNextRun() in its onStart()
        // TODO make sure REMINDERS call mainTaskRunner.setTaskNextRun() in its onStart()
        if (!task.selfSetNextRun)
            setTaskNextRun(task, timeNow);

        return true;
    }

    // ----------------------------------------------------------------------------------------------
    public int setTaskInterval(@NonNull Enum id, int interval) {
        LoopTask task = getTask(id);

        task.interval = interval;

        // TODO make nextTimeRun independent from TimeZone
        if (task.storeTime)
            storeTaskTime(task, util.getCurrentTimestamp() + interval);

        return adjustInterval();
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
    private boolean taskRepsFinished(@NonNull LoopTask task) {
        return task.nReps != null && task.nReps <= 0;
    }

    // ---------------------------------------------------------------------------------------------
    private void storeTaskTime(@NonNull LoopTask task, long timeNextRun) {
        storage.longApply(getTaskStorageId(task.id), timeNextRun);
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
