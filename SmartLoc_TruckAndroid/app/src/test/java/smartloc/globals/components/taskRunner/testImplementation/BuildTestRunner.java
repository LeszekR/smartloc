package smartloc.globals.components.taskRunner.testImplementation;

import smartloc.globals.components.model.StorageBase;
import smartloc.main.controller.main.Main;


public class BuildTestRunner {



    public static StorageBase createFakeStorage(Main main) {
        return new StorageBase(main, "TEST_STORAGE");
    }
}
