package smartloc.truckPhone.globals.components.taskRunner.testImplementation;

import androidx.annotation.NonNull;
import lombok.Getter;
import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunner;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;

// =================================================================================================
public class FakeTaskRunnerInput extends TaskRunner<Integer> {


    @Getter
    public ProblemArr problems;

    private FakeTaskOwner fakeTaskOwner;
    private FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess;


    // =============================================================================================
    public FakeTaskRunnerInput(
            @NonNull FakeConfig config,
            @NonNull StorageBase storage,
            @NonNull TaskRunnerEngine<Integer> engine,
            @NonNull FakeTaskOwner fakeTaskOwner,
            @NonNull FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess) {

        super(config, storage, engine);

        this.fakeTaskOwner = fakeTaskOwner;
        this.fakeTaskOwnerWithSuccess = fakeTaskOwnerWithSuccess;
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected void createTasks() {
        addNewTask(
                EFakeTask.INPUT_1_NREPS,
                ((FakeConfig)config).UNIT_1_INTERVAL,
                true, false, 0,
                null,
                this::INPUT_1_NREPS_callback);

        addNewTask(
                EFakeTask.INPUT_1_RUNSETTER,
                ((FakeConfig)config).UNIT_1_INTERVAL,
                false, false, null,
                fakeTaskOwnerWithSuccess,
                this::INPUT_1_RUNSETTER_callback);

        addNewTask(
                EFakeTask.INPUT_2,
                ((FakeConfig)config).UNIT_2_INTERVAL,
                false, false, null,
                null,
                this::INPUT_2_callback);

        addNewTask(
                EFakeTask.INPUT_3_STORETIME_RUNSETTER,
                ((FakeConfig)config).UNIT_3_INTERVAL,
                true, true, null,
                fakeTaskOwnerWithSuccess,
                this::INPUT_3_STORETIME_RUNSETTER_callback);

    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected ProblemArr checkProblems() {
        return problems;
    }


    // =============================================================================================
    public void INPUT_1_NREPS_callback() {
        fakeTaskOwner.INPUT_1_NREPS_action(input);
    }

    public void INPUT_1_RUNSETTER_callback() {
        fakeTaskOwnerWithSuccess.INPUT_1_RUNSETTER_action(input);
    }

    public void INPUT_2_callback() {
        fakeTaskOwner.INPUT_2_action(input);
    }

    public void INPUT_3_STORETIME_RUNSETTER_callback() {
        fakeTaskOwnerWithSuccess.INPUT_3_STORETIME_RUNSETTER_action(input);
    }
}
