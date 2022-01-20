package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;

import androidx.test.rule.ActivityTestRule;
import androidx.test.rule.GrantPermissionRule;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.VisibilityChecker;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ActvMain;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestAppState;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestConfig;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMain;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestProblemFixer;

import static org.mockito.Mockito.reset;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.disableAnimationsOnEmulator;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class InstrTestBase {

    protected final String TAG = getClass().getSimpleName();

    protected AppGraph appGraph;
    protected InstrTestConfig config;
    protected InstrTestMain mainSpy;
    protected InstrTestAppState appStateSpy;
    protected UtilsTime utilsTimeSpy;
    protected InstrTestProblemFixer problemFixerSpy;
    protected Dialogs dialogsSpy;
    protected Info infoSpy;
    protected Notifications notificationsSpy;
    protected EventReport eventReportSpy;
    protected LocActivator locActivatorSpy;
    protected LocTracker locTrackerSpy;
    protected InstrTestMainLoop mainLoopSpy;
    protected Reminders remindersSpy;

    protected VisibilityChecker visibilityChecker;
    protected MainStorage mainStorage;
    protected ReqsStorage reqsStorage;
    protected LocStorage locStorage;

    protected ArgumentCaptor<Integer> acInt = ArgumentCaptor.forClass(Integer.class);

    @Rule
    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Permissions.TEST_PERMISSIONS_ALL);
//    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(
//            Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.WRITE_EXTERNAL_STORAGE,
//            Manifest.permission.INTERNET,
//            Manifest.permission.ACCESS_NETWORK_STATE,
//            Manifest.permission.ACCESS_FINE_LOCATION,
//            Manifest.permission.ACCESS_COARSE_LOCATION,
//            Manifest.permission.READ_SMS,
//            Manifest.permission.SEND_SMS,
//            Manifest.permission.INTERNET,
//            Manifest.permission.ACCESS_NETWORK_STATE,
//            Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.READ_SMS,
//            Manifest.permission.READ_SMS,
//            Manifest.permission.SEND_SMS,
//            Manifest.permission.ACCESS_FINE_LOCATION,
//            Manifest.permission.ACCESS_COARSE_LOCATION
//    );

    @Rule
    public ActivityTestRule<ActvMain> activityTestRule = new ActivityTestRule<ActvMain>(ActvMain.class, false, true) {
//        @Override
//        protected void beforeActivityLaunched() {
//            super.beforeActivityLaunched();
//        }
    };

    @Before
    public void setUp() {
//        InstrTestUtils.grantPermissions(Permissions.TEST_PERMISSIONS_ALL);

        disableAnimationsOnEmulator();
        appGraph = ((InstrTestMain) Main.getMainContext()).appGraph;

        config = (InstrTestConfig) appGraph.config();
        mainSpy = (InstrTestMain) appGraph.main();
        mainLoopSpy = (InstrTestMainLoop) appGraph.mainLoop();
        appStateSpy = (InstrTestAppState) appGraph.appState();
        utilsTimeSpy = appGraph.utilsTime();
        problemFixerSpy = (InstrTestProblemFixer) appGraph.problemFixer();
        eventReportSpy = appGraph.eventReport();
        locActivatorSpy = appGraph.locActivator();
        dialogsSpy = appGraph.dialogs();
        infoSpy = appGraph.info();
        notificationsSpy = appGraph.notifications();
        locTrackerSpy = appGraph.locTracker();
        remindersSpy = appGraph.reminders();

        // real objects
        mainStorage = appGraph.mainStorage();
        reqsStorage = appGraph.reqsStorage();
        locStorage = appGraph.locStorage();
        visibilityChecker = appGraph.visibilityChecker();

        // Mocks, Spies
        reset(mainSpy, /*appStateSpy,*/ problemFixerSpy, eventReportSpy, locActivatorSpy,
                dialogsSpy, notificationsSpy, locTrackerSpy, mainLoopSpy, remindersSpy);

        // Initialize clean app
        mainLoopSpy.stop();
        mainLoopSpy.doNothingExceptInTasks();
        mainStorage.getSharedPreferences().edit().clear();
        reqsStorage.getSharedPreferences().edit().clear();
        locStorage.getSharedPreferences().edit().clear();

        appStateSpy.killProblemsAll();
        appGraph.debugSettings().doDebugInit();
    }

    protected String stringRes(int stringId) {
        return mainSpy.getString(stringId);
    }
}