package smartloc.truckPhone.components.taskRunner;

import lombok.Setter;
import smartloc.truckPhone.components.problemList.ProblemArr;
import smartloc.truckPhone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.Problems;


// =================================================================================================
public abstract class TaskRunnerEngine<T> {

    @Setter
    private TaskRunnerListener<T> listener = null;


    // ABSTRACT
    // =============================================================================================
    public abstract void startLoop(ProblemArr problems, int interval);
    public abstract void stopLoop();


    // PUBLIC
    // =============================================================================================

    /**
     * <tt>{@link ProblemArr} problems</tt> must be passed to <tt>startLoop</tt> and <tt>restartLoop</tt>
     * for the implementaion to decide wheteher to start or not since implementation may have its
     * own options for different sets of <tt>{@link Problems}</tt>.
     * <br><br>(Exaple:  <tt>{@link LocProvider}</tt> with two sources of <tt>Location</tt>
     * to be used depending on <tt>problems</tt> contents.)
     * @param problems
     * @param interval frequency with wich to call parent <tt>{@link TaskRunner#runAllTasks(T)}</tt>
     */
    void restartLoop(ProblemArr problems, int interval) {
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
