package smartloc.testInstrImplementations;

import smartloc.globals.dagger.AppGraph;
import smartloc.globals.dagger.DaggerAppGraph;
import smartloc.main.controller.main.Main;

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
