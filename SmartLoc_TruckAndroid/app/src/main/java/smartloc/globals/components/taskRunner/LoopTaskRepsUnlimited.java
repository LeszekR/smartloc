package smartloc.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.configuration.Config;

import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_active;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_interval;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_timeNextRun;

public class LoopTaskRepsUnlimited extends LoopTask {

    public LoopTaskRepsUnlimited(@NotNull StorageBase storage,
                                 @NotNull Config config,
                                 @NotNull Enum<?> id,
                                 @Nullable ILoopTaskSuccessChecker nextRunSetter,
                                 @NotNull Runnable callback,
                                 long interval, boolean active) {

        super(storage, config, id, false, nextRunSetter, callback, interval, null, active);
    }

    @Override
    public void readParams() {
        active = storage.readBool(makeStorageId_active(id));
        interval = storage.readLong(makeStorageId_interval(id));
        timeNextRun = storage.readLong(makeStorageId_timeNextRun(id));
    }

    @Override
    public boolean hasNReps() {
        return false;
    }

    @Override
    public void setNReps(@Nullable Integer nReps) {
        throw MException.get(EProdException.LOOP_TASK_UNLIMITED_NREPS_NOT_ALLOWED, id.toString());
    }

    @Override
    public void setActive(boolean active) {
        storage.commitBool(makeStorageId_active(id), active);
        this.active = active;
    }
}
