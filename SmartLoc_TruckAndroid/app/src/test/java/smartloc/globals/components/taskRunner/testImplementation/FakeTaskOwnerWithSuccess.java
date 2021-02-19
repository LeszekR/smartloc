package smartloc.globals.components.taskRunner.testImplementation;

import java.util.HashMap;

import lombok.Getter;
import smartloc.globals.components.taskRunner.IELoopTaskId;
import smartloc.globals.components.taskRunner.ILoopTaskSuccessChecker;

import static smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwner.print;


public class FakeTaskOwnerWithSuccess implements ILoopTaskSuccessChecker {

    public FakeTaskOwnerWithSuccess() {

        // Initiated with tasks successful - change them to failed in given test as needed
        successMap.put(EFakeTask.VOID_2_SINGLE_RUNSETTER, true);
        successMap.put(EFakeTask.VOID_4_NREPS_3_RUNSETTER, true);
        successMap.put(EFakeTask.INPUT_1_UNLIMIT_RUNSETTER, true);
        successMap.put(EFakeTask.INPUT_1_NREPS_9_RUNSETTER, true);
        successMap.put(EFakeTask.INPUT_2_SINGLE_RUNSETTER, true);
    }

    @Override
    public boolean hasSuccess(IELoopTaskId id) {
        return successMap.get(id);
    }

    @Getter
    private final HashMap<IELoopTaskId, Boolean> successMap = new HashMap<>();

    public void VOID_4_NREPS_3_RUNSETTER_action() {print(EFakeTask.VOID_4_NREPS_3_RUNSETTER, null);}
    public void VOID_2_SINGLE_RUNSETTER_action() {print(EFakeTask.VOID_2_SINGLE_RUNSETTER, null);}
    public void INPUT_1_UNLIMIT_RUNSETTER_action(Integer input) {print(EFakeTask.INPUT_1_UNLIMIT_RUNSETTER, input);}
    public void INPUT_1_NREPS_9_RUNSETTER_action(Integer input) { print(EFakeTask.INPUT_1_NREPS_9_RUNSETTER, input); }
    public void INPUT_2_SINGLE_RUNSETTER_action(Integer input) { print(EFakeTask.INPUT_2_SINGLE_RUNSETTER, input); }
}

