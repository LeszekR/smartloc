package smartloc.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.configuration.Config;

import static smartloc.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_active;
import static smartloc.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_nReps;

public class LoopTaskSingleRun extends LoopTask {

    public LoopTaskSingleRun(@NotNull TaskRunnerStorage storage,
                             @NotNull Config config,
                             @NotNull IELoopTaskId id,
                             @Nullable ILoopTaskSuccessChecker nextRunSetter,
                             @NotNull Runnable callback,
                             long interval, boolean active) {

        super(storage, config, id, false, nextRunSetter, callback, interval, 0, active);
    }

    @Override
    public final void readParams() {
        readInterval();
        readTimeNextRun();
        active = storage.readActive(makeStorageId_active(id));
        nReps = storage.readNreps(makeStorageId_nReps(id));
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
