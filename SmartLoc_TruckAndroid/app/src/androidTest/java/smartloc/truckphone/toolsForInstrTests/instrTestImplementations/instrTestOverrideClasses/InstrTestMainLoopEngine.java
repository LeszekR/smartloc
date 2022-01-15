package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import org.jetbrains.annotations.NotNull;

import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.truckphone.testTools.MyLog;

public class InstrTestMainLoopEngine extends MainLoopEngine {

    public InstrTestMainLoopEngine(@NotNull Config config) {
        super(config);
    }

    public void reCreateSpyDependencies(@NotNull InstrTestMainLoop instrTestMainLoop){
        assert instrTestMainLoop != null;

        super.setTHIS();
        setListener(instrTestMainLoop);
    }

    public void testCrash() {
        MyLog.d(TAG, "!!!!!!!!!!!!!!! SIMULATE_APP_CRASH !!!!!!!!!!!!!!!");
        stopLoop();
    }
}
