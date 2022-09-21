package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Ignore;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.internal.LocalPermissionGranter;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForPhoneUser.view.sounds.Sound;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ActvMainViewModel;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingLock;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestAppState;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestDialogs;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMain;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoop;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoopEngine;

import static android.content.Context.MODE_PRIVATE;
import static org.mockito.Mockito.reset;

@Ignore("base class for others to inherit and run tests, ignore here to stop showing red during tests")
@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@org.robolectric.annotation.Config (application = UnitTestMain.class)   // http://robolectric.org/configuring/
public class UnitTestBaseRobo {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    protected AppGraph appGraph;

    protected MainStorage mainStorage;
    protected ReqsStorage reqsStorage;
    protected LocStorage locStorage;

    protected UnitTestMain main;
    protected UtilsTime utilsTimeSpy;
    protected Config config;
    protected UnitTestAppState appStateSpy;
    protected UnitTestMainLoop mainLoopSpy;
    protected UnitTestMainLoopEngine mainLoopEngineSpy;
    protected ActvMainViewModel actvMainViewModel;

    protected Info infoSpy;
    protected UnitTestDialogs dialogsSpy;
    protected Notifications notificationsSpy;
    protected GoogleGpsOnDialog googleGpsOnDialogSpy;
    protected Reminders remindersSpy;
    protected Sound soundSpy;


    @Before
    public void setUp() {
//        grantPermissions(
//                Manifest.permission.INTERNET,
//                Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
//                Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
//                Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
//                Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        MockitoAnnotations.openMocks(this);

        appGraph = ((Main) ApplicationProvider.getApplicationContext()).appGraph;

        // Mocks, Spies
        main = (UnitTestMain) appGraph.main();
        appStateSpy = (UnitTestAppState) appGraph.appState();
        mainLoopSpy = (UnitTestMainLoop) appGraph.mainLoop();
        config = appGraph.config();
        dialogsSpy = (UnitTestDialogs) appGraph.dialogs();
        remindersSpy = appGraph.reminders();
        notificationsSpy = appGraph.notifications();
        soundSpy = appGraph.sound();
        googleGpsOnDialogSpy = appGraph.googleGpsOnDialog();
        infoSpy = appGraph.info();
        utilsTimeSpy = appGraph.utilsTime();
        mainLoopEngineSpy = (UnitTestMainLoopEngine) appGraph.mainLoopEngine();

        // real objects
        mainStorage = appGraph.mainStorage();
        reqsStorage = appGraph.reqsStorage();
        locStorage = appGraph.locStorage();

        // Initialize clean app
        mainLoopSpy.stop();

        main.getSharedPreferences(mainStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();
        main.getSharedPreferences(locStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();
        main.getSharedPreferences(reqsStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();

        resetMocks();
        appStateSpy.killProblemsAll();
        appGraph.debugSettings().doDebugInit();

        WaitingLock.activate();
    }

    @After
    public void tearDown() {
        WaitingLock.deactivate();
    }


    protected void resetMocks() {
        reset(/*main,*/
                mainLoopSpy, mainLoopEngineSpy,
                infoSpy, dialogsSpy, remindersSpy, notificationsSpy);
    }

    protected void roboGrantPermissions(String... permissions) {
        LocalPermissionGranter localPermissionGranter = new LocalPermissionGranter();
        localPermissionGranter.addPermissions(permissions);
        localPermissionGranter.requestPermissions();
    }
}
