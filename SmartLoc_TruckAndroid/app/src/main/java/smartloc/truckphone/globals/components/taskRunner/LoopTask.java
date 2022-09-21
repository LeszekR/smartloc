package smartloc.truckphone.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import lombok.Getter;
import lombok.NonNull;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;

import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_interval;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_timeNextRun;


/**
 * Class controlling calls to task that has to be performed repeatedly either forever or n-times.
 * <br>It is run by {@link TaskRunner}.
 * <br><br>
 * Some <tt>LoopTasks</tt> should try without any conditions
 * <br>EXAMPLE: {@link EMainTask#MAINLOOP_TRY_SEND_NOW} is called every minute, if failed the previous time
 * packets will return to {@link smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox}
 * and will be send again next time around.
 * <br><br>
 * Others, should try until successfully performed.
 * <br>EXAMPLE: {@link Reminders}. It will only succeed if the app is visible. If not
 * then <tt>TaskRunner</tt> should keep <tt>nReps</tt> and <tt>tNext</tt> unchanged, otherwise after one
 * failure task like <tt>Reminders</tt> will not show when it becomes possible.
 * Those must have <tt>nextRunChecker</tt> set to <tt>{@link ILoopTaskSuccessChecker}</tt> which
 * will return <tt>true</tt> or <tt>false</tt> when asked if this task should keep running.
 * <br><br>
 * <tt>LoopTaskS</tt> that have <tt>selfSetNextRun=true</tt> must be deactivated manually or have non-null
 * <tt>nReps</tt> or they will run forever (e.g. <tt>Reminders</tt> must call <tt>setTaskNextRun()</tt>
 * in its <tt>onStart()</tt> callback).
 */
@NonNull
public abstract class LoopTask {

    LoopTask(
            @NotNull TaskRunnerStorage storage,
            @NotNull IELoopTask id,
            @NotNull Runnable callback,
            long delayInstant,
            @Nullable Long failedInterval,
            @Nullable ILoopTaskSuccessChecker nextRunSetter,
            boolean permanent,
            long interval,
            @Nullable Integer nReps,
            boolean active) {

        if ((failedInterval == null) != (nextRunSetter == null))
            throw MException.get(EProdException.LOOP_TASK_RUNSETTER_OR_FAILINTERVAL_NULL, getClass().getSimpleName() + "/" + this.hashCode());

        this.storage = storage;
        this.id = id;
        this.callback = callback;
        this.delayInstant = delayInstant;
        this.failedInterval = failedInterval;
        this.nextRunSetter = nextRunSetter;
        this.permanent = permanent;

        this.interval = interval;
        this.nReps = nReps;
        this.active = active;

        this.timeNextRun = 0;
        successInterval = interval;
    }


    /**
     * TASK IDENTITY - IMMUTABLE FIELDS
     */
    // ==============================================================================================
    @NotNull
    protected final TaskRunnerStorage storage;

    @NotNull
    public final IELoopTask id;

    /**
     * <tt>Runnable</tt> which will be run when this <tt>LoopTask</tt> is active.
     * <br><br>If the <tt>callback</tt> needs some input data then the input must be set  prior to
     * calling <tt>callback</tt> in <tt>input</tt> variable of this <tt>LoopTask's</tt> parent
     * <tt>{@link TaskRunner}</tt>.
     * <br><br>The <tt>callback</tt> must then get the <tt>input</tt> from its parent <tt>TaskRunner</tt>
     * by itself. (This could be simplified with <tt>Java.callables</tt> but is impossible on old
     * versions of Android with low Java versions. Therefore we stick to old solution here.)
     * <br><br>The <tt>callback</tt> must support <tt>input=null</tt>
     * <br><br>
     */
    @NotNull
    public final Runnable callback;

    protected final long delayInstant;

    /**
     * <tt>LoopTask</tt>s with <tt>nextRunSetter</tt> can fail.
     * {@link TaskRunner} should then
     * try running such task frequently until the task succeeds - with interval =
     * {@link Config#INTERVAL_FAILED_TASK_COMMON}. Once such task succeeds its <tt>interval</tt> should be
     * restored to its originally intended one (i.e. <tt>successInterval</tt>) - at which such task
     * should run as long as it succeeds.
     * <br><br>
     * EXAMPLES:
     * <ul>
     * <li>{@link EMainTask#MAINLOOP_REMINDERS} : it will only succeed if the app is visible. If not
     * then <tt>TaskRunner</tt> should keep <tt>nReps</tt> unchanged, otherwise after one
     * failure task like <tt>Reminders</tt> will not show when it becomes possible.
     * Those must have <tt>nextRunChecker</tt> set to <tt>{@link ILoopTaskSuccessChecker}</tt> which
     * will return <tt>true</tt> or <tt>false</tt> when asked if this task should keep running.</li>
     * <li>{@link EMainTask#MAINLOOP_SEND_OLD_PACKETS_NOW} : it will only succeed if network is available,
     * if not, <tt>TaskRunner</tt> should keep trying every <tt>INTERVAL_BASE</tt>. When it succeeds
     * the task's <tt>interval</tt> should be restored to its original one (like 24 hrs - see {@link smartloc.truckphone.globals.configuration.Config}).</li>
     * </ul>
     * <br>
     * See: {@link ILoopTaskSuccessChecker} implementations - objects that determine whether their
     * <tt>LoopTasks</tt> successfully performed their goals.
     * <br><br>
     */
    public final long successInterval;

    /** Interval which will be set as <tt>LoopTask.interval</tt> when its <tt>SuccessChecker</tt>
     * returns task failure - as a result the <tt>LoopTask</tt> should speed-up to try and
     * perform its duty as soon as possible.
     * <br><br>Especially important for <tt>LoopTasks</tt>
     * with long <tt>intervals</tt> like one hour or so, also when the app is waiting for the
     * user to take corrective action - like turn on gps for message or position report.<br><br> */
    @Nullable public final Long failedInterval;

    /**
     * Some <tt>LoopTaskS</tt> should try and run repeatedly, no matter whether conditions necessary for
     * them to run are fulfilled.
     * <br>Example: <tt>{@link EMainTask#MAINLOOP_TRY_SEND_NOW}</tt>.
     * <br><br>
     * Others should only decrement their <tt>nReps</tt> and/or reset <tt>timeNextRun</tt>
     * if they were successfully run.
     * <br>Example: <tt>{@link Reminders}</tt>.
     * <br><tt>Reminders</tt> can only succeed if the app is visible - if not then
     * <tt>TaskRunner</tt> should keep this tasks's <tt>nReps</tt> and <tt>tNext</tt> unchanged.
     * Otherwise if its first attempt fails it will deactivate and will not show when it finally
     * becomes possible - result: will not show at all. Whereas with <tt>selfSetNextRun=true</tt>,
     * if running it is impossible (app is not visible) it will have its <tt>nReps</tt>
     * and <tt>timeNextRun</tt> left unchanged, what will qualify it to be run at each next loop
     * of <tt>{@link MainLoop}</tt> until it finally succeeds.
     * <br><br>
     * <tt>LoopTasks</tt> that have <tt>selfSetNextRun=true</tt> must be deactivated manually or have non-null
     * <tt>nReps</tt> or they will run forever (e.g. <tt>Reminders</tt> must call <tt>setTaskNextRun()</tt>
     * in its <tt>onStart()</tt> callback).
     */
    // TODO 9: make sure MAINLOOP_REMINDERS call mainLoop.setTaskNextRun() in its onStart()

    @Nullable
    public final ILoopTaskSuccessChecker nextRunSetter;
    /**
     * If <tt>true</tt> - then this <tt>LoopTask</tt> must ALWAYS run when the app runs.
     * <br>Hence it is illegal to try and disableAutoActivation this task.
     * <br><br>
     * EXAMPLES:
     * <ul>
     *     <li>{@link EMainTask#MAINLOOP_CHECK_REQUIREMENTS}</li>
     *     <li>{@link EMainTask#MAINLOOP_CHECK_OLD_PACKETS}</li>
     *     <li>...etc</li>
     * </ul>
     */

    public final boolean permanent;


    /**
     * DYNAMIC CURRENT TASK STATUS - MUTABLE
     */
    // ==============================================================================================
    /**
     * Interval between subsequent runs of this <tt>LoopTask</tt> - in seconds
     */
    @Getter
    protected long interval;

    /**
     * Number of repetitions after which this task should be disabled by its parent  <tt>{@link TaskRunner}</tt>.
     */
    @Nullable
    @Getter
    protected Integer nReps;

    @Getter
    protected boolean active;

    /**
     * Time when this task should run called again - in seconds from epoch.
     * <br><br>Should only be used together with <tt>storeTime=true</tt>.
     */
    @Getter
    protected long timeNextRun;


    /**
     * SET SINGLE TASK FOR NEXT RUN AND STORE ITS STATE IN STORAGE
     */
    // =============================================================================================
    public abstract void readParams();

    public abstract void setActive(boolean active);

    public abstract boolean hasNReps();

    public abstract void setNReps(@Nullable Integer nReps);

    public void setInterval(long interval) {
        if (interval < delayInstant)
            throw MException.get(EProdException.BAD_TASK_INTERVAL_TOO_SHORT, "(task: " + id + ")");

        storage.saveInterval(makeStorageId_interval(id), interval);
        this.interval = interval;
    }

    // TODO 9: make nextTimeRun independent of TimeZone
    public void setTimeNextRun(long timeNextRun) {
        // TODO 9: uncomment this if long-interval tasks are to run approx at time calculated with full
        //  interval. Otherwise, when loopInterval is shorter, they will always be called one
        //  loopInerval earlier - since they will be called once they fall into interval-window, and
        //  since every runAllTasks() takes a chunk of time, when their time comes close their
        //  timeNextRun is always earlier than the TaskRunnerEngine n-th tick from their last run
        //  calculated as number the task's interval divided by loopIntervals.
        //  BEWARE: this will break many tests, since scenarios calculated there will change (long-interval
        //  tasks will be called later than now).
//        timeNextRun +=  task.interval * config.TASK_INTERVAL_MAX_EXTENSION;

        storage.saveTimeNextRun(makeStorageId_timeNextRun(id), timeNextRun);
        this.timeNextRun = timeNextRun;
    }

    protected void readTimeNextRun() {
        timeNextRun = storage.readTimeNextRun(makeStorageId_timeNextRun(id));
    }

    protected void readInterval() {
        interval = storage.readInterval(makeStorageId_interval(id), interval);
    }
}
