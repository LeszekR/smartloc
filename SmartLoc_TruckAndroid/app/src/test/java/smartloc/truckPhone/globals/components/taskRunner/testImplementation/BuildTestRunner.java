//package smartloc.truckPhone.globals.components.taskRunner.testImplementation;
//
//import androidx.annotation.NonNull;
//import smartloc.truckPhone.globals.components.model.StorageBase;
//import smartloc.truckPhone.main.controller.main.Main;
//
//
//public class BuildTestRunner {
//
//    // ---------------------------------------------------------------------------------------------
//    public static FakeTaskRunnerVoid getVoid(
//            @NonNull FakeConfig fConfig,
//            @NonNull StorageBase fStorage,
//            @NonNull FakeTaskOwner taskOwner,
//            @NonNull FakeTaskOwnerWithSuccess taskOwnerWithSuccess) {
//
//        return new FakeTaskRunnerVoid(
//                fConfig,
//                fStorage,
//                new FakeTaskRunnerEngineVoid(),
//                taskOwner, taskOwnerWithSuccess);
//    }
//
//    // ---------------------------------------------------------------------------------------------
//    public static FakeTaskRunnerInput getInput(
//            @NonNull FakeConfig fConfig,
//            @NonNull StorageBase fStorage,
//            @NonNull FakeTaskOwner taskOwner,
//            @NonNull FakeTaskOwnerWithSuccess taskOwnerWithSuccess) {
//
//        return new FakeTaskRunnerInput(
//                fConfig,
//                fStorage,
//                new FakeTaskRunnerEngineInput(),
//                taskOwner, taskOwnerWithSuccess);
//    }
//
//    // ---------------------------------------------------------------------------------------------
//    public static StorageBase createFakeStorage(Main main) {
//        return new StorageBase(main,"TEST_STORAGE" );
//    }
//}
