package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;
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
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;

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
     * to InstrTestMainLoop-object's methods and its "input" field - while the spy has just
     * created its own methods and "input" field.
     * Since, obviously, we want the LoopTasks to point to the spy methods, we must first remove
     * old tasks, because they are pointing to wrong object (InstrTestMainLoop - it will not be called
     * in tests) and create LoopTasks anew so they now point to our spy's methods and its "input"
     * field.
     */
    @Override
    public void createTasks() {
        tasks.clear();
        super.createTasks();
    }
}
