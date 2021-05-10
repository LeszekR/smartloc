package smartloc.truckphone.testInstrImplementations;

import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.dagger.DaggerAppGraph;
import smartloc.truckphone.main.controller.main.Main;

public class MockMain extends Main {

    @Override
    protected AppGraph createAppGraph() {
        AppGraph appGraph = DaggerAppGraph.builder()
                .mainModule(new TestMainModule(this))
                .appModule(new TestAppModule())
                .build();

        // This is necessary for our spy MockMain created in TestMainModule to be injected,
        // otherwise its stripped of all dependencies after being transformed into Mockito.spy
        appGraph.inject(appGraph.main());

        return appGraph;
    }
}
