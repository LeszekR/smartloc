package smartloc.globals.components.taskRunner.testImplementation;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import lombok.Getter;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.problemList.ProblemArr;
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
//        LoopTask instantRunTask = tasks.get(0);
        tasks.clear();
        createTasks();
    }


    @Override
    protected void createTasks() {
        addVoid_1_unlimit(true, null, 0);
        addVoid_1_nReps_2(true, 2, 0);
        addVoid_2_single_runSetter(true, 0);
        addVoid_3_nReps_1(true, 1, 0);
        addVoid_4_nReps_3_runSetter(true, 3, 0);
    }


    @Override
    protected ProblemArr checkProblems() {
        return problems;
    }


    /**
     * CALLBACKS
     */
    // =============================================================================================
    public void VOID_1_UNLIMIT_callback() {
        fakeTaskOwner.VOID_1_UNLIMIT_action();
    }

    public void VOID_1_NREPS_2_callback() {
        fakeTaskOwner.VOID_1_NREPS_2_action();
    }

    public void VOID_2_SINGLE_RUNSETTER() {
        fakeTaskOwnerWithSuccess.VOID_2_SINGLE_RUNSETTER_action();
    }

    public void VOID_3_NREPS_3_callback() {
        fakeTaskOwner.VOID_3_NREPS_1_action();
    }

    public void VOID_4_NREPS_RUNSETTER_callback() {
        fakeTaskOwnerWithSuccess.VOID_4_NREPS_3_RUNSETTER_action();
    }

    public void VOID_4_PERMANENT_callback() {
        fakeTaskOwner.VOID_4_PERMANENT_action();
    }


    /**
     * TEST TOOLS
     */
    // =============================================================================================
    @Override
    public void adjustEngineSpeedIfShould(boolean engineRestart, @Nullable ProblemArr problems, @NotNull Long timeNow) {
        super.adjustEngineSpeedIfShould(engineRestart, problems, timeNow);
    }

    @Override
    public void setAllTasksNrepsIntervalTime(ArrayList<LoopTask> tasksReadyToRun, long timeNow) {
        super.setAllTasksNrepsIntervalTime(tasksReadyToRun, timeNow);
    }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    @Override
    public ArrayList<LoopTask> getRunList(long timeNow) {
        return super.getRunList(timeNow);
    }

    public void setTaskTimeNext(Enum<?> id, StorageBase storage, long timeNext) {
        storage.commitLong(makeStorageId_timeNext(id), timeNext);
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

    public void setLoopInterval(long interval) {
        loopInterval = interval;
    }

    public void addVoid_1_unlimit(boolean active, @Nullable Integer nReps, long timeNextRun) {
        addRepsUnlimitedTask(
                EFakeTask.VOID_1_UNLIMIT,
                FakeConfig.UNIT_1,
                null,
                this::VOID_1_UNLIMIT_callback,
                active);
        LoopTask task = tasks.get(tasks.size() - 1);
        task.setTimeNextRun(timeNextRun);
    }

    public void addVoid_1_nReps_2(boolean active, @NotNull Integer nReps, long timeNextRun) {
        addRepsLimitedTask(
                EFakeTask.VOID_1_NREPS_2,
                FakeConfig.UNIT_1,
                null,
                this::VOID_1_NREPS_2_callback,
                nReps,
                active);
        LoopTask task = tasks.get(tasks.size() - 1);
        task.setTimeNextRun(timeNextRun);
    }

    public void addVoid_2_single_runSetter(boolean active, long timeNextRun) {
        addSingleRunTask(
                EFakeTask.VOID_2_SINGLE_RUNSETTER,
                FakeConfig.UNIT_2,
                fakeTaskOwnerWithSuccess,
                this::VOID_2_SINGLE_RUNSETTER,
                active);
        LoopTask task = tasks.get(tasks.size() - 1);
        task.setTimeNextRun(timeNextRun);
    }

    public void addVoid_3_nReps_1(boolean active, @NotNull Integer nReps, long timeNextRun) {
        addRepsLimitedTask(
                EFakeTask.VOID_3_NREPS_1,
                FakeConfig.UNIT_3,
                null,
                this::VOID_3_NREPS_3_callback,
                nReps,
                active);

        LoopTask task = tasks.get(tasks.size() - 1);
        task.setTimeNextRun(timeNextRun);
    }

    public void addVoid_4_nReps_3_runSetter(boolean active, @NotNull Integer nReps, long timeNextRun) {
        addRepsLimitedTask(
                EFakeTask.VOID_4_NREPS_3_RUNSETTER,
                FakeConfig.UNIT_4,
                fakeTaskOwnerWithSuccess,
                this::VOID_4_NREPS_RUNSETTER_callback,
                nReps,
                active);
        LoopTask task = tasks.get(tasks.size() - 1);
        task.setTimeNextRun(timeNextRun);
    }

    public void addVoid_4_permanent(long timeNextRun) {
        addPermanentTask(
                EFakeTask.VOID_4_PERMANENT,
                FakeConfig.UNIT_4,
                null,
                this::VOID_4_PERMANENT_callback);
        LoopTask task = tasks.get(tasks.size() - 1);
        task.setTimeNextRun(timeNextRun);
    }
}