package smartloc.truckPhone.components.taskRunner;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.utils.Util;

public abstract class TaskRunner {

    private static final String TAG = "TaskRunner";

    private final String NEXT_RUN_POSTFIX = "_nextRun";
    private ArrayList<LoopTask> tasks = new ArrayList<>();
    private int loopInterval;
    private StorageBase storage;


    public TaskRunner (StorageBase storage) {
        this.storage = storage;
    }


    // ABSTRACT
    // ----------------------------------------------------------------------------------------------

    /** Here
     * - all tasks must be created
     * - each has to be added to <tt>tasks</tt>
     * -
     */
    protected abstract void initTasks();
//     {
//         override: MAIN_LOOP.initTasks_ML;
//         override: LOC_TRACKER.initTasks_LT;
//     }

    // protected abstract restartLoop () {
    //     override: MAIN_LOOP.restartLoop_ML;
    //     override: LOC_TRACKER.restartLoop_LT;
    // }

    protected void addTask(@NonNull LoopTask task) {
        tasks.add(task);
        storage.longApply(task.taskName + NEXT_RUN_POSTFIX, task.timeNextRun);
    }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    protected int initTasksIntervalLoop() {
        initTasks();
        return adjustInterval();
    }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    protected int adjustInterval() {
        int minInterv = Integer.MAX_VALUE;

//        // TODO remove after proper implementation of adjustInterval
//        minInterv = Config.LOCATION_READSAVE_INTERVAL_MS;

        for (LoopTask loopTask : tasks) {
            if (!loopTask.isActive)
                continue;
            if (loopTask.interval < minInterv)
                minInterv = loopTask.interval;
        }
        if (minInterv != loopInterval)
            loopInterval = minInterv;

        // TODO remove the following line (came from project) - at time of implementation seems redundant
        // MAIN_LOOP.memCheckReqsInterval_ML(miniterv);

        //restartLoop;
        return loopInterval;
    }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    private LoopTask getTask(String taskName) {
        for (LoopTask loopTask : tasks)
            if (loopTask.taskName.equals(taskName))
                return loopTask;
        throw MException.get(EProdException.LOOP_TASK_NOT_FOUND, "taskName: " + taskName, TAG);
    }


    //     public int enableTask (String taskName, runOnStart = true, nReps = null, forceRestart = false) {
    public int enableTask(String taskName, LoopTaskParams params) {
        LoopTask task = getTask(taskName);

        if (task.isActive && !params.forceRestart)
            return loopInterval;

        long tNext = Util.getCurrentTimestamp() + (params.runOnStart ? 0 : task.interval);

        task.isActive = true;
        task.nReps = params.nReps;
        task.timeNextRun = tNext;

        if (task.storeTime)
            storage.setTaskTime(taskName, tNext);

        //        if runOnStart
//        run tasks[ taskName].callback;
//        THIS.adjustInterval;
    }

    // disableTask (name) {
    //     tasks[name].isActive = false;
    //     tasks[name].timeNextRun = null;
    //     if tasks[i].storeTime
    //         STORAGE.setTaskTime (task[i].taskName, null);
    //     THIS.adjustInterval;
    // }

    // addNewTask (name, interval, isisActive, timeNextRun, nReps, storeTime, runTask(){…} ) {
    //     tasks.put (new LOOP_TASK (name, interval, isisActive, timeNextRun, nReps, storeTime, runTask(){…} ));
    // }

    // deleteTask (name) {
    //     tasks.remove(task);
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // setNextRun (task, timeNow) {
    //     var tNext = timeNow + task.interval;
    //     task.nextTime =  tNext;
    //     if task.storeTime
    //         STORAGE.setTaskTime (task.taskName, tNext);
    //     if task.nReps != null
    //         task.nReps =- 1;
    // }

    // protected shouldRunTask (task, timeNow) {
    //     if task.nReps != null  & task.nReps > 0     // OLD_VERSION - WHY <> 2?  :  if task.nReps != null  & task.nReps <> 2
    //         return false;
    //     if task.nextTime > timeNow
    //         return false;
    //     if not task.shouldCheckSuccess    // task like sendNow should try rhytmically, others, e.g. - REMINDERS will only succeed if app is visible, if not then TASK_RUNNER should keep nReps and tNext unchanged, otherwise after one failure REMINDERS will not show when it becames possible
    //         THIS.setNextRun (task, timeNow);
    //     return true;
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    public void setTaskInterval(Enum task, int interval) {
        // TODO implement properly - now only stub here for LocTracker to use
    }


}
