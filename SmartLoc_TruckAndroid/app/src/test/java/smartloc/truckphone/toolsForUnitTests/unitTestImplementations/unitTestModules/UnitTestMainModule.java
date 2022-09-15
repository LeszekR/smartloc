package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules;

import dagger.Module;
import smartloc.truckphone.globals.dagger.MainModule;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMain;

@Module
public class UnitTestMainModule extends MainModule {

    public UnitTestMainModule(UnitTestMain unitTestMain) {
        super(unitTestMain);
    }
//
//    @Override
//    @Singleton
//    @Provides
//    protected Main main() {
//        return spy(main);
//    }
}
