package smartloc.globals.components.taskRunner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import lombok.Getter;
import lombok.NonNull;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.model.StorageBase;
import smartloc.info.infoForPhoneUser.controller.reminders.Reminders;
import smartloc.main.controller.main.mainLoop.EMainTask;
import smartloc.main.controller.main.mainLoop.MainLoop;

import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_active;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_interval;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_nReps;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_timeNext;


/**
 * Class controlling calls to task that has to be performed repeatedly either forever or n-times.
 * <br>It is run by {@link TaskRunner}.
 * <br><br>
 * Some <tt>LoopTasks</tt> should try without any conditions
 * <br>EXAMPLE: {@link EMainTask#TRY_SEND_NOW} .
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
public class LoopTask {

    public LoopTask(
            @NotNull StorageBase storage,
            @NotNull Enum<?> id,
            boolean permanent,
            @Nullable ILoopTaskSuccessChecker nextRunSetter,
            @NotNull Runnable callback,
            boolean active,
            long interval,
            long timeNextRun,
            @Nullable Integer nReps) {

        this.storage = storage;
        this.id = id;
        this.permanent = permanent;
        this.nextRunSetter = nextRunSetter;
        this.callback = callback;
        this.active = active;
        this.interval = interval;
        this.timeNextRun = timeNextRun;
        this.nReps = nReps;

        successInterval = interval;
    }

    /**
     * TASK IDENTITY - IMMUTABLE FIELDS
     */
    // ==============================================================================================
    @NotNull
    private final StorageBase storage;

    @NotNull
    public final Enum<?> id;

    /**
     * If <tt>true</tt> - then this <tt>LoopTask</tt> must ALWAYS run when the app runs.
     * <br>Hence it is illegal to try and disable this task.
     * <br><br>
     * EXAMPLES:
     * <ul>
     *     <li>{@link EMainTask#CHECK_REQUIREMENTS}</li>
     *     <li>{@link EMainTask#CHECK_OLD_PACKETS}</li>
     *     <li>...etc</li>
     * </ul>
     */
    public final boolean permanent;

    /**
     * Some <tt>LoopTaskS</tt> should try and run repeatedly, no matter whether conditions necessary for
     * them to run are fulfilled.
     * <br>Example: <tt>{@link EMainTask#TRY_SEND_NOW}</tt>.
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
    // TODO make sure REMINDERS call mainLoop.setTaskNextRun() in its onStart()
    @Nullable
    public final ILoopTaskSuccessChecker nextRunSetter;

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

    /**
     * <tt>LoopTask</tt>s with <tt>nextRunSetter</tt> can fail.
     * {@link TaskRunner} should then
     * try running such task frequently until the task succeeds - with interval
     * {@link smartloc.globals.configuration.Config#INTERVAL_BASE}. Once such task succeeds its
     * <tt>interval</tt> should be restored to its originally intended one (i.e. <tt>successInterval</tt>)
     * - at which such task should run as long as it succeeds.
     * <br><br>
     * EXAMPLES:
     * <ul>
     * <li>{@link EMainTask#REMINDER} : it will only succeed if the app is visible. If not
     * then <tt>TaskRunner</tt> should keep <tt>nReps</tt> unchanged, otherwise after one
     * failure task like <tt>Reminders</tt> will not show when it becomes possible.
     * Those must have <tt>nextRunChecker</tt> set to <tt>{@link ILoopTaskSuccessChecker}</tt> which
     * will return <tt>true</tt> or <tt>false</tt> when asked if this task should keep running.</li>
     * <li>{@link EMainTask#SEND_OLD_PACKETS_NOW} : it will only succeed if network is available,
     * if not, <tt>TaskRunner</tt> should keep trying every <tt>INTERVAL_BASE</tt>. When it succeeds
     * the task's <tt>interval</tt> should be restored to its original one (like 24 hrs - see {@link smartloc.globals.configuration.Config}).</li>
     * </ul>
     * <br>
     * See: {@link ILoopTaskSuccessChecker} implementations - objects that determine whether their
     * <tt>LoopTasks</tt> successfully performed their goals.
     * <br><br>
     */
    public final long successInterval;


    /**
     * DYNAMIC CURRENT TASK STATUS - MUTABLE
     */
    // ==============================================================================================
    @Getter private boolean active;

    /**
     * Interval between subsequent runs of this <tt>LoopTask</tt> - in seconds
     */
    @Getter private long interval;

    /**
     * Time when this task should run called again - in seconds from epoch.
     * <br><br>Should only be used together with <tt>storeTime=true</tt>.
     */
    @Getter private long timeNextRun;

    /**
     * Number of repetitions after which this task should be disabled by its parent  <tt>{@link TaskRunner}</tt>.
     */
    @Nullable
    @Getter private Integer nReps;


    /**
     * SET SINGLE TASK FOR NEXT RUN AND STORE ITS STATE IN STORAGE
     */
    // =============================================================================================
    public void setActive(boolean active) {
        if (this.permanent && !active)
            throw MException.get(EProdException.FORBIDDEN_DISABLE_PERMANENT_TASK, id.toString());

        if (this.permanent)
            return;

        storage.commitBool(makeStorageId_active(this), active);
        this.active = active;
    }

    public void setNReps(@Nullable Integer nReps) {
        if (this.nReps == null && nReps != null)
            throw MException.get(EProdException.LOOP_TASK_NREPS_NULL, id.toString());

        if (permanent && nReps != null)
            throw MException.get(EProdException.FORBIDDEN_NREPS_PERMANENT_TASK, "(task: " + this.id + ")", id.toString());

        storage.commitInt(makeStorageId_nReps(this), nReps == null ? -1 : nReps);
        this.nReps = nReps;
    }

    public void setInterval(long interval) {
        storage.commitLong(makeStorageId_interval(this), interval);
        this.interval = interval;
    }

    // TODO make nextTimeRun independent of TimeZone
    public void setTimeNextRun(long timeNextRun) {
        // TODO uncomment this if long-interval tasks are to run approx at time calculated with full
        //  interval. Otherwise, when loopInterval is shorter, they will always be called one
        //  loopInerval earlier - since they will be called once they fall into interval-window, and
        //  since every runAllTasks() takes a chunk of time, when their time comes close their
        //  timeNextRun is always earlier than the TaskRunnerEngine n-th tick from their last run
        //  calculated as number the task's interval divided by loopIntervals.
        //  BEWARE: this will break many tests, since scenarios calculated there will change (long-interval
        //  tasks will be called later than now).
//        timeNextRun +=  task.interval * config.TASK_INTERVAL_MAX_EXTENSION;

        storage.commitLong(makeStorageId_timeNext(this), timeNextRun);
        this.timeNextRun = timeNextRun;
    }

    public void readParams() {
        active = storage.readBool(makeStorageId_active(this));
        interval = storage.readLong(makeStorageId_interval(this));
        timeNextRun = storage.readLong(makeStorageId_timeNext(this));

        int nRepsStored = storage.readInt(makeStorageId_nReps(this));
        nReps = nRepsStored == -1 ? null : nRepsStored;
    }
}
