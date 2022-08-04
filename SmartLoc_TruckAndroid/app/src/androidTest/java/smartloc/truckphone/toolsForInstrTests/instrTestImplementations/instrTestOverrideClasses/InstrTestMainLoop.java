package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.testTools.MyLog;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.reset;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_REMINDERS;

public class InstrTestMainLoop extends MainLoop {

    public InstrTestMainLoop(@NonNull Config config,
                             @NotNull UtilsTime utilsTime,
                             @NonNull AppState appState,
                             @NonNull MainStorage mainStorage,
                             @NonNull MainLoopEngine mainLoopEngine,
                             @NonNull LocTracker locTracker,
                             @NonNull LocActivator locActivator,
                             @NonNull Info info,
                             @NonNull Reminders reminders,
                             @NonNull SchedulerPositionedWaitingRoom waitingRoom,
                             @NonNull Sender sender,
                             @NonNull Util util) {

        super(config, utilsTime, appState, mainStorage, mainLoopEngine, locTracker, locActivator,
                info, reminders, waitingRoom, sender, util);
    }

    @NotNull
    public LoopTask getTask(@NotNull IELoopTask id) {
        return super.getTask(id);
    }

    @Override
    protected Class<Void> getParameterClass() {
        return Void.class;
    }

    /**
     * After creating spy from InstrTestMainLoop the spy's tasks array holds LoopTask-objects
     * created in InstrTestMainLoop constructor. Therefore the LoopTasks' callbacks point now
     * to InstrTestMainLoop object's methods (the pre-spy real object) and its "input" field - while
     * the spy has just created its own methods and "input" field. Since, obviously, we want the
     * LoopTasks to point to the spy methods, we must first remove old tasks, because they are
     * pointing to wrong object (original InstrTestMainLoop - it will not be called in tests) and
     * create LoopTasks anew so they now point to our spy's methods and its "input" field.
     */
    public void reCreateSpyDependencies(@NonNull MainLoopEngine mainLoopEngine,
                                        @NonNull LocTracker locTracker,
                                        @NonNull LocActivator locActivator,
                                        @NonNull Info info,
                                        @NonNull Reminders reminders) {

        assert mainLoopEngine != null;
        assert locTracker != null;
        assert locActivator != null;
        assert info != null;
        assert reminders != null;

        super.setDependencies(locTracker, locActivator, info, reminders);
        ((InstrTestMainLoopEngine) mainLoopEngine).reCreateSpyDependencies(this);
        tasks.clear();
        super.createTasks();
        restoreTaskParamsFromStorage();
    }

    public void removeAllTasksExcept(@NotNull LoopTask... tasksToKeep) {
        tasks.clear();
        tasks.addAll(Arrays.asList(tasksToKeep));
    }

    public void doNothingExceptInTasks(@Nullable EMainTask... exceptTasks) {
        reset(this);

        ArrayList<EMainTask> tasksArr;
        if (exceptTasks != null)
            tasksArr = new ArrayList<>(Arrays.asList(exceptTasks));
        else
            tasksArr = new ArrayList<>();

        // REQUIREMENTS
        // ...........................................................................
        if (!tasksArr.contains(EMainTask.MAINLOOP_CHECK_REQUIREMENTS))
            doNothing().when(this).checkRequirements();
        if (!tasksArr.contains(EMainTask.MAINLOOP_SLOW_DOWN_CHECK_REQS))
            doNothing().when(this).slowDownCheckReqs();

        // SERVER AND MAINLOOP_AUTHENTICATION
        // ...........................................................................
        if (!tasksArr.contains(EMainTask.MAINLOOP_CHECK_SERVER))
            doNothing().when(this).checkServer();
        if (!tasksArr.contains(EMainTask.MAINLOOP_AUTHENTICATION))
            doNothing().when(this).authentication();

        // TRACKING
        // ...........................................................................
        if (!tasksArr.contains(EMainTask.MAINLOOP_CHECK_TRACKING))
            doNothing().when(this).checkTracking();
        if (!tasksArr.contains(EMainTask.MAINLOOP_TRY_START_STOP_TRACKING))
            doNothing().when(this).tryStartStopTracking();
        if (!tasksArr.contains(EMainTask.MAINLOOP_AUTOSTART_TRACKING))
            doNothing().when(this).tryAutoStartTracking();
        if (!tasksArr.contains(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING))
            doNothing().when(this).slowDownTracking();

        // RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
        // ...........................................................................
        if (!tasksArr.contains(EMainTask.MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT))
            doNothing().when(this).releaseLocationPacketsOnTimeout();
        if (!tasksArr.contains(EMainTask.MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION))
            doNothing().when(this).releasePacketsOnRestoredLocation();

        // SENDING
        // ...........................................................................
        if (!tasksArr.contains(EMainTask.MAINLOOP_TRY_SEND_NOW))
            doNothing().when(this).trySendNow();
        if (!tasksArr.contains(EMainTask.MAINLOOP_TRY_SEND_ROUTE_VIA_NETWORK))
            doNothing().when(this).trySendRouteViaNetwork();
        if (!tasksArr.contains(EMainTask.MAINLOOP_CHECK_OLD_PACKETS))
            doNothing().when(this).checkOldPackets();
        if (!tasksArr.contains(EMainTask.MAINLOOP_SEND_OLD_PACKETS_NOW))
            doNothing().when(this).sendOldPacketsNow();

        // MAINLOOP_REMINDERS
        // ...........................................................................
        if (!tasksArr.contains(MAINLOOP_REMINDERS))
            doNothing().when(this).reminders();
//        if (!tasksArr.contains(MAINLOOP_REMINDERS_NOTIFICATION))
//            doNothing().when(this).remindersNotification();

        // DELETE OLD PACKETS
        // ...........................................................................
        if (!tasksArr.contains(EMainTask.MAINLOOP_DELETE_OLD_MSGS))
            doNothing().when(this).deleteOldMsgs();

        // UPDATE UI
        // ...........................................................................
        if (!tasksArr.contains(EMainTask.MAINLOOP_UPDATE_UI))
            doNothing().when(this).updateUi();
    }

    @Override
    public void checkRequirements() {
        MyLog.d(TAG, "\t==> checkRequirements()");
        super.checkRequirements();
    }

    @Override
    public void slowDownCheckReqs() {
        MyLog.d(TAG, "\t==> slowDownCheckReqs()");
        super.slowDownCheckReqs();
    }

    // SERVER AND MAINLOOP_AUTHENTICATION
    // ...........................................................................
    @Override
    public void checkServer() {
        MyLog.d(TAG, "\t==> checkServer()");
        super.checkServer();
    }

    @Override
    public void authentication() {
        MyLog.d(TAG, "\t==> authentication()");
        super.authentication();
    }

    // TRACKING
    // ...........................................................................
    @Override
    public void checkTracking() {
        MyLog.d(TAG, "\t==> checkTracking()");
        super.checkTracking();
    }

    @Override
    public void tryStartStopTracking() {
        MyLog.d(TAG, "\t==> tryStartStopTracking()");
        super.tryStartStopTracking();
    }

    @Override
    public void tryAutoStartTracking() {
        MyLog.d(TAG, "\t==> autoStartTracking()");
        super.tryAutoStartTracking();
    }

    @Override
    public void slowDownTracking() {
        MyLog.d(TAG, "\t==> slowDownTracking()");
        super.slowDownTracking();
    }

    // RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
    // ...........................................................................
    @Override
    public void releaseLocationPacketsOnTimeout() {
        MyLog.d(TAG, "\t==> releaseLocationPacketsOnTimeout()");
        super.releaseLocationPacketsOnTimeout();
    }

    @Override
    public void releasePacketsOnRestoredLocation() {
        MyLog.d(TAG, "\t==> releasePacketsOnRestoredLocation()");
        super.releasePacketsOnRestoredLocation();
    }

    // SENDING
    // ...........................................................................
    @Override
    public void trySendNow() {
        MyLog.d(TAG, "\t==> trySendNow()");
        super.trySendNow();
    }

    @Override
    public void trySendRouteViaNetwork() {
        MyLog.d(TAG, "\t==> trySendRouteViaNetwork()");
        super.trySendRouteViaNetwork();
    }

    @Override
    public void checkOldPackets() {
        MyLog.d(TAG, "\t==> checkOldPackets()");
        super.checkOldPackets();
    }

    @Override
    public void sendOldPacketsNow() {
        MyLog.d(TAG, "\t==> sendOldPacketsNow()");
        super.sendOldPacketsNow();
    }

    // MAINLOOP_REMINDERS
    // ...........................................................................
    @Override
    public void reminders() {
        MyLog.d(TAG, "\t==> reminders()");
        super.reminders();
    }

//    @Override
//    public void remindersNotification() {
//        MyLog.d(TAG, "\t==> remindersNotification()");
//        super.remindersNotification();
//    }

    // DELETE OLD PACKETS
    // ...........................................................................
    @Override
    public void deleteOldMsgs() {
        MyLog.d(TAG, "\t==> deleteOldMsgs()");
    }

    // UPDATE UI
    // ...........................................................................
    @Override
    public void updateUi() {
        MyLog.d(TAG, "\t==> updateUi()");
    }
}

//    public void doNothingExceptInTasks(@Nullable EMainTask... tasks) {
////        getTask(EMainTask.MAINLOOP_CHECK_REQUIREMENTS).setActive(false);
//        doNothing().when(this).checkRequirements();
//
//        // REQUIREMENTS
//        // ...........................................................................
//        getTask(EMainTask.MAINLOOP_CHECK_REQUIREMENTS).setActive(false);
//        getTask(EMainTask.MAINLOOP_SLOW_DOWN_CHECK_REQS).setActive(false);
//
//        // SERVER AND MAINLOOP_AUTHENTICATION
//        // ...........................................................................
////        getTask(EMainTask.MAINLOOP_CHECK_SERVER).setActive(false);
//        doNothing().when(this).checkServer();
//        getTask(EMainTask.MAINLOOP_AUTHENTICATION).setActive(false);
//
//        // TRACKING
//        // ...........................................................................
////        getTask(EMainTask.MAINLOOP_CHECK_TRACKING).setActive(false);
//        doNothing().when(this).checkTracking();
////        getTask(EMainTask.MAINLOOP_TRY_START_TRACKING).setActive(false);
//        doNothing().when(this).tryStartStopTracking();
//        getTask(EMainTask.MAINLOOP_AUTOSTART_TRACKING).setActive(false);
//        getTask(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING).setActive(false);
//
//        // RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
//        // ...........................................................................
//        getTask(EMainTask.RELEASE_LOCATION_PACKETS_ON_TIMEOUT).setActive(false);
//        getTask(EMainTask.MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION).setActive(false);
//
//        // SENDING
//        // ...........................................................................
////        getTask(EMainTask.MAINLOOP_TRY_SEND_NOW).setActive(false);
//        doNothing().when(this).trySendNow();
////        getTask(EMainTask.MAINLOOP_TRY_SEND_ROUTE_VIA_NETWORK).setActive(false);
//        doNothing().when(this).trySendRouteViaNetwork();
////        getTask(EMainTask.MAINLOOP_CHECK_OLD_PACKETS).setActive(false);
//        doNothing().when(this).checkOldPackets();
//        getTask(EMainTask.MAINLOOP_SEND_OLD_PACKETS_NOW).setActive(false);
//
//        // MAINLOOP_REMINDERS
//        // ...........................................................................
//        getTask(MAINLOOP_REMINDERS).setActive(false);
//        getTask(MAINLOOP_REMINDERS_NOTIFICATION).setActive(false);
//
//        // DELETE OLD PACKETS
//        // ...........................................................................
////        getTask(EMainTask.MAINLOOP_DELETE_OLD_MSGS).setActive(false);
//        doNothing().when(this).deleteOldMsgs();
//    }

