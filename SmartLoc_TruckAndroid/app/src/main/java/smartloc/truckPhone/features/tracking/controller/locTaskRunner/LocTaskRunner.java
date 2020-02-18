package smartloc.truckPhone.features.tracking.controller.locTaskRunner;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Setter;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.info.infoForServer.EventTaskRunner;
import smartloc.truckPhone.features.messages.controller.MessagesTaskRunner;
import smartloc.truckPhone.features.tracking.LocUtil;
import smartloc.truckPhone.features.tracking.model.StorageTrack;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.ReceiverTaskRunner;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Scheduler;

import static smartloc.truckPhone.features.tracking.controller.locTaskRunner.ELocTask.TASKS_EVENT_REPORT;
import static smartloc.truckPhone.features.tracking.controller.locTaskRunner.ELocTask.TASKS_MESSAGES;
import static smartloc.truckPhone.features.tracking.controller.locTaskRunner.ELocTask.TASKS_RECEIVER;

@Singleton
public class LocTaskRunner extends TaskRunner {

    private final String TAG = "LocTaskRunner";

    private Scheduler scheduler;
    private LocUtil locUtil;
    private EventTaskRunner eventTaskRunner;
    private MessagesTaskRunner messagesTaskRunner;
    private ReceiverTaskRunner receiverTaskRunner;

    @Setter
    private LocTracker locTracker;

    // location passing point for tasks' callbacks to get it
    private Location location;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public LocTaskRunner(
            StorageTrack storageTrack,
            Scheduler scheduler,
            LocUtil locUtil,
            EventTaskRunner eventTaskRunner,
            MessagesTaskRunner messagesTaskRunner,
            ReceiverTaskRunner receiverTaskRunner) {

        super(storageTrack);
        this.scheduler = scheduler;
        this.eventTaskRunner = eventTaskRunner;
        this.messagesTaskRunner = messagesTaskRunner;
        this.receiverTaskRunner = receiverTaskRunner;
        this.locUtil = locUtil;
    }


    // TASKS
    // =============================================================================================
    @Override
    protected void createTasks() {
        addNewTask(
                ELocTask.SAVE_POSITION,
                Config.TRACKING_SLOW_INTERVAL,
                true, null, true, false, false,
                this::saveNewPosition);

        addFreshLocationTask(TASKS_EVENT_REPORT, this::eventReportTasksRun);

        addFreshLocationTask(ELocTask.TASKS_MESSAGES, this::messagesTasksRun);

        addFreshLocationTask(ELocTask.TASKS_RECEIVER, this::receiverTasksRun);
    }


    // RUN TASKS
    // =============================================================================================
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
    public void runAllFreshLocTasks(Location location) {
        this.location = location;
        runAllTasks();
        disableInactiveTasks();
        locTracker.adaptLocProviderInterval(adjustInterval());
    }

    // ----------------------------------------------------------------------------------------------
    private void disableInactiveTasks() {
        if (!eventTaskRunner.hasActiveTask())
            disableTask(TASKS_EVENT_REPORT);

        if (!messagesTaskRunner.hasActiveTask())
            disableTask(TASKS_MESSAGES);

        if (!receiverTaskRunner.hasActiveTask())
            disableTask(TASKS_RECEIVER);
    }

    // ----------------------------------------------------------------------------------------------
    @Override
    public int adjustInterval() {
        int interval = super.adjustInterval();

        if (eventTaskRunner.hasActiveTask())
            interval = Math.min(interval, eventTaskRunner.adjustInterval());

        if (messagesTaskRunner.hasActiveTask())
            interval = Math.min(interval, messagesTaskRunner.adjustInterval());

        if (receiverTaskRunner.hasActiveTask())
            interval = Math.min(interval, receiverTaskRunner.adjustInterval());

        return interval;
    }

//    // ----------------------------------------------------------------------------------------------
//    @Override
//    public int enableTask(Enum id, TaskParams params) {
//        assert id.getClass().equals(EEventTaskTask.class);
//        int interval = super.enableTask(id, params);
//        locTracker.adaptLocProviderInterval(interval);
//        return interval;
//    }

    // ----------------------------------------------------------------------------------------------
    public void runTaskWithLocation(Enum id, Location location) {
        this.location = location;
        runTask(id);
    }


    // PRIVATE
    // =============================================================================================
    private void addFreshLocationTask(ELocTask id, Runnable callback) {
        addNewTask(id, Config.TRACKING_FAST_INTERVAL,
                false, null, false, false, false,
                callback);
    }


    // CALLBACKS
    // =============================================================================================
    private void saveNewPosition() {
        scheduler.savePosition(locUtil.getPosition(location));
    }

    private void eventReportTasksRun() {
        eventTaskRunner.runAllFreshLocTasks(location);
    }

    private void messagesTasksRun() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "messagesTasksRun", TAG);
    }

    private void receiverTasksRun() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "receiverTasksRun", TAG);
    }
}