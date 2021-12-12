package smartloc.truckphone.instrTestImplementations.instrTestSuperclasses;

import org.junit.Before;


public class BaseInstrTestUiAuto_AppLaunched extends BaseInstrTestUiAuto {

    @Override
    @Before
    public void setUp() {
        super.setUp();
        launchApp();
    }
}

