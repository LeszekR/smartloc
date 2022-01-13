package smartloc.truckphone.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;

public class LoopTaskPermanent extends LoopTask {

    public LoopTaskPermanent(@NotNull TaskRunnerStorage storage,
                             @NotNull IELoopTask id,
                             @NotNull Runnable callback,
                             long delayInstant,
                             @Nullable Long failInterval,
                             @Nullable ILoopTaskSuccessChecker nextRunSetter,
                             long interval) {

        super(storage, id, callback, delayInstant, failInterval, nextRunSetter, true, interval, null, true);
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
        if (!active)
            throw MException.get(EProdException.FORBIDDEN_PERMANENT_TASK_TOGGLE_ACTIVE, id.toString());
    }
}
