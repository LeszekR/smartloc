package smartloc.truckPhone.components.taskRunner;

import java.util.ArrayList;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.utils.Util;

// TODO test the whole class after implementing as LocTaskRunner or / and MainTaskRunner
public abstract class TaskRunner {

    private static final String TAG = "TaskRunner";

    private ArrayList<LoopTask> tasks = new ArrayList<>();
    private int loopInterval;
    private StorageBase storage;


    // ABSTRACT
    // =============================================================================================
    /**
     * Here all tasks must be created by calling <tt>addNewTask</tt> for each.
     */
    protected abstract void createTasks();

    // protected abstract restartLoop () {
    //     override: MAIN_LOOP.restartLoop_ML;
    //     override: LOC_TRACKER.restartLoop_LT;
    // }


    // CONSTRUCTOR, INIT
    // =============================================================================================
    // Do NOT inject dependencies here - DI will be done in implementing classes
    public TaskRunner(StorageBase storage) {
        this.storage = storage;
        createTasks();
        initTaskRunTimes();
    }


    // CREATE, DELETE, ENABLE, DISABLE TASKS
    // =============================================================================================
    public void addNewTask(
            @NonNull Enum id,
            int interval,
            boolean isActive,
            @NonNull Long timeNextRun,
            @NonNull Integer nReps,
            boolean storeTime,
            boolean checkSuccess,
            @NonNull Runnable callback) {

        LoopTask task = new LoopTask(
                id, interval, isActive, timeNextRun, nReps, storeTime, checkSuccess, callback);

        tasks.add(task);

        if (storeTime)
            storeTaskTime(task, timeNextRun);
    }

    // ----------------------------------------------------------------------------------------------
    public void deleteTask(@NonNull Enum id) {
        tasks.remove(getTask(id));
    }

    // ----------------------------------------------------------------------------------------------
    public int enableTask(@NonNull Enum id, @NonNull LoopTaskEnableParams params) {
        LoopTask task = getTask(id);

        if (task.active && !params.forceRestart)
            return loopInterval;

        // TODO verify removal of the terenary - seems wrong since if runOnStart task is run immediately
//        long tNext = Util.getCurrentTimestamp() + (params.runOnStart ? 0 : task.interval);
        long tNext = Util.getCurrentTimestamp() + task.interval;

        task.active = true;
        task.nReps = params.nReps;
        task.timeNextRun = tNext;

        if (task.storeTime)
            storeTaskTime(task, tNext);

        if (params.runOnStart)
            task.taskToRun.run();

        return adjustInterval();
    }

    // ---------------------------------------------------------------------------------------------
    public int disableTask(@NonNull Enum id) {
        LoopTask task = getTask(id);

        task.active = false;
        task.timeNextRun = null;

        if (task.storeTime)
            storeTaskTime(task, null);

        return adjustInterval();
    }


    // RUN TASK TOOLS
    // =============================================================================================
    protected int adjustInterval() {
        int minInterv = Integer.MAX_VALUE;

        for (LoopTask task : tasks) {
            if (!task.active)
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
            task.nReps = -1;
    }

    // ----------------------------------------------------------------------------------------------
    public boolean shouldRunTask(@NonNull LoopTask task, long timeNow) {
        if (task.nReps != null && task.nReps <= 0)
            return false;

        if (Objects.requireNonNull(task).timeNextRun > timeNow)
            return false;

        // task like sendNow should try repeatedly, others, e.g. - REMINDERS will only succeed
        // if app is visible, if not then TASK_RUNNER should keep nReps and tNext unchanged,
        // otherwise after one failure REMINDERS will not show when it becomes possible
        //
        // Tasks that do checkSuccess must be deactivated manually or have nReps or will run forever
        // E.g. REMINDERS must call setTaskNextRun() in its onStart()
        // TODO make sure REMINDERS call mainTaskRunner.setTaskNextRun() in its onStart()
        if (!task.checkSuccess)
            setTaskNextRun(task, timeNow);
        
        return true;
    }

    // ----------------------------------------------------------------------------------------------
    public int setTaskInterval(@NonNull Enum id, int interval) {
        LoopTask task = getTask(id);

        task.interval = interval;

        if (task.storeTime)
            storeTaskTime(task, Util.getCurrentTimestamp() + interval);

        return adjustInterval();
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
    private void storeTaskTime(@NonNull LoopTask task, @Nullable Long timeNextRun) {
        storage.longApply(getTaskStorageId(task), timeNextRun);
    }

    // ---------------------------------------------------------------------------------------------
    private void initTaskRunTimes() {
        for (LoopTask task : tasks)
            task.timeNextRun = storage.readLong(getTaskStorageId(task));
    }

    // ---------------------------------------------------------------------------------------------
    private String getTaskStorageId(@NonNull LoopTask task) {
        return task.id + "_timeNextRun";
    }
}
