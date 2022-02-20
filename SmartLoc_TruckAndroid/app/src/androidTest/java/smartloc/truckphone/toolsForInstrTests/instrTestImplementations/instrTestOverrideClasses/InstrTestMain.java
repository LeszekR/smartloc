package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.dagger.DaggerAppGraph;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestModules.InstrTestAppModule;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestModules.InstrTestMainModule;

public class InstrTestMain extends Main {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    @Override
    protected AppGraph createAppGraph() {
        AppGraph appGraph = DaggerAppGraph.builder()
                .mainModule(new InstrTestMainModule(this))
                .appModule(new InstrTestAppModule())
                .build();

        // This is necessary for our spy InstrTestMain created in InstrTestMainModule to be injected,
        // otherwise its stripped of all dependencies after being transformed into Mockito.spy
        appGraph.inject(appGraph.main());

        return appGraph;
    }

    @Override
    protected void init() {
        // We do NOT start MainLoop on app-creation in TESTS.
        // If you need the app to run in the test then start the loop after all mocks have been
        // built and set to do or not do whatever is needed.

        MyLog.v(TAG, "Initializing.");
    }
}
