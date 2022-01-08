package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestModules;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import smartloc.truckphone.globals.dagger.MainModule;
import smartloc.truckphone.main.controller.main.Main;

import static org.mockito.Mockito.spy;

@Module
public class InstrTestMainModule extends MainModule {

    public InstrTestMainModule(Main main) {
        super(main);
    }

    @Override
    @Singleton
    @Provides
    protected Main main() {
        return spy(main);
    }
}
