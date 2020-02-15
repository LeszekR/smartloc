package smartloc.truckPhone.components.taskRunner;

import smartloc.truckPhone.main.controller.main.Config;

public class TaskRunner {


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // protected abstract initTasks () {
    //     override: MAIN_LOOP.initTasks_ML;
    //     override: LOC_TRACKER.initTasks_LT;
    // }

    // protected abstract restartLoop () {
    //     override: MAIN_LOOP.restartLoop_ML;
    //     override: LOC_TRACKER.restartLoop_LT;
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // protected initTasksIntervalLoop () {
    //     THIS.initTasks;
    //     THIS.adjustInterval;
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
     protected int adjustInterval () {
         int minInterval = 0;
         // TODO remove after proper implementation of adjustInterval
        minInterval = Config.LOCATION_READSAVE_INTERVAL_MS;

    //     for tsk in tasks.filter(ts -> ts.isActive);
    //     if tsk.interval < minInterv
    //         minInterv = tsk.interval;
    //     if minInterv != loopInterval
    //         loopInterval = minInterv;
    //     MAIN_LOOP.memCheckReqsInterval_ML (miniterv);
    //     THIS.restartLoop;
         return minInterval;
     }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // enableTask (name, runOnStart = true, nReps = null, forceRestart = false) {
    //     if tasks[name].active = true && not forceRestart
    //         return;
    //     tasks[name].active = true;
    //     if nReps != null
    //         tasks[name].nReps = nReps;
    //     if runOnStart
    //         tNext = now();
    //     else
    //         tNext = now() + tasks[name].interval;
    //     tasks[name].timeNextRun = tNext;
    //     if tasks[name].shouldStoreTime
    //         STORAGE.setTaskTime (name, tNext);
    //     if runOnStart
    //         run tasks[name].callback;
    //     THIS.adjustInterval;
    // }

    // disableTask (name) {
    //     tasks[name].active = false;
    //     tasks[name].timeNextRun = null;
    //     if tasks[i].shouldStoreTime
    //         STORAGE.setTaskTime (task[i].taskName, null);
    //     THIS.adjustInterval;
    // }

    // addNewTask (name, interval, isActive, timeNextRun, nReps, shouldStoreTime, runTask(){…} ) {
    //     tasks.put (new LOOP_TASK (name, interval, isActive, timeNextRun, nReps, shouldStoreTime, runTask(){…} ));
    // }

    // deleteTask (name) {
    //     tasks.remove(task);
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // setNextRun (task, timeNow) {
    //     var tNext = timeNow + task.interval;
    //     task.nextTime =  tNext;
    //     if task.shouldStoreTime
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
