package smartloc.globals.components.taskRunner.testImplementation;

import java.util.HashMap;

import lombok.Getter;
import smartloc.globals.components.taskRunner.ILoopTaskSuccessChecker;

import static smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwner.print;


public class FakeTaskOwnerWithSuccess implements ILoopTaskSuccessChecker {

    public FakeTaskOwnerWithSuccess() {

        // Iniitiated with tasks disabled - enable them in tests as needed
        shouldRunMap.put(EFakeTask.INPUT_2_RUNSETTER, false);
        shouldRunMap.put(EFakeTask.INPUT_4_STORETIME_RUNSETTER, false);
        shouldRunMap.put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);
    }

    @Override
    public boolean shouldRun(Enum<?> id) {
        return shouldRunMap.get(id);
    }


    @Getter
    private final HashMap<Enum<?>, Boolean> shouldRunMap = new HashMap<>();


    // ============================================================================================
    public void INPUT_1_RUNSETTER_action(Integer input) {print(EFakeTask.INPUT_2_RUNSETTER, input);}
    public void INPUT_3_STORETIME_RUNSETTER_action(Integer input) { print(EFakeTask.INPUT_4_STORETIME_RUNSETTER, input); }
    public void VOID_4_NREPS_3_STORETIME_RUNSETTER_action() {print(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, null);}
}

