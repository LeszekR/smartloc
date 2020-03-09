package smartloc.truckPhone.globals.components.taskRunner;

import androidx.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.info.infoForPhoneUser.controller.reminders.Reminders;
import smartloc.truckPhone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckPhone.main.controller.main.mainLoop.MainLoop;


// ================================================================================================

/**
 * Class controlling calls to task that has to be performed repeatedly either forever or n-times.
 * <br>It is run by {@link TaskRunner}.
 * <br><br>
 * <tt>LoopTasks</tt> like <tt>{@link EMainTask#TRY_SEND_NOW}</tt> should try without any conditions.
 * <br>Others, e.g. - <tt>{@link Reminders}</tt> will only succeed if the app is visible. If not
 * then <tt>TaskRunner</tt> should keep <tt.nReps and <tt>tNext</tt> unchanged, otherwise after one
 * failure task like <tt>Reminders</tt> will not show when it becomes possible.
 * Those must have <tt>nextRunChecker</tt> set to <tt>{@link ILoopTaskSuccessChecker}</tt> which
 * will return <tt>true</tt> or <tt>false</tt> when asked if this task should keep running.
 * <br><br>
 * <tt>LoopTaskS</tt> that have <tt>selfSetNextRun = true</tt> must be deactivated manually or have non-null
 * <tt>nReps</tt> or they will run forever (e.g. <tt>Reminders</tt> must call <tt>setTaskNextRun()</tt>
 * in its <tt>onStart()</tt> callback).
 */
@NonNull
@AllArgsConstructor
public class LoopTask {

//    public LoopTask(
//            Enum id, boolean storeTime,
//            ILoopTaskSuccessChecker nextRunSetter, Runnable callback,
//            long interval,
//            boolean active, long timeNextRun,
//            Integer nReps){
//
//    }


    // TASK IDENTITY - IMMUTABLE FIELDS
    // =============================================================================================
    @NonNull
    public final Enum id;

    /**
     * If <tt>true</tt> - then at every run of this <tt>LoopTask</tt> its <tt>timeNextRun</tt> will
     * be saved in <tt>Storage</tt> (like <tt>{@link LocStorage}</tt>).
     * <br><br>Then it will be read from <tt>Storage</tt> at every restart of the app, guaranteeing
     * that the task will not be run earlier than planned but will be run immediately
     * after restart if its planned <tt>timeNextRun</tt> expired.
     */
    public final boolean storeTime;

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
     * becomes possible - result: will not show at all. Whereas with <tt>selfSetNextRun = true</tt>,
     * if running it is impossible (app is not visible) it will have its <tt>nReps</tt>
     * and <tt>timeNextRun</tt> left unchanged, what will qualify it to be run at each next loop
     * of <tt>{@link MainLoop}</tt> until it finally succeeds.
     * <br><br>
     * <tt>LoopTaskS</tt> that have <tt>selfSetNextRun = true</tt> must be deactivated manually or have non-null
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
     */
    @NonNull
    public final Runnable callback;


    // DYNAMIC TASK CURRENT STATUS - MUTABLE
    // =============================================================================================
    public boolean active;

    /**
     * Interval between subsequent runs of this <tt>LoopTask</tt> - in seconds
     */
    public long interval;

    /**
     * Time when this task should called again - in seconds from epoch.
     * <br><br>Should only be used together with <tt>storeTime == true</tt>.
     */
    public long timeNextRun;

    /**
     * Number of repetitions after which this task should be disabled by its parent  <tt>{@link TaskRunner}</tt>.
     */
    @Nullable
    public Integer nReps;
}
