package smartloc.globals.components.taskRunner.testImplementation;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.globals.components.taskRunner.LoopTask;
import smartloc.globals.components.taskRunner.TaskRunner;
import smartloc.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.globals.utils.UtilsTime;

import static smartloc.test_helpers.TestUtils.getTimeNs;

public class FakeTaskRunnerVoid extends TaskRunner<Void> {

    @Override
    public String getMyId() {
        // toggle comment when you need to control actual object id in test
        return "";
//        return "FakeTaskRunnerVOID @" + idTime;
    }

    final long idTime = getTimeNs(6);

    @Getter
    public ProblemArr problems = null;

    private final FakeTaskOwner fakeTaskOwner;
    private final FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess;


    public FakeTaskRunnerVoid(
            @NonNull FakeConfig config,
            @NonNull StorageBase storage,
            @NotNull UtilsTime utilsTime,
            @NonNull TaskRunnerEngine<Void> engine,
            @NonNull FakeTaskOwner fakeTaskOwner,
            @NonNull FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess) {

        super(config, storage, utilsTime, engine);

        this.fakeTaskOwner = fakeTaskOwner;
        this.fakeTaskOwnerWithSuccess = fakeTaskOwnerWithSuccess;

        // Here void_4 now has been created with null ILoopSuccessChecker - here we repeat
        // createTasks() with existing ILoopSuccessChecker (fakeTaskOwnerWithSuccess)
        LoopTask instantRunTask = tasks.get(0);
        tasks.clear();
        tasks.add(instantRunTask);
        createTasks();
    }


    @Override
    protected void createTasks() {
        addNewTask(
                EFakeTask.VOID_1,
                FakeConfig.UNIT_1,
                true, false, null,
                null,
                this::VOID_1_callback);
        addNewTask(
                EFakeTask.VOID_3_NREPS_1_STORETIME,
                FakeConfig.UNIT_3,
                true, true, 1,
                null,
                this::VOID_3_NREPS_STORETIME_callback);
        addNewTask(
                EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER,
                FakeConfig.UNIT_4,
                true, true, 3,
                fakeTaskOwnerWithSuccess,
                this::VOID_4_NREPS_STORETIME_RUNSETTER_callback);
    }


    @Override
    protected ProblemArr checkProblems() {
        return problems;
    }


    /**
     * CALLBACKS
     */
    // ============================================================================================
    public void VOID_1_callback() {
        fakeTaskOwner.VOID_1_action();
    }

    public void VOID_3_NREPS_STORETIME_callback() {
        fakeTaskOwner.VOID_3_NREPS_1_STORETIME_action();
    }

    public void VOID_4_NREPS_STORETIME_RUNSETTER_callback() {
        fakeTaskOwnerWithSuccess.VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
    }


    /**
     * TEST TOOLS
     */
    // ============================================================================================
    @Override
    public void adjustEngineSpeedIfShould(boolean engineRestart, @Nullable ProblemArr problems, @NotNull Long timeNow) {
        super.adjustEngineSpeedIfShould(engineRestart, problems, timeNow);
    }

    @Override
    public void setSuccessDependantTasks() {
        super.setSuccessDependantTasks();
    }

    public static String getTaskStorageId(@NonNull Enum<?> id) {
        return TaskRunner.getTaskStorageId(id);
    }

    public static void setTaskTimeNext(Enum<?> id, StorageBase storage, long timeNext) {
        storage.longCommit(getTaskStorageId(id), timeNext);
    }

    public LoopTask getOneTask(Enum<?> id) {
        return getTask(id);
    }

    public ArrayList<LoopTask> getTasks() {
        return tasks;
    }

    public long getLoopInterval() {
        return loopInterval;
    }

    public void setLoopNextTime(long timeMs) {
        loopNextTime = timeMs;
    }

    public void setLoopInterval(long interval){
        loopInterval = interval;
    }

    public LoopTask addTask(
            @NonNull Enum<?> id,
            long interval,
            boolean active,
            boolean storeTime,
            @Nullable Integer nReps,
            @Nullable ILoopTaskSuccessChecker nextRunSetter,
            @NonNull Runnable callback) {

        long timeNextRun = -1;

        LoopTask task = new LoopTask(
                id, storeTime, nextRunSetter, callback,
                active, interval, timeNextRun, nReps);

        tasks.add(task);

        return task;
    }

    public LoopTask addVoid_1(@Nullable Integer nReps) {
        return addTask(
                EFakeTask.VOID_1,
                FakeConfig.UNIT_1,
                true, false, nReps,
                null,
                this::VOID_1_callback);
    }

    public LoopTask addVoid_3(@Nullable Integer nReps) {
        return addTask(
                EFakeTask.VOID_3_NREPS_1_STORETIME,
                FakeConfig.UNIT_3,
                true, true, nReps,
                null,
                this::VOID_3_NREPS_STORETIME_callback);
    }

    public LoopTask addVoid_4(@Nullable Integer nReps) {
        return addTask(
                EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER,
                FakeConfig.UNIT_4,
                true, true, nReps,
                fakeTaskOwnerWithSuccess,
                this::VOID_4_NREPS_STORETIME_RUNSETTER_callback);
    }
}