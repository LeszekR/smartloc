package smartloc.globals.components.taskRunner;

import android.location.Location;
import android.location.LocationManager;

import java.util.Timer;

import lombok.Setter;
import smartloc.features.tracking.controller.locProvider.LocProvider;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.Problems;


// =================================================================================================
/**
 * Timer for <tt>{@link TaskRunner}</tt> whose purpose is to call its <tt>runListenerTasks()</tt> at
 * regular intervals.
 * <br><tt>TaskRunnerEngine.runListenerTasks()</tt> calls its <tt>TaskRunner.runAllTaks()</tt>
 * which runs its <tt>{@link LoopTask}s</tt>.
 * <br><br>Implementation must contain instance of class capable of timing regular calls:
 * <ul>
 *     <li>For <tt>TaskRunners</tt> parametrised with <tt>{@link Void}</tt> it does not supply
            any value but calls <tt>runListenerTasks(null)</tt>.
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
 * @param <T> must be exactly the same as in this <tt>TaskRunnerEngine</tt> parent <tt>{@link TaskRunner}</tt>.
 */
public abstract class TaskRunnerEngine<T> {

    @Setter
    private TaskRunner<T> listener = null;


    // ABSTRACT
    // =============================================================================================
    public abstract void startLoop(ProblemArr problems, long interval);
    public abstract void stopLoop();
    // You must check isRunning() for the following case:
    // -> TaskRunner has been started
    // -> TaskRunner.loopInterval has been set at DELAY_INSTANT_RUN_ONCE
    // -> TaskRunner has been then stopped before loopInterval could be set to other
    // -> now some task was enabled calling enableTask() / adjustEngineSpeedIfShould(FALSE, ...)
    // -> the task.timeNextRun was closer than now() + DELAY_INSTANT_RUN_ONCE hence loopInterval
    // is set to DELAY_INSTANT_RUN_ONCE
    // ... as a result minInterval==loopInterval AND the engine is NOT running so without
    // checking if engine.isRunning() the engine will not be started
    public abstract boolean isRunning();


    // PUBLIC
    // =============================================================================================

    /**
     * <tt>{@link ProblemArr}</tt> of identified <tt>{@link Problems}</tt> must be passed to both
     * <tt>startLoop()</tt> and <tt>restartLoop()</tt> for the implementation to decide wheteher to start
     * or not since implementation may have its own options for different sets of <tt>{@link Problems}</tt>.
     * <br><br>(Exaple:  <tt>{@link LocProvider}</tt> with two sources of <tt>Location</tt>
     * to be used depending on <tt>problems</tt> contents.)
     * @param problems <tt>ArrayList</tt> of {@link Problems}
     * @param interval frequency with wich to call parent <tt>{@link TaskRunner#runAllTasks(T)}</tt>
     */
    void restartLoop(ProblemArr problems, long interval) {
        stopLoop();
        startLoop(problems, interval);
    }


    // PROTECTED
    // =============================================================================================
    protected void runListenerTasks(T input) {
        assert listener != null;
        listener.runAllTasks(input);
    }
}
