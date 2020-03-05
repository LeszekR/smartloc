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

    /**
     * If not <tt>null</tt> will set <tt>{@link LoopTask}.nReps</tt>
     * <br><br>Will only work if either:
     * <br>- <tt>forceRestart = true</tt></li>
     * <br>- or {@link LoopTask} to set is not active.</li>
     */
    public Integer nReps = null;

    /**
     * If <tt>true</tt> will make
     * <ul>
     *     <li><tt>{@link TaskRunner}</tt> restart the <tt>{@link LoopTask}</tt> no matter whether
     *      it was already active or not,</li>
     *     <li><tt>runOnStart</tt> and <tt>nReps</tt> take their effect (they will not work with
     *     <tt>forceRestart = false).</tt></li>
     * </ul>
     */
    public boolean forceRestart = false;
}
