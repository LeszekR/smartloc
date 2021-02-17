package smartloc.main.model;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.globals.components.taskRunner.TaskRunnerStorage;
import smartloc.main.controller.main.Main;


/**
 * Object of this class stores all params of {@link smartloc.main.controller.main.mainLoop.MainLoop}
 * <tt>LoopTasks</tt>
 */
@Singleton
public class MainStorage extends TaskRunnerStorage {

    private static final String TAG = "MainStorage";

    @Inject
    public MainStorage(Main main) {
        super(main, "STORAGE_MAIN");
    }
}
