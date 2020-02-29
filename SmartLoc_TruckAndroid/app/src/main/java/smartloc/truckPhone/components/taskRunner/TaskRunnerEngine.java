package smartloc.truckPhone.components.taskRunner;

import lombok.Setter;
import smartloc.truckPhone.components.problemList.ProblemArr;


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
