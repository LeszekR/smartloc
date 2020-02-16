package smartloc.truckPhone.components.taskRunner;

public final class LoopTaskParams {

    public boolean runOnStart = true;
    public Integer nReps = null;
    public boolean forceRestart = false;


//    public static LoopTaskParams build() {
//        return new LoopTaskParams();
//    }
    
    public LoopTaskParams withRunOnStart (boolean runOnStart) {
        this.runOnStart = runOnStart;
        return this;
    }

    public LoopTaskParams withNReps (int nReps) {
        this.nReps = nReps;
        return this;
    }

    public LoopTaskParams withForceRestart (boolean forceRestart) {
        this.forceRestart = forceRestart;
        return this;
    }

}
