package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner;

import java.util.HashMap;

import lombok.Getter;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.ILoopTaskSuccessChecker;

import static smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskOwner.print;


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
    public boolean hasSuccess(IELoopTask id) {
        return successMap.get(id);
    }

    @Getter
    private final HashMap<IELoopTask, Boolean> successMap = new HashMap<>();

    public void VOID_4_NREPS_3_RUNSETTER_action() {print(EFakeTask.VOID_4_NREPS_3_RUNSETTER, null);}
    public void VOID_2_SINGLE_RUNSETTER_action() {print(EFakeTask.VOID_2_SINGLE_RUNSETTER, null);}
    public void INPUT_1_UNLIMIT_RUNSETTER_action(Integer input) {print(EFakeTask.INPUT_1_UNLIMIT_RUNSETTER, input);}
    public void INPUT_1_NREPS_9_RUNSETTER_action(Integer input) { print(EFakeTask.INPUT_1_NREPS_9_RUNSETTER, input); }
    public void INPUT_2_SINGLE_RUNSETTER_action(Integer input) { print(EFakeTask.INPUT_2_SINGLE_RUNSETTER, input); }
}

