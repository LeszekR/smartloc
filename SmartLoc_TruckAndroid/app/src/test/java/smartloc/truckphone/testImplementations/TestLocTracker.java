package smartloc.truckphone.testImplementations;

import android.location.Location;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;

public class TestLocTracker extends LocTracker {

    public TestLocTracker(@NonNull Config config,
                          @NotNull UtilsTime utilsTime,
                          @NonNull AppState appState,
                          @NonNull LocStorage locStorage,
                          @NonNull LocProvider locProvider,
                          @NonNull PositionFactory positionFactory,
                          @NonNull SchedulerMailbox schedulerMailbox,
                          @NonNull SchedulerPositionedWaitingRoom waitingRoom,
                          @NonNull Info info) {
        super(config, utilsTime, appState, locStorage, locProvider, positionFactory, schedulerMailbox, waitingRoom, info);
    }

    // TestLocTracker does not descend directly from TaskRunner - hence we must override here
    // with passing additional layer of class inheritance.
    @Override
    protected Class<Location> getParameterClass() {
        Class clazz = getClass().getSuperclass();
        while (!clazz.equals(LocTracker.class))
            clazz = clazz.getSuperclass();

        return (Class<Location>)
                ((ParameterizedType) clazz.getGenericSuperclass())
                        .getActualTypeArguments()[0];
    }

    public ArrayList<LoopTask> getTasks() {
        return tasks;
    }

    @Override
    public LoopTask getTask(@NotNull IELoopTask id){
        return super.getTask(id);
    }
}
