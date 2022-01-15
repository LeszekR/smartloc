package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import lombok.Getter;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.components.taskRunner.TaskRunner;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;

import static smartloc.truckphone.test_helpers.TestUtils.getTimeNs;


public class FakeTaskRunnerInput extends TaskRunner<Integer> {

    @Override
    public String getMyId(){
        // toggle comment when you need to control actual object id in test
        return "";
//        return "FakeTaskRunnerINPUT" /*+ " @" + idTime*/;
    }

    final long idTime = getTimeNs(6);

    @Getter
    public ProblemArr problems;

    private final FakeTaskOwner fakeTaskOwner;
    private final FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess;


    public FakeTaskRunnerInput(
            @NonNull UnitTestConfig config,
            @NonNull TaskRunnerStorage storage,
            @NotNull UtilsTime utilsTime,
            @NonNull FakeTaskRunnerEngineInput engine,
            @NonNull FakeTaskOwner fakeTaskOwner,
            @NonNull FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess) {

        super(config, storage, utilsTime, engine, fakeTaskOwnerWithSuccess);

        this.fakeTaskOwner = fakeTaskOwner;
        this.fakeTaskOwnerWithSuccess = fakeTaskOwnerWithSuccess;
    }


    @Override
    protected void createTasks() {
        addRepsUnlimitedTask(
                EFakeTask.INPUT_1_UNLIMIT,
                UnitTestConfig.UNIT_1,
                null,
                null,
                this::INPUT_1_UNLIMIT_callback,
                true);

        addRepsUnlimitedTask(
                EFakeTask.INPUT_1_UNLIMIT_RUNSETTER,
                UnitTestConfig.UNIT_1,
                config.INTERVAL_FAILED_TASK_COMMON,
                FakeTaskOwnerWithSuccess.class,
                this::INPUT_1_UNLIMIT_RUNSETTER_callback,
                false);

        addRepsLimitedTask(
                EFakeTask.INPUT_1_NREPS_9_RUNSETTER,
                UnitTestConfig.UNIT_1,
                config.INTERVAL_FAILED_TASK_COMMON,
                FakeTaskOwnerWithSuccess.class,
                this::INPUT_1_NREPS_9_RUNSETTER_callback,
                9,
                false);

        addRepsLimitedTask(
                EFakeTask.INPUT_2_NREPS_2,
                UnitTestConfig.UNIT_2,
                null,
                null,
                this::INPUT_2_NREPS_2_callback,
                2,
                true);

        addRepsUnlimitedTask(
                EFakeTask.INPUT_2_UNLIMIT,
                UnitTestConfig.UNIT_2,
                null,
                null,
                this::INPUT_2_UNLIMIT_callback,
                false);

        addSingleRunTask(
                EFakeTask.INPUT_2_SINGLE_RUNSETTER,
                UnitTestConfig.UNIT_2,
                config.INTERVAL_FAILED_TASK_COMMON,
                FakeTaskOwnerWithSuccess.class,
                this::INPUT_2_SINGLE_RUNSETTER_callback,
                false);
    }


    @Override
    protected ProblemArr checkProblems() {
        return problems;
    }


    /** CALLBACKS */
    // ==============================================================================================
    public void INPUT_1_UNLIMIT_callback() {
        fakeTaskOwner.INPUT_1_UNLIMIT_action(input);
    }

    public void INPUT_1_UNLIMIT_RUNSETTER_callback() {
        fakeTaskOwnerWithSuccess.INPUT_1_UNLIMIT_RUNSETTER_action(input);
    }

    public void INPUT_1_NREPS_9_RUNSETTER_callback() {
        fakeTaskOwnerWithSuccess.INPUT_1_NREPS_9_RUNSETTER_action(input);
    }

    public void INPUT_2_NREPS_2_callback() {
        fakeTaskOwner.INPUT_2_NREPS_2_action(input);
    }

    public void INPUT_2_UNLIMIT_callback() {
        fakeTaskOwner.INPUT_2_UNLIMIT_action(input);
    }

    public void INPUT_2_SINGLE_RUNSETTER_callback() {
        fakeTaskOwnerWithSuccess.INPUT_2_SINGLE_RUNSETTER_action(input);
    }


    /** TEST TOOLS */
    // =============================================================================================
    public ArrayList<LoopTask> getTasks() {
        return tasks;
    }

    public LoopTask getOneTask(IELoopTask id) {
        return getTask(id);
    }

    public long getLoopInterval() {
        return loopInterval;
    }
}
