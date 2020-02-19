package smartloc.truckPhone.features.tracking.controller.locTaskRunner;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.tracking.LocUtil;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.info.infoForServer.EventTaskRunner;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;

import static smartloc.truckPhone.features.tracking.controller.locTaskRunner.ELocTask.RELEASE_PACKETS_WITH_POSITION;

//==================================================================================================
@Singleton
public class LocTaskRunner extends TaskRunner {

    private final String TAG = "LocTaskRunner";

    private SchedulerMailbox schedulerMailbox;
    private LocUtil locUtil;
    private SchedulerPositionedWaitingRoom waitingRoom;
    private EventTaskRunner eventTaskRunner;
//    private MessagesTaskRunner messagesTaskRunner;
//    private ReceiverTaskRunner receiverTaskRunner;

    @Setter
    private LocTracker locTracker;

    // location passing point for tasks' callbacks to get it
    private Location location;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public LocTaskRunner(
            @NonNull LocStorage locStorage,
            @NonNull SchedulerMailbox schedulerMailbox,
            @NonNull LocUtil locUtil,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom) {
//            @NonNull EventTaskRunner eventTaskRunner,
//            @NonNull MessagesTaskRunner messagesTaskRunner,
//            @NonNull ReceiverTaskRunner receiverTaskRunner) {

        super(locStorage);
        this.schedulerMailbox = schedulerMailbox;
        this.locUtil = locUtil;
        this.waitingRoom = waitingRoom;
//        this.eventTaskRunner = eventTaskRunner;
//        this.messagesTaskRunner = messagesTaskRunner;
//        this.receiverTaskRunner = receiverTaskRunner;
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

        addNewTask(
                ELocTask.RELEASE_PACKETS_WITH_POSITION,
                Config.TRACKING_FAST_INTERVAL,
                false, null, false, true, false,
                this::releaseWaitingPackets);

//        addFreshLocationTask(TASKS_EVENT_REPORT, this::eventReportTasksRun);
//
//        addFreshLocationTask(ELocTask.TASKS_MESSAGES, this::messagesTasksRun);
//
//        addFreshLocationTask(ELocTask.TASKS_RECEIVER, this::receiverTasksRun);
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
    public void runAllFreshLocTasks(@Nullable Location location) {
        this.location = location;
        runAllTasks();

        boolean freshLocTasksActive = disableInactiveTasks();
        if (freshLocTasksActive) return;

        int interval = adjustInterval();
        locTracker.adaptLocProviderInterval(interval);
    }

    // ----------------------------------------------------------------------------------------------
    private boolean disableInactiveTasks() {

        boolean waitingRoomEmpty = waitingRoom.isEmpty();
        if (waitingRoomEmpty)
            disableTask(RELEASE_PACKETS_WITH_POSITION);

//        boolean eventActive = eventTaskRunner.hasActiveTask();
//        if (!eventActive)
//            disableTask(TASKS_EVENT_REPORT);
//
//        boolean messagesActive = messagesTaskRunner.hasActiveTask();
//        if (!messagesActive)
//            disableTask(TASKS_MESSAGES);
//
//        boolean receiverActive = receiverTaskRunner.hasActiveTask();
//        if (!receiverActive)
//            disableTask(TASKS_RECEIVER);
//
//        return eventActive || messagesActive || receiverActive;

        return waitingRoomEmpty;
    }

    // ----------------------------------------------------------------------------------------------

    /** Runs task directly.
     * <p>To be used when last <tt>Location</tt> is fresh enough - then use it here - or when it is
     * impossible to get fresh one - then run the task with <tt>location = null</tt>.
     * @param id <tt>LoopTask</tt> id
     * @param location <tt>Location</tt> to be used by the <tt>LoopTask</tt>
     */
    public void runTaskWithLocation(@NonNull Enum id, @Nullable Location location) {
        this.location = location;
        runTask(id);
    }


    // PRIVATE
    // =============================================================================================
    /** Just simplifies adding tasks here */
    private void addFreshLocationTask(@NonNull ELocTask id, @NonNull Runnable callback) {
        addNewTask(id, Config.TRACKING_FAST_INTERVAL,
                false, null, false, false, false,
                callback);
    }


    // CALLBACKS
    // =============================================================================================
    private void saveNewPosition() {
        schedulerMailbox.savePosition(locUtil.getPosition(location));
    }

    private void releaseWaitingPackets() {
        waitingRoom.scheduleAllPackets(location);
    }

//    private void eventReportTasksRun() {
//        eventTaskRunner.runAllFreshLocTasks(location);
//    }
//
//    private void messagesTasksRun() {
//        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "messagesTasksRun", TAG);
//    }
//
//    private void receiverTasksRun() {
//        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "receiverTasksRun", TAG);
//    }
}