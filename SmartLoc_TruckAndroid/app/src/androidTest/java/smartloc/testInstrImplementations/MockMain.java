package smartloc.testInstrImplementations;

import smartloc.globals.dagger.AppGraph;
import smartloc.globals.dagger.DaggerAppGraph;
import smartloc.globals.dagger.MainModule;
import smartloc.main.controller.main.Main;

public class MockMain extends Main {

    @Override
    protected AppGraph createAppGraph() {
        return DaggerAppGraph.builder()
                .mainModule(new MainModule(this))
                .appModule(new TestAppModule())
                .build();
    }
}
