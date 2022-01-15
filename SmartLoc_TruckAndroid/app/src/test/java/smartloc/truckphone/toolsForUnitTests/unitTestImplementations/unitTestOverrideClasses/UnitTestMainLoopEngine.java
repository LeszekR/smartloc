package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses;

import org.jetbrains.annotations.NotNull;

import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.truckphone.testTools.MyLog;

public class UnitTestMainLoopEngine extends MainLoopEngine {

    public UnitTestMainLoopEngine(@NotNull Config config) {
        super(config);
    }

    public void reCreateSpyDependencies(@NotNull UnitTestMainLoop unitTestMainLoop){
        assert unitTestMainLoop != null;

        super.setTHIS();
        setListener(unitTestMainLoop);
    }

    public void testCrash() {
        MyLog.d(TAG, "!!!!!!!!!!!!!!! SIMULATE_APP_CRASH !!!!!!!!!!!!!!!");
        stopLoop();
    }
}
