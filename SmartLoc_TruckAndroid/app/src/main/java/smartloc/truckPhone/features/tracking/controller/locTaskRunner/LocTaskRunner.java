package smartloc.truckPhone.features.tracking.controller.locTaskRunner;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.features.tracking.model.PositionFactory;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;

import static smartloc.truckPhone.features.tracking.controller.locTaskRunner.ELocTask.RELEASE_PACKETS_WITH_POSITION;


//==================================================================================================
@Singleton
public class LocTaskRunner extends TaskRunner {

    private final String TAG = "LocTaskRunner";

    private SchedulerMailbox schedulerMailbox;
    private PositionFactory positionFactory;
    private SchedulerPositionedWaitingRoom waitingRoom;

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
            @NonNull PositionFactory positionFactory,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull Util util) {

        super(locStorage, util);
        this.schedulerMailbox = schedulerMailbox;
        this.positionFactory = positionFactory;
        this.waitingRoom = waitingRoom;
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
                RELEASE_PACKETS_WITH_POSITION,
                Config.TRACKING_FAST_INTERVAL,
                false, null, false, true, false,
                this::releaseWaitingPackets);
    }


    // RUN TASKS
    // =============================================================================================
    /** A "runOnce-and-remove" <tt>LoopTask</tt> is one which is waiting to be run immediately -
     * e.g. singlePositionRequest.
    * <br><br>
    * If no new runOnce-and-remove tasks were added while <tt>runAllTasks</tt> was being performed then
    * this <tt>LocTaskRunner's</tt> loop speed will be only defined by permanent tasks.
    * <br><br>
    * But if other thread waited to add new runOnce-and-remove tasks while <tt>TaskRunner.getRunList()</tt>
    * was running, (it is synchronized) then:
    * <br>1. They are added by now and are waiting to be run.
    * <br>2. If any of the new runOnce-and-remove tasks are to be performed immediately the
    * interval returned here will remain short.
    * <br>3. <tt>LocTracker</tt> will get this short interval and will NOT restore slow tracking.
    * <br>4. This will result in calling the <tt>runAllFreshLocTasks</tt> immediately (after
    * short interval defined in <tt>Config</tt>) and calling all new runOnce-and-remove tasks that were waiting for
    * synchronized block to be unlocked in the preceding call.
    */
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

    /**
     * Runs immediately single <tt>LoopTask</tt> that is waiting for fresh <tt>Location</tt>.
     * <br><br>
     * To be used when:
     * <ul>
     *     <li>last <tt>Location</tt> is fresh enough - run now the task with this <tt>Location</tt></li>
     *     <li>it is impossible to get fresh <tt>Location</tt> - run now the task with <tt>Location = null</tt></li>
     * </ul>
     *
     * @param id       <tt>LoopTask</tt> id
     * @param location <tt>Location</tt> to be used by the <tt>LoopTask</tt>
     */
    public void runTaskWithLocation(@NonNull Enum id, @Nullable Location location) {
        this.location = location;
        runTask(id);
    }


    // PRIVATE
    // =============================================================================================
    /**
     * Just simplifies adding tasks here
     */
    private void addFreshLocationTask(@NonNull ELocTask id, @NonNull Runnable callback) {
        addNewTask(id, Config.TRACKING_FAST_INTERVAL,
                false, null, false, false, false,
                callback);
    }


    // CALLBACKS
    // =============================================================================================
    /**
     * Called in <tt>runAllFreshLocTasks</tt>.
     * <br><br>
     * Once called <tt>runAllFreshLocTasks</tt> will take care of adjusting the <tt>LocTracker'S</tt> location-read
     * interval to shortest interval of all active <tt>LocTaskS</tt> in <tt>LocTaskRunner</tt>.
     */
    private void saveNewPosition() {
        schedulerMailbox.savePosition(positionFactory.getShort(location));

        Position position = positionFactory.getShort(location);
        MyLog.d(TAG, "NEW LOCATION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
    }

    // ---------------------------------------------------------------------------------------------
    /**
     * Called in <tt>runAllFreshLocTasks</tt>.
     * <br><br>
     * Once called <tt>runAllFreshLocTasks</tt> will take care of adjusting the <tt>LocTracker'S</tt> location-read
     * interval to shortest interval of all active <tt>LocTaskS</tt> in <tt>LocTaskRunner</tt>.
     */
    private void releaseWaitingPackets() {
        // The following line must NOT be moved to LocTracker since this method
        // is called asynchronously as callback to onLocationChanged from LocProvider.
        // We can stop waiting for location only after releasing packets, what happens here and
        // is not controlled by LocTracker.
        locTracker.waitForLocation(false);
        waitingRoom.scheduleAllPackets(location);
    }
}