package smartloc.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.configuration.Config;

import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_active;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_nReps;

public class LoopTaskRepsLimited extends LoopTask {

    public LoopTaskRepsLimited(@NotNull StorageBase storage,
                               @NotNull Config config,
                               @NotNull Enum<?> id,
                               @Nullable ILoopTaskSuccessChecker nextRunSetter,
                               @NotNull Runnable callback,
                               long interval,
                               @NotNull Integer nReps,
                               boolean active) {

        super(storage, config, id, false, nextRunSetter, callback, interval, nReps, active);
    }

    @Override
    public void readParams() {
        readInterval();
        readTimeNextRun();
        active = storage.readBool(makeStorageId_active(id));
        nReps = storage.readInt(makeStorageId_nReps(id));
    }

    @Override
    public boolean hasNReps() {
        return true;
    }

    @Override
    public void setNReps(@Nullable Integer nReps) {
        if (nReps == null)
            throw MException.get(EProdException.LOOP_TASK_NREPS_NOT_NULL, id.toString());

        storage.commitInt(makeStorageId_nReps(id), nReps);
        this.nReps = nReps;
    }

    @Override
    public void setActive(boolean active) {
        storage.commitBool(makeStorageId_active(id), active);
        this.active = active;
    }
}
