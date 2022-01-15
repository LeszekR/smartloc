package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses;

import android.location.Location;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;

public class UnitTestLocTracker extends LocTracker {

    public UnitTestLocTracker(@NonNull Config config,
                              @NotNull UtilsTime utilsTime,
                              @NonNull AppState appState,
                              @NonNull LocStorage locStorage,
                              @NonNull LocReceiver locReceiver,
                              @NonNull PositionFactory positionFactory,
                              @NonNull SchedulerMailbox schedulerMailbox,
                              @NonNull SchedulerPositionedWaitingRoom waitingRoom,
                              @NonNull Info info) {
        super(config, utilsTime, appState, locStorage, locReceiver, positionFactory, schedulerMailbox, waitingRoom, info);
    }

    /**
     * After creating spy from UnitTestLocTracker the spy's tasks array holds LoopTask-objects
     * created in UnitTestLocTracker constructor. Therefore the LoopTasks' callbacks point now
     * to UnitTestLocTracker-object's methods and its "input" field - while the spy has just
     * created its own methods and "input" field.
     * Since, obviously, we want the LoopTasks to point to the spy methods, we must first remove
     * old tasks, because they are pointing to wrong object (UnitTestLocTracker - it will not be called
     * in tests) and create LoopTasks anew so they now point to our spy's methods and its "input"
     * field.
     */
    public void reCreateSpyDependencies(@NotNull LocReceiver locReceiver) {
        assert locReceiver != null;
        locReceiver.setListener(this);
        tasks.clear();
        super.createTasks();
        super.restoreTaskParamsFromStorage();
    }

    /**
     * UnitTestLocTracker does not descend directly from TaskRunner - hence we must override here
     * with passing additional layer of class inheritance.
     */
    @Override
    protected Class<Location> getParameterClass() {
        Class clazz = getClass().getSuperclass();
        while (!clazz.equals(LocTracker.class))
            clazz = clazz.getSuperclass();

        return (Class<Location>)
                ((ParameterizedType) clazz.getGenericSuperclass())
                        .getActualTypeArguments()[0];
    }

    public void setShowProblemDialog(EShowAskTracking show) {
        this.showProblemsDialog = show;
    }

    @Override
    public ProblemArr checkProblems() {
        return super.checkProblems();
    }

    @Override
    public LoopTask getTask(@NotNull IELoopTask id) {
        return super.getTask(id);
    }

    public ArrayList<LoopTask> getTasks() {
        return tasks;
    }

    public long getLoopInterval() {
        return loopInterval;
    }
}
