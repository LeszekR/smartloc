package smartloc.truckPhone.components.taskRunner;

import androidx.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.NonNull;

@NonNull
@AllArgsConstructor
public abstract class LoopTask {

    public String taskName;
    public int interval;
    public boolean isActive;
    public long timeNextRun;
    @Nullable public Integer nReps;
    public boolean storeTime;

    public abstract void runTask();
}
