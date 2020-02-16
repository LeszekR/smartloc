package smartloc.truckPhone.components.taskRunner;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public final class LoopTaskParams {

    public boolean runOnStart = false;
    public Integer nReps = null;
    public boolean forceRestart = false;


//    public LoopTaskParams withRunOnStart (boolean runOnStart) {
//        this.runOnStart = runOnStart;
//        return this;
//    }
//
//    public LoopTaskParams withNReps (int nReps) {
//        this.nReps = nReps;
//        return this;
//    }
//
//    public LoopTaskParams withForceRestart (boolean forceRestart) {
//        this.forceRestart = forceRestart;
//        return this;
//    }
//
}
