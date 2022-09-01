package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.components.taskRunner.TaskRunner;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;

import static smartloc.truckphone.test_helpers.TestUtils.getTimeNs;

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
            @NonNull UnitTestConfig config,
            @NonNull TaskRunnerStorage storage,
            @NotNull UtilsTime utilsTime,
            @NonNull FakeTaskRunnerEngineVoid engine,
            @NonNull FakeTaskOwner fakeTaskOwner,
            @NonNull FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess,
            boolean zeroTimeNextRun) {

        super(config, storage, utilsTime, engine, fakeTaskOwnerWithSuccess);

        this.fakeTaskOwner = fakeTaskOwner;
        this.fakeTaskOwnerWithSuccess = fakeTaskOwnerWithSuccess;

        if (zeroTimeNextRun)
            for (LoopTask task : tasks)
                task.setTimeNextRun(0);
    }

    public FakeTaskRunnerVoid(
            @NonNull UnitTestConfig config,
            @NonNull TaskRunnerStorage storage,
            @NotNull UtilsTime utilsTime,
            @NonNull FakeTaskRunnerEngineVoid engine,
            @NonNull FakeTaskOwner fakeTaskOwner,
            @NonNull FakeTaskOwnerWithSuccess fakeTaskOwnerWithSuccess) {

        this(config, storage, utilsTime, engine, fakeTaskOwner, fakeTaskOwnerWithSuccess, true);
    }


    @Override
    protected void createTasks() {
        addVoid_1_unlimit(true);
        addVoid_1_nReps_2(false);
        addVoid_2_single_runSetter(true, FakeTaskOwnerWithSuccess.class);
        addVoid_3_nReps_1(true);
        addVoid_4_nReps_3_runSetter(false, FakeTaskOwnerWithSuccess.class);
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

//    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
//    @Override
    public ArrayList<LoopTask> getRunListForTest(long timeNow) {
        fillRunList(timeNow);
        return tasksToRun;
//        return super.fillRunList(timeNow);
    }

    public LoopTask getOneTask(@NotNull IELoopTask id) {
        return getTask(id);
    }

    public ArrayList<LoopTask> getTasks() {
        return tasks;
    }

    public long getLoopInterval() {
        return loopInterval;
    }

    public void setLoopInterval(long interval) {
        loopInterval = interval;
    }


    /**
     * TEST LOOP TASKS
     */
    // =============================================================================================
    public LoopTask addVoid_1_unlimit(boolean active) {
        addRepsUnlimitedTask(
                EFakeTask.VOID_1_UNLIMIT,
                UnitTestConfig.UNIT_1,
                null,
                null,
                this::VOID_1_UNLIMIT_callback,
                active);
        return tasks.get(tasks.size() - 1);
    }

    public LoopTask addVoid_1_nReps_2(boolean active) {
        addRepsLimitedTask(
                EFakeTask.VOID_1_NREPS_2,
                UnitTestConfig.UNIT_1,
                null,
                null,
                this::VOID_1_NREPS_2_callback,
                2,
                active);
        return tasks.get(tasks.size() - 1);
    }

    public LoopTask addVoid_2_single_runSetter(boolean active, Class<? extends ILoopTaskSuccessChecker> ownerWithSuccessClass) {
        addSingleRunTask(
                EFakeTask.VOID_2_SINGLE_RUNSETTER,
                UnitTestConfig.UNIT_2,
                config.INTERVAL_FAILED_TASK_COMMON,
                ownerWithSuccessClass,
                this::VOID_2_SINGLE_RUNSETTER,
                active);
        return tasks.get(tasks.size() - 1);
    }

    public LoopTask addVoid_3_nReps_1(boolean active) {
        addRepsLimitedTask(
                EFakeTask.VOID_3_NREPS_1,
                UnitTestConfig.UNIT_3,
                null,
                null,
                this::VOID_3_NREPS_3_callback,
                1,
                active);
        return tasks.get(tasks.size() - 1);
    }

    public LoopTask addVoid_4_nReps_3_runSetter(boolean active, Class<? extends ILoopTaskSuccessChecker> ownerWithSuccessClass) {
//    public LoopTask addVoid_4_nReps_3_runSetter(boolean active, ILoopTaskSuccessChecker ownerWithSuccess) {
        addRepsLimitedTask(
                EFakeTask.VOID_4_NREPS_3_RUNSETTER,
                UnitTestConfig.UNIT_4,
                config.INTERVAL_FAILED_TASK_COMMON,
                ownerWithSuccessClass,
                this::VOID_4_NREPS_RUNSETTER_callback,
                3,
                active);
        return tasks.get(tasks.size() - 1);
    }

    public LoopTask addVoid_4_permanent() {
        addPermanentTask(
                EFakeTask.VOID_4_PERMANENT,
                UnitTestConfig.UNIT_4,
                null,
                null,
                this::VOID_4_PERMANENT_callback);
        return tasks.get(tasks.size() - 1);
    }
}