package smartloc.truckphone.globals.components.taskRunner;


import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;


// TODO 9: correct the docs moved here from TaskRunner
/**
 * Necessary to properly adjust <tt>interval</tt> if given {@link TaskRunner} implementation runs
 * any non-permament {@link LoopTask}s that do not automatically disableAutoActivation (check out Example below).
 * <br>
 * Such implementation must run specific checks on <tt>{@link LoopTask}s</tt> that only should
 * be active if some special conditions are satisfied.
 * <br>
 * Each such <tt>LoopTask</tt> must implement <tt>{@link ILoopTaskSuccessChecker}</tt> or
 * <tt>Exception</tt> will be thrown at runtime.
 * <br>
 * <tt>TaskRunner</tt> implementation should call <tt>{@link LoopTask#setActive(boolean)}</tt>
 * on each <tt>LoopTask</tt> whose {@link ILoopTaskSuccessChecker#hasSuccess(IELoopTask)} returns <tt>true</tt>,
 * what means that this <tt>LoopTask</tt> is not finished and should be enabled.
 * <br><br>
 * IMPORTANT:
 * <br>Do NOT call <tt>TaskRunner.enableTask()</tt> to activate such task since this
 * will result in circular call error, because <tt>enableUnfinishedTasks</tt> is called
 * in <tt>InputadjustEngineSpeedIfShould()</tt>.
 * <br><br>
 * Necessary to:
 * <ul>
 *     <li>on app restart enable <tt>{@link LoopTask}s</tt> that depend on conditions other
 *     than their <tt>LoopTask's</tt> parameters,</li>
 *     <li>properly adjust <tt>interval</tt> if given implementation runs <tt>LoopTasks</tt>
 *     that do not automatically enable while they are added to <tt>tasks</tt> array.</li>
 * </ul>
 * <br>
 *     Leave unimplemented if redundant for given implementation.
 * <br><br>
 *     Example:Main<br><tt>{@link LocTracker}<tt> - must check whether <tt>{@link SchedulerPositionedWaitingRoom}</tt>
 * is not empty - and if so then must enable  </tt>RELEASE_PACKETS_WITH_POSITION</tt>  task.
 * This can happen if the app was killed while some <tt>Packets</tt> were waiting for fresh
 * <tt>Location</tt>.
 */
public interface ILoopTaskSuccessChecker {

    public boolean hasSuccess(IELoopTask id);
}
