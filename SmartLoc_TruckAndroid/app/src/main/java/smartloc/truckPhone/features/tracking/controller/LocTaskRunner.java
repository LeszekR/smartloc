package smartloc.truckPhone.features.tracking.controller;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Setter;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.tracking.LocUtil;
import smartloc.truckPhone.features.tracking.model.StorageTrack;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Scheduler;

@Singleton
public class LocTaskRunner extends TaskRunner {

    private Scheduler scheduler;
    private LocUtil locUtil;

    @Setter
    private LocTracker locTracker;

    // location passing point for tasks' callbacks to get it
    private Location location;


    // TASKS
    // =============================================================================================
    public enum ETasks {
        SAVE_POSITION
    }

    @Override
    protected void createTasks() {
        addNewTask(
                ETasks.SAVE_POSITION,
                Config.TRACKING_SLOW_INTERVAL,
                true, null,true, false, false,
                this::saveNewPosition);
    }


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public LocTaskRunner(
            StorageTrack storageTrack,
            Scheduler scheduler,
            LocUtil locUtil) {

        super(storageTrack);
        this.scheduler = scheduler;
        this.locUtil = locUtil;
    }


    // RUN TASKS
    // =============================================================================================
    public void runAllFreshLocTasks(Location location) {
        this.location = location;
        runAllTasks();

        // A "runOnceAndRemove" task is one to be run immediately - e.g. singlePositionRequest.
        //
        // If no new runOnceAndRemove tasks were added while runAllTasks() was being performed then
        // this LocTaskRunner's loop speed will be only defined by permanent tasks.
        //
        // But if other thread waited to add new runOnceAndRemove tasks while TaskRunner.getRunList()
        // was running, (it is synchronized) then:
        // 1. They are added by now and are waiting to be run.
        // 2. If any of the new runOnceAndRemove tasks are to be performed immediately the
        // interval returned here will remain short.
        // 3. LocTracker will get this short interval and will NOT restore slow tracking.
        // 4. This will result in calling the runallFreshLocTasks immediately (namely - after
        // short interval) and calling all new runOnceAndRemove tasks that were waiting for
        // synchronized to be unlocked in the preceding call.
        //
        int interval = adjustInterval();
        locTracker.setLocProviderInterval(interval);
    }


    // PRIVATE CALLBACKS
    // =============================================================================================
    private void saveNewPosition() {
        scheduler.savePosition(locUtil.getPosition(location));
    }
}