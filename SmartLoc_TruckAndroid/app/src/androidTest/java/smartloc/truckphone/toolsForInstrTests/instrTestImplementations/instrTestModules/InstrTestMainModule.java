package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestModules;

import dagger.Module;
import smartloc.truckphone.globals.dagger.MainModule;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMain;

@Module
public class InstrTestMainModule extends MainModule {

    public InstrTestMainModule(InstrTestMain instrTestMain) {
        super(instrTestMain);
    }

//    @Override
//    @Singleton
//    @Provides
//    protected Main main() {
//        return spy(main);
//    }
}
