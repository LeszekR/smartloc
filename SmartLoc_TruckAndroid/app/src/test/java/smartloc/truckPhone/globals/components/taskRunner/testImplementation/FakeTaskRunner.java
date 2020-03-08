package smartloc.truckPhone.globals.components.taskRunner.testImplementation;

import androidx.annotation.NonNull;
import lombok.Getter;
import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunner;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.utils.Util;

class FakeTaskRunner extends TaskRunner {


    @Getter
    public ProblemArr problems;
    @Getter private int tenthCount;
    @Getter private int twoSecCount;
    @Getter private int fifteenMinCount;
    @Getter private int nRepsNoStoreCount;
    @Getter private int nRepsStoreSelfsetCount;
    @Getter private int oneSecOneRepCount;


    public enum ETestTask {
        FAKE_HALF_SECOND,
        FAKE_TWO_SECOND,
        FAKE_FIFTEEN_MIN_STORETIME,
        FAKE_NREPS_NOSTORETIME,
        FAKE_NREPS_STORETIME_SELFSET,
        FAKE_ONE_SECOND_ONE_REP
    }


    public FakeTaskRunner(
            @NonNull Config config,
            @NonNull StorageBase storage,
            @NonNull TaskRunnerEngine engine,
            @NonNull Util util) {

        super(config, storage, engine, util);
    }

    @Override
    protected void createTasks() {
//        addNewTask(
//                ETestTask.FAKE_HALF_SECOND,
//                config.INTERVAL_CHECK_REQUIREMENTS_FAST,
//                false, null, false,  false,
//                this::incrHalfSecCount);
//
//        addNewTask(
//                ETestTask.FAKE_TWO_SECOND,
//                config.INTERVAL_TRACKING_IMMEDIATE,
//                false, null, false,  false,
//                this::incrTwoSecCount);
//
//        addNewTask(
//                ETestTask.FAKE_FIFTEEN_MIN_STORETIME,
//                config.INTERVAL_TRACKING_SLOW,
//                , , ,  ,
//                this::);
//
//        addNewTask(
//                ETestTask.,
//                config.,
//                , , ,  ,
//                this::);
//
//        addNewTask(
//                ETestTask.,
//                config.,
//                , , ,  ,
//                this::);
//
//        addNewTask(
//                ETestTask.,
//                config.,
//                , , ,  ,
//                this::);

    }

    @Override
    protected ProblemArr checkProblems() {
        return problems;
    }


    private void incrHalfSecCount() {tenthCount++;}
    private void incrTwoSecCount() {twoSecCount++;}
    private void incrFifteenMinCount() {fifteenMinCount++;}
    private void incrNRepsNoStoreCount() {nRepsNoStoreCount++;}
    private void incrNRepsStoreSelfsetCount() {nRepsStoreSelfsetCount++;}
    private void incrOneSecOneRepCount() {oneSecOneRepCount++;}
}
