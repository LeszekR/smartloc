package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Ignore;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.internal.LocalPermissionGranter;
import org.robolectric.annotation.Config;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestAppState;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMain;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoop;

import static android.content.Context.MODE_PRIVATE;
import static org.mockito.Mockito.reset;

@Ignore("base class for others to inherit and run tests, ignore here to stop showing red during tests")
@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@Config (application = UnitTestMain.class)   // http://robolectric.org/configuring/
public class UnitTestBaseRobo {

    protected final String TAG = getClass().getSimpleName();

    protected AppGraph appGraph;

    protected MainStorage mainStorage;
    protected ReqsStorage reqsStorage;
    protected LocStorage locStorage;

    protected UnitTestMain mainSpy;
    protected UnitTestAppState appStateSpy;
    protected UnitTestMainLoop mainLoopSpy;

    @Before
    public void setUp() {
//        grantPermissions(
//                Manifest.permission.INTERNET,
//                Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
//                Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
//                Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
//                Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        appGraph = ((Main) ApplicationProvider.getApplicationContext()).appGraph;

        // Mocks, Spies
        mainSpy = (UnitTestMain) appGraph.main();
        appStateSpy = (UnitTestAppState) appGraph.appState();
        mainLoopSpy = (UnitTestMainLoop) appGraph.mainLoop();
        reset(mainSpy, mainLoopSpy, appStateSpy);

        // real objects
        mainStorage = appGraph.mainStorage();
        reqsStorage = appGraph.reqsStorage();
        locStorage = appGraph.locStorage();

        // Initialize clean app
        mainLoopSpy.stop();

        mainSpy.getSharedPreferences(mainStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();
        mainSpy.getSharedPreferences(locStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();
        mainSpy.getSharedPreferences(reqsStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();

        appStateSpy.killProblemsAll();
        appGraph.debugSettings().doDebugInit();
    }


    protected void roboGrantPermissions(String... permissions) {
        LocalPermissionGranter localPermissionGranter = new LocalPermissionGranter();
        localPermissionGranter.addPermissions(permissions);
        localPermissionGranter.requestPermissions();
    }
//
//    @Ignore ("base class for others to inherit and run tests, ignore here to stop showing red during tests")
//    @Test
//    public void noTest() {
//        // only for Android Studio to stop showing it red while running all unit tests
//    }
}
