package smartloc.truckPhone.components.taskRunner;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * Parameters for <tt>{@link LoopTask}</tt> enabling in <tt>{@link TaskRunner#enableTask}</tt>.
 */
@NoArgsConstructor
@AllArgsConstructor
public final class TaskParams {

    public boolean runOnStart = false;
    public Integer nReps = null;
    public boolean forceRestart = false;
}
