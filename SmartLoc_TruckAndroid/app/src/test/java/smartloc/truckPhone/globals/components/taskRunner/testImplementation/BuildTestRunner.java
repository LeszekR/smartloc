package smartloc.truckPhone.globals.components.taskRunner.testImplementation;

import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.main.controller.main.Main;


public class BuildTestRunner {


    // ---------------------------------------------------------------------------------------------
    public static StorageBase createFakeStorage(Main main) {
        return new StorageBase(main, "TEST_STORAGE");
    }
}
