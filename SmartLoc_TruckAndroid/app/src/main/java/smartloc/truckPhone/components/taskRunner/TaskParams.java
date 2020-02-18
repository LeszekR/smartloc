package smartloc.truckPhone.components.taskRunner;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public final class TaskParams {

    public boolean runOnStart = false;
    public Integer nReps = null;
    public boolean forceRestart = false;


//    public TaskParams withRunOnStart (boolean runOnStart) {
//        this.runOnStart = runOnStart;
//        return this;
//    }
//
//    public TaskParams withNReps (int nReps) {
//        this.nReps = nReps;
//        return this;
//    }
//
//    public TaskParams withForceRestart (boolean forceRestart) {
//        this.forceRestart = forceRestart;
//        return this;
//    }
//
}
