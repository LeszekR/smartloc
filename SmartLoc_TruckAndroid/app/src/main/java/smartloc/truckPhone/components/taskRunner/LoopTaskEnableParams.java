package smartloc.truckPhone.components.taskRunner;

public final class LoopTaskEnableParams {

    public boolean runOnStart = true;
    public Integer nReps = null;
    public boolean forceRestart = false;


//    public static LoopTaskEnableParams build() {
//        return new LoopTaskEnableParams();
//    }
    
    public LoopTaskEnableParams withRunOnStart (boolean runOnStart) {
        this.runOnStart = runOnStart;
        return this;
    }

    public LoopTaskEnableParams withNReps (int nReps) {
        this.nReps = nReps;
        return this;
    }

    public LoopTaskEnableParams withForceRestart (boolean forceRestart) {
        this.forceRestart = forceRestart;
        return this;
    }

}
