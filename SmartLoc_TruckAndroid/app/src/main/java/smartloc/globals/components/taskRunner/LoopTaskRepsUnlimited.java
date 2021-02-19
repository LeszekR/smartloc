package smartloc.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.configuration.Config;

import static smartloc.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_active;

public class LoopTaskRepsUnlimited extends LoopTask {

    public LoopTaskRepsUnlimited(@NotNull TaskRunnerStorage storage,
                                 @NotNull Config config,
                                 @NotNull IELoopTaskId id,
                                 @Nullable ILoopTaskSuccessChecker nextRunSetter,
                                 @NotNull Runnable callback,
                                 long interval, boolean active) {

        super(storage, config, id, false, nextRunSetter, callback, interval, null, active);
    }

    @Override
    public final void readParams() {
        readInterval();
        readTimeNextRun();
        active = storage.readActive(makeStorageId_active(id));
    }

    @Override
    public final boolean hasNReps() {
        return false;
    }

    @Override
    public final void setNReps(@Nullable Integer nReps) {
        throw MException.get(EProdException.LOOP_TASK_UNLIMITED_NREPS_NOT_ALLOWED, id.toString());
    }

    @Override
    public final void setActive(boolean active) {
        storage.saveActive(makeStorageId_active(id), active);
        this.active = active;
    }
}
