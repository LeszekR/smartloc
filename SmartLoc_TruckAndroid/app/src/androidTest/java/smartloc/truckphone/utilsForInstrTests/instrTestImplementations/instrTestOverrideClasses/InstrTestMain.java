package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.dagger.DaggerAppGraph;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestModules.InstrTestAppModule;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestModules.InstrTestMainModule;

public class InstrTestMain extends Main {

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
}
