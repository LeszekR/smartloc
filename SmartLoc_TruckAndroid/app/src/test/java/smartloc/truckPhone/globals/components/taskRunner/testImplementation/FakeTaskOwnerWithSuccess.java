package smartloc.truckPhone.globals.components.taskRunner.testImplementation;

import java.util.HashMap;

import lombok.Getter;
import smartloc.truckPhone.globals.components.taskRunner.ILoopTaskSuccessChecker;

// =================================================================================================
public class FakeTaskOwnerWithSuccess implements ILoopTaskSuccessChecker {

    @Override
    public boolean shouldRun(Enum id) {
        return successMap.get(id);
    }


    // ============================================================================================
    @Getter
    private HashMap<EFakeTask, Boolean> successMap;

    // ---------------------------------------------------------------------------------------------
    public void setTaskSuccess(EFakeTask id, boolean success){
        successMap.put(id, success);
    }


    // ============================================================================================
    public void INPUT_1_RUNSETTER_action(Integer input) {}

    // ---------------------------------------------------------------------------------------------
    public void INPUT_3_STORETIME_RUNSETTER_action(Integer input) {
        int i = input;
    }

    // ---------------------------------------------------------------------------------------------
    public void VOID_4_NREPS_STORETIME_RUNSETTER_action() {}
}

