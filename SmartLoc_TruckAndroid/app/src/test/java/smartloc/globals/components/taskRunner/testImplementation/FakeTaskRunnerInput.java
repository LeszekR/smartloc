package smartloc.globals.components.taskRunner.testImplementation;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import lombok.Getter;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.LoopTask;
import smartloc.globals.components.taskRunner.TaskRunner;
import smartloc.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.globals.utils.UtilsTime;

import static smartloc.test_helpers.TestUtils.getTimeNs;


public class FakeTaskRunnerInput extends TaskRunner<Integer> {

    @Override
    public String getMyId(){
        // toggle comment when you need to control actual object id in test
//        return "";
        return "FakeTaskRunnerINPUT" /*+ " @" + idTime*/;
    }

    final long idTime = getTimeNs(6);

    @Getter
    public ProblemArr problems;

    private final FakeTaskOwner fakeTaskOwner;
    private final FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess;


    public FakeTaskRunnerInput(
            @NonNull FakeConfig config,
            @NonNull StorageBase storage,
            @NotNull UtilsTime utilsTime,
            @NonNull TaskRunnerEngine<Integer> engine,
            @NonNull FakeTaskOwner fakeTaskOwner,
            @NonNull FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess) {

        super(config, storage, utilsTime, engine);

        this.fakeTaskOwner = fakeTaskOwner;
        this.fakeTaskOwnerWithSuccess = fakeTaskOwnerWithSuccess;

        // Here input_2 and input_4 now have been created with null ILoopSuccessChecker - here we repeat
        // createTasks() with existing ILoopSuccessChecker (fakeTaskOwnerWithSuccess)
        LoopTask instantRunTask = tasks.get(0);
        tasks.clear();
        tasks.add(instantRunTask);
        createTasks();
    }


    @Override
    protected void createTasks() {
        addNewTask(
                EFakeTask.INPUT_1_NREPS_2,
                FakeConfig.UNIT_1,
                false, false, 2,
                null,
                this::INPUT_1_NREPS_callback);

        addNewTask(
                EFakeTask.INPUT_1_RUNSETTER,
                FakeConfig.UNIT_1,
                false, false, null,
                fakeTaskOwnerWithSuccess,
                this::INPUT_1_RUNSETTER_callback);

        addNewTask(
                EFakeTask.INPUT_2,
                FakeConfig.UNIT_2,
                false, false, null,
                null,
                this::INPUT_2_callback);

        addNewTask(
                EFakeTask.INPUT_4_STORETIME_RUNSETTER,
                FakeConfig.UNIT_3,
                false, false, null,
                fakeTaskOwnerWithSuccess,
                this::INPUT_3_STORETIME_RUNSETTER_callback);
    }


    @Override
    protected ProblemArr checkProblems() {
        return problems;
    }


    /** CALLBACKS */
    // ==============================================================================================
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
        fakeTaskOwnerWithSuccess.INPUT_4_STORETIME_RUNSETTER_action(input);
    }


    /** TEST TOOLS */
    // =============================================================================================
    public ArrayList<LoopTask> getTasks() {
        return tasks;
    }

    public LoopTask getOneTask(Enum<?> id) {
        return getTask(id);
    }

    public long getLoopInterval() {
        return loopInterval;
    }
}
