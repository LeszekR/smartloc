package smartloc.main.model;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.globals.components.model.StorageBase;
import smartloc.main.controller.main.Main;


/**
 * Object of this class stores all params of {@link smartloc.main.controller.main.mainLoop.MainLoop}
 * <tt>LoopTasks</tt>
 */
@Singleton
public class MainStorage extends StorageBase {

    private static final String TAG = "MainStorage";

    @Inject
    public MainStorage(Main main) {
        super(main, "STORAGE_MAIN");
    }
}
