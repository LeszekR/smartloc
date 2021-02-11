package smartloc.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.configuration.Config;

import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_interval;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_timeNextRun;

public class LoopTaskPermanent extends LoopTask {

    public LoopTaskPermanent(@NotNull StorageBase storage,
                             @NotNull Config config,
                             @NotNull Enum<?> id,
                             @Nullable ILoopTaskSuccessChecker nextRunSetter,
                             @NotNull Runnable callback,
                             long interval) {

        super(storage, config, id, true, nextRunSetter, callback, interval, null, true);
    }

    @Override
    public void readParams() {
        interval = storage.readLong(makeStorageId_interval(id));
        timeNextRun = storage.readLong(makeStorageId_timeNextRun(id));
    }

    @Override
    public boolean hasNReps() {
        return false;
    }

    @Override
    public void setNReps(@Nullable Integer nReps) {
        throw MException.get(EProdException.FORBIDDEN_PERMANENT_TASK_TOGGLE_NREPS, "(task: " + this.id + ")", id.toString());
    }

    @Override
    public void setActive(boolean active) {
        throw MException.get(EProdException.FORBIDDEN_PERMANENT_TASK_TOGGLE_ACTIVE, id.toString());
    }
}
