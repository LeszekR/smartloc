package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import smartloc.truckphone.globals.dagger.MainModule;
import smartloc.truckphone.main.controller.main.Main;

import static org.mockito.Mockito.spy;

@Module
public class UnitTestMainModule extends MainModule {

    public UnitTestMainModule(Main main) {
        super(main);
    }

    @Override
    @Singleton
    @Provides
    protected Main main() {
        return spy(main);
    }
}
