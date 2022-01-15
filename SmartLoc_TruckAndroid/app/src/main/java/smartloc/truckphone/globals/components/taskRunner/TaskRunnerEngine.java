package smartloc.truckphone.globals.components.taskRunner;

import android.location.Location;
import android.location.LocationManager;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Timer;

import lombok.Setter;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.testTools.MyLog.cleanName;


/**
 * Timer for <tt>{@link TaskRunner}</tt> whose purpose is to call its <tt>runListenerTasks()</tt> at
 * regular intervals.
 * <br><tt>TaskRunnerEngine.runListenerTasks()</tt> calls its <tt>TaskRunner.runAllTaks()</tt>
 * which runs its <tt>{@link LoopTask}s</tt>.
 * <br><br>Implementation must contain instance of class capable of timing regular calls:
 * <ul>
 *     <li>For <tt>TaskRunners</tt> parametrised with <tt>{@link Void}</tt> it does not supply
 * any value but calls <tt>runListenerTasks(null)</tt>.
 *          <br>Example: <tt>{@link Timer}</tt>.</li>
 *     <li>For <tt>TaskRunners</tt> parametrised with some data-carrying type (e.g. <tt>{@link Location}</tt>)
 *          it must supply the value, e.g.: <tt>runListenerTasks(location)</tt>.
 *  *       <br>Example: <tt>{@link LocationManager}</tt>.</li>
 * </ul>
 * <br>IMPORTANT:
 * <br>The <tt>TaskRunnerEngine's</tt> native method triggering regular calls to <tt>runListenerTasks</tt>
 * must guarantee calling it also at start (without delay) to guarantee immediate run of all
 * <tt>TaskRunner's</tt> tasks whose <tt>timeNextRun</tt> has expired.
 * <br><br>
 *
 * @param <T> must be exactly the same as in this <tt>TaskRunnerEngine</tt> parent <tt>{@link TaskRunner}</tt>.
 */
public abstract class TaskRunnerEngine<T> {

    protected final String TAG = cleanName(this);


    @Setter
    private TaskRunner<T> listener = null;

    protected final Config config;

    // ABSTRACT
    // ==============================================================================================
    public abstract void startLoop(@Nullable ProblemArr problems, long interval);
    public abstract void stopLoop();
    public abstract boolean isRunning();
    public abstract long getDelayInstant();


    public TaskRunnerEngine(@NotNull Config config) {
        this.config = config;
    }

    // PUBLIC
    // ==============================================================================================
    /**
     * <tt>{@link ProblemArr}</tt> of identified <tt>{@link EProblem}</tt> must be passed to both
     * <tt>startLoop()</tt> and <tt>restartLoop()</tt> for the implementation to decide wheteher to start
     * or not since implementation may have its own options for different sets of <tt>{@link EProblem}</tt>.
     * <br><br>(Exaple:  <tt>{@link LocReceiver}</tt> with two sources of <tt>Location</tt>
     * to be used depending on <tt>problems</tt> contents.)
     *
     * @param problems <tt>ArrayList</tt> of {@link EProblem}
     * @param interval frequency with wich to call parent <tt>{@link TaskRunner#runAllTasks(T)}</tt>
     */
    protected void restartLoop(@Nullable ProblemArr problems, long interval) {
        stopLoop();
        startLoop(problems, interval);
    }


    // PROTECTED
    // ==============================================================================================
    protected void runListenerTasks(@Nullable T input) {
        if (listener == null)
            throw MException.get(EProdException.NULL_TASK_RUNNER_LISTENER, TAG);

        MyLog.d(TAG, " listener: " + MyLog.bracedName(listener));
        listener.runAllTasks(input);
    }
}
