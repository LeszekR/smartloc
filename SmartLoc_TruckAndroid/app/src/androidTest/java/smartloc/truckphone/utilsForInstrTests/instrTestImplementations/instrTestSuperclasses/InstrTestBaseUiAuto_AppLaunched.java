package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import org.junit.Before;


public class InstrTestBaseUiAuto_AppLaunched extends InstrTestBaseUiAuto {

    @Override
    @Before
    public void setUp() {
        super.setUp();
        launchApp();
    }
}

