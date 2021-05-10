package smartloc.truckphone.testInstrImplementations;

import org.junit.Before;


public class TestBaseUiAuto_AppLaunched extends TestBaseUiAuto {

    @Override
    @Before
    public void setUp() {
        super.setUp();
        launchApp();
    }
}

