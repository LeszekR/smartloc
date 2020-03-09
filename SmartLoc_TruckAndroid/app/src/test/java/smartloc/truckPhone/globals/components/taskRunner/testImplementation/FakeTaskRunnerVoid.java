package smartloc.truckPhone.globals.components.taskRunner.testImplementation;

import androidx.annotation.NonNull;
import lombok.Getter;
import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunner;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;

// =================================================================================================
public class FakeTaskRunnerVoid extends TaskRunner<Void> {


    @Getter
    public ProblemArr problems;

    private FakeTaskOwner fakeTaskOwner;
    private FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess;


    // ============================================================================================
    public FakeTaskRunnerVoid(
            @NonNull FakeConfig config,
            @NonNull StorageBase storage,
            @NonNull TaskRunnerEngine<Void> engine,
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
                EFakeTask.VOID_1,
                ((FakeConfig) config).UNIT_1_INTERVAL,
                true, false, null,
                null,
                this::VOID_1_callback);

        addNewTask(
                EFakeTask.VOID_3_NREPS_STORETIME,
                ((FakeConfig) config).UNIT_3_INTERVAL,
                true, true, 0,
                null,
                this::VOID_3_NREPS_STORETIME_callback);

        addNewTask(
                EFakeTask.VOID_4_NREPS_STORETIME_RUNSETTER,
                ((FakeConfig) config).UNIT_4_INTERVAL,
                true, true, 0,
                fakeTaskOwnerWithSuccess,
                this::VOID_4_NREPS_STORETIME_RUNSETTER_callback);

    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected ProblemArr checkProblems() {
        return problems;
    }


    // ============================================================================================
    public void VOID_1_callback() {
        fakeTaskOwner.VOID_1_action();
    }

    public void VOID_3_NREPS_STORETIME_callback() {
        fakeTaskOwner.VOID_3_NREPS_STORETIME_action();
    }

    public void VOID_4_NREPS_STORETIME_RUNSETTER_callback() {
        fakeTaskOwnerWithSuccess.VOID_4_NREPS_STORETIME_RUNSETTER_action();
    }
}
