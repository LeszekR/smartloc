package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner;

import smartloc.truckphone.globals.components.taskRunner.IELoopTask;

public enum EFakeTask implements IELoopTask {

    VOID_1_UNLIMIT,
    VOID_1_NREPS_2,
    VOID_2_SINGLE_RUNSETTER,
    VOID_3_NREPS_1,
    VOID_4_NREPS_3_RUNSETTER,
    VOID_4_PERMANENT,

    INPUT_1_UNLIMIT,
    INPUT_1_UNLIMIT_RUNSETTER,
    INPUT_1_NREPS_9_RUNSETTER,
    INPUT_2_NREPS_2,
    INPUT_2_SINGLE_RUNSETTER,
    INPUT_2_UNLIMIT;
}
