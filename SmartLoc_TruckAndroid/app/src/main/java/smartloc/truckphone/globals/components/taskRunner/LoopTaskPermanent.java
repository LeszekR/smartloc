package smartloc.truckphone.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.configuration.Config;

public class LoopTaskPermanent extends LoopTask {

    public LoopTaskPermanent(@NotNull TaskRunnerStorage storage,
                             @NotNull Config config,
                             @NotNull IELoopTask id,
                             @Nullable ILoopTaskSuccessChecker nextRunSetter,
                             @NotNull Runnable callback,
                             long interval) {

        super(storage, config, id, true, nextRunSetter, callback, interval, null, true);
    }

    @Override
    public final void readParams() {
        readInterval();
        readTimeNextRun();
    }

    @Override
    public final boolean hasNReps() {
        return false;
    }

    @Override
    public final void setNReps(@Nullable Integer nReps) {
        throw MException.get(EProdException.FORBIDDEN_PERMANENT_TASK_TOGGLE_NREPS, "(task: " + this.id + ")", id.toString());
    }

    @Override
    public final void setActive(boolean active) {
        throw MException.get(EProdException.FORBIDDEN_PERMANENT_TASK_TOGGLE_ACTIVE, id.toString());
    }
}
