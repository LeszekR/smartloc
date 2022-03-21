 package smartloc.truckphone.globals.components.taskRunner;

 import lombok.AllArgsConstructor;
 import lombok.NoArgsConstructor;
 import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
 import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;

 /**
 * Parameters for <tt>{@link LoopTask}</tt> enabling in <tt>{@link TaskRunner#enableTask}</tt>.
 */
@AllArgsConstructor
@NoArgsConstructor
public final class TaskEnableParams {

//    @Contract("_, !null, false -> fail")
//    public TaskEnableParams(boolean runOnStart, @Nullable Integer nReps, boolean taskRestart) {
//        if (nReps != null && !taskRestart)
//            throw MException.get(EProdException.BAD_TASK_ENABLE_PARAMS, "TaskEnableParams");
//        this.runOnStart = runOnStart;
//        this.nReps = nReps;
//        this.taskRestart = taskRestart;
//    }

    /**
     * Only with <tt>taskRestart=true</tt> will guarantee that <tt>{@link LoopTask}</tt> is called
     * immediately.
     * <br><br>Otherwise will be ignored and the <tt>LoopTask</tt> will only be called at the next
     * call to <tt>{@link TaskRunner#runAllTasks}</tt> whenever it happens - possibly after many minutes.
     * <br><br>
     */
    public boolean runOnStart = false;

    /**
     * Allowed only for <tt>{@link LoopTask}s</tt> with non-null <tt>nReps</tt>.
     * <br>If used on <tt>LoopTask</tt> with <tt>nReps=null</tt> will throw exception.
     * <br><br>
     *     If not <tt>null</tt> will set <tt>LoopTask.nReps</tt>
     * <br><br>
     *     Will only work if either:
     * <ul><li><tt>taskRestart = true</tt></li>
     * <li>or <tt>LoopTask</tt> to set is not active at this moment.</li>
     * </ul>
     * <br>
     */
    public Integer nReps = null;

    /**
     * If <tt>true</tt> will make
     * <ul>
     *     <li><tt>{@link TaskRunner}</tt> restart the <tt>{@link LoopTask}</tt> no matter whether
     *      it was already active or not,</li>
     *     <li><tt>runOnStart</tt> and <tt>nReps</tt> take their effect (they will not work with
     *     <tt>taskRestart = false).</tt></li>
     * </ul>
     * <br>
     * EXAMPLE use-cases:
     * <ul>
     *    <li><tt>true</tt> - for {@link EMainTask#MAINLOOP_SLOW_DOWN_CHECK_REQS} which can possibly be running
     *    now, having been started with some nReps previously and some nReps have been used-up by now,
     *    but we want to extend fast requirement-checking (restart it from scratch) with full nReps again.
     *    One possible scenario: some time ago we received new fast-tracking request from server and
     *    tracking has been running at short intervals since, but now we receive fast-tracking request again
     *    and we want to extend fast-tracking action for its full duration instead of letting it end
     *    after period planned when it was started for the first time.</li>
     *    <li><tt>false</tt> - for {@link EMainTask#MAINLOOP_REMINDERS} which has been started already and will
     *    show to the user every hour, and {@link MainLoop#checkRequirements()} (called every minute) finds the same set of
     *    problems as before and tries to start <tt>Reminder</tt> - then <tt>false</tt> here will stop
     *    <tt>Reminder</tt> from being displayed every minute leaving it to run at its own interval (1 hr);
     *    whereas the moment <tt>checkRequirements</tt> discovers new set of problems it can pass <tt>true</tt>
     *    here which will make Reminder display immediately with new set of problems.</li>
     * </ul>
     */
    public boolean taskRestart = false;
}
