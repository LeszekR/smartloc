package smartloc.truckPhone.globals.components.taskRunner;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * Parameters for <tt>{@link LoopTask}</tt> enabling in <tt>{@link TaskRunner#enableTaskAndAdjust}</tt>.
 */
@NoArgsConstructor
@AllArgsConstructor
public final class TaskParams {

    /**
     * Will only guarantee that <tt>{@link LoopTask}</tt> is run immediately if also
     * <tt>forceRestart = true</tt>. Otherwise will be ignored and the <tt>LoopTask</tt>
     * will only be run at next call to <tt>{@link TaskRunner#runAllTasks}</tt> whenever it happens
     * - possibly after many minutes.
     */
    public boolean runOnStart = false;

    public Integer nReps = null;

    public boolean forceRestart = false;
}
