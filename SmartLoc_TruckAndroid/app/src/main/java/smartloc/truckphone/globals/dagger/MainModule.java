package smartloc.truckphone.globals.dagger;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import smartloc.truckphone.main.controller.main.Main;

@Module
public class MainModule {

    protected final Main main;

    public MainModule(Main main) {
        this.main = main;
    }

    @Singleton
    @Provides
    protected Main main() {
        return main;
    }
}
