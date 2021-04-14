package smartloc.testInstrImplementations;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import smartloc.globals.dagger.MainModule;
import smartloc.main.controller.main.Main;

import static org.mockito.Mockito.spy;

@Module
public class TestMainModule extends MainModule {

    public TestMainModule(Main main) {
        super(main);
    }

    @Override
    @Singleton
    @Provides
    protected Main main() {
        return spy(main);
    }
}
