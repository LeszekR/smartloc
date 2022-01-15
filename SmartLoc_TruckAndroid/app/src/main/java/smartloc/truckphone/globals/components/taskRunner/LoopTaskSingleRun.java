package smartloc.truckphone.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;

import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_active;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_nReps;

public class LoopTaskSingleRun extends LoopTask {

    public LoopTaskSingleRun(@NotNull TaskRunnerStorage storage,
                             @NotNull IELoopTask id,
                             @NotNull Runnable callback,
                             long delayInstant,
                             @Nullable Long failInterval,
                             @Nullable ILoopTaskSuccessChecker nextRunSetter,
                             long interval,
                             boolean active) {

        super(storage, id, callback, delayInstant, failInterval, nextRunSetter, false, interval, (active ? 1 : 0), active);
    }

    @Override
    public final void readParams() {
        readInterval();
        readTimeNextRun();
        active = storage.readActive(makeStorageId_active(id), active);
        nReps = storage.readNreps(makeStorageId_nReps(id), nReps);
    }

    @Override
    public final boolean hasNReps() {
        return true;
    }

    @Override
    public final void setNReps(@Nullable Integer nReps) {
        if (nReps == null)
            throw MException.get(EProdException.LOOP_TASK_NREPS_NOT_NULL, id.toString());

        if (nReps != 0 && nReps != 1)
            throw MException.get(EProdException.LOOP_TASK_NREPS_SINGLE, id.toString());

        storage.saveNreps(makeStorageId_nReps(id), nReps);
        this.nReps = nReps;
    }

    @Override
    public final void setActive(boolean active) {
        storage.saveActive(makeStorageId_active(id), active);
        this.active = active;
    }
}
