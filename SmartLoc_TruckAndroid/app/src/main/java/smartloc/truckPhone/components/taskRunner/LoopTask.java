package smartloc.truckPhone.components.taskRunner;

import androidx.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.NonNull;

@NonNull
@AllArgsConstructor
public class LoopTask {

    @NonNull public Enum id;
    public int interval;
    public boolean active;
    @Nullable public Long timeNextRun;
    @Nullable public Integer nReps;
    public boolean storeTime;
    public boolean selfSetNextRun;
    public boolean runOnceAndRemove;
    @NonNull public Runnable callback;
}
