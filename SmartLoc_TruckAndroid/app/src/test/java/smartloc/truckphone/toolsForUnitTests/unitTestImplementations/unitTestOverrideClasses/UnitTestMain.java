package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses;

import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.dagger.DaggerAppGraph;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules.UnitTestAppModule;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules.UnitTestMainModule;

public class UnitTestMain extends Main {

    // TU PRZERWAŁEM
    // create custom
    // http://robolectric.org/custom-test-runner/


    @Override
    protected AppGraph createAppGraph() {
        AppGraph appGraph = DaggerAppGraph.builder()
                .mainModule(new UnitTestMainModule(this))
                .appModule(new UnitTestAppModule())
                .build();

        // This is necessary for our spy UnitTestMain created in UnitTestMainModule to be injected,
        // otherwise its stripped of all dependencies after being transformed into Mockito.spy
        appGraph.inject(appGraph.main());

        return appGraph;
    }
}
