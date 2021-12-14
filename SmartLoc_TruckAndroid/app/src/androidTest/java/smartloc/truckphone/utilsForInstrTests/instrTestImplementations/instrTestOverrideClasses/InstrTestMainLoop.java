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
}
