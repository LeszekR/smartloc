package smartloc.truckphone.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.configuration.Config;

import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_active;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_nReps;

public class LoopTaskRepsLimited extends LoopTask {

    public LoopTaskRepsLimited(@NotNull TaskRunnerStorage storage,
                               @NotNull Config config,
                               @NotNull IELoopTask id,
                               @Nullable ILoopTaskSuccessChecker nextRunSetter,
                               @NotNull Runnable callback,
                               long interval,
                               @NotNull Integer nReps,
                               boolean active) {

        super(storage, config, id, false, nextRunSetter, callback, interval, nReps, active);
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

        storage.saveNreps(makeStorageId_nReps(id), nReps);
        this.nReps = nReps;
    }

    @Override
    public final void setActive(boolean active) {
        storage.saveActive(makeStorageId_active(id), active);
        this.active = active;
    }
}
