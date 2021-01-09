package smartloc.globals.components.taskRunner.testImplementation;

import java.util.HashMap;

import lombok.Getter;
import smartloc.globals.components.taskRunner.ILoopTaskSuccessChecker;

import static smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwner.print;


public class FakeTaskOwnerWithSuccess implements ILoopTaskSuccessChecker {

    @Override
    public boolean shouldRun(Enum<?> id) {
        return successMap.get(id);
    }


    @Getter
    private final HashMap<Enum<?>, Boolean> successMap = new HashMap<>();

    public void setTaskSuccess(EFakeTask id, boolean success){
        successMap.put(id, success);
    }


    // ============================================================================================
    public void INPUT_1_RUNSETTER_action(Integer input) {print(EFakeTask.INPUT_1_RUNSETTER, input);}
    public void INPUT_3_STORETIME_RUNSETTER_action(Integer input) { print(EFakeTask.INPUT_3_STORETIME_RUNSETTER, input); }
    public void VOID_4_NREPS_3_STORETIME_RUNSETTER_action() {print(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, null);}
}

