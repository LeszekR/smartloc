package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import org.junit.Before;


public class InstrTestBaseUiAuto_AppLaunched extends InstrTestBaseUiAuto {

    @Override
    @Before
    public void setUp() {
        super.setUp();
        uiLaunchApp();
    }
}

