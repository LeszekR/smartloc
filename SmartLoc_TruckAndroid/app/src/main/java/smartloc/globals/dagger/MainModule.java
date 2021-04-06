package smartloc.globals.dagger;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import smartloc.main.controller.main.Main;

@Module
public class MainModule {

    private final Main main;

    public MainModule(Main main) {
        this.main = main;
    }

    @Singleton
    @Provides
    Main main() {
        return main;
    }
}
