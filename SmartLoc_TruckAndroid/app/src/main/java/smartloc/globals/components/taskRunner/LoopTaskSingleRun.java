package smartloc.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.configuration.Config;

import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_active;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_interval;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_nReps;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_timeNextRun;

public class LoopTaskSingleRun extends LoopTask {

    public LoopTaskSingleRun(@NotNull StorageBase storage,
                             @NotNull Config config,
                             @NotNull Enum<?> id,
                             @Nullable ILoopTaskSuccessChecker nextRunSetter,
                             @NotNull Runnable callback,
                             long interval, boolean active) {

        super(storage, config, id, false, nextRunSetter, callback, interval, 0, active);
    }

    @Override
    public void readParams() {
        active = storage.readBool(makeStorageId_active(id));
        interval = storage.readLong(makeStorageId_interval(id));
        timeNextRun = storage.readLong(makeStorageId_timeNextRun(id));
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

        if (nReps != 0 && nReps != 1)
            throw MException.get(EProdException.LOOP_TASK_NREPS_SINGLE, id.toString());

        storage.commitInt(makeStorageId_nReps(id), nReps);
        this.nReps = nReps;
    }

    @Override
    public void setActive(boolean active) {
        storage.commitBool(makeStorageId_active(id), active);
        this.active = active;
    }
}
