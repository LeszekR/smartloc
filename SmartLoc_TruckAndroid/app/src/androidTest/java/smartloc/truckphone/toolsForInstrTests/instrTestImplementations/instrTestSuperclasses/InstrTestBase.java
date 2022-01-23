package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import org.jetbrains.annotations.NotNull;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;

import androidx.test.rule.ActivityTestRule;
import androidx.test.rule.GrantPermissionRule;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.VisibilityChecker;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ActvMain;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestAppState;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestConfig;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMain;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoopEngine;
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
    protected GoogleGpsOnDialog googleGpsOnDialogSpy;
    protected Info infoSpy;
    protected Notifications notificationsSpy;
    protected EventReport eventReportSpy;
    protected LocActivator locActivatorSpy;
    protected InstrTestLocTracker locTrackerSpy;
    protected InstrTestMainLoopEngine mainLoopEngineSpy;
    protected InstrTestMainLoop mainLoopSpy;
    protected Reminders remindersSpy;
    protected SchedulerMailbox schedulerMailboxSpy;
    protected SchedulerPositioned schedulerPositionedSpy;
    protected SchedulerPositionedWaitingRoom waitingRoomSpy;
    protected LocReceiver locReceiverSpy;
    protected LocReceiverNet locReceiverNetSpy;
    protected LocReceiverGps locReceiverGpsSpy;

    protected VisibilityChecker visibilityChecker;
    protected MainStorage mainStorage;
    protected ReqsStorage reqsStorage;
    protected LocStorage locStorage;

    protected WaitingThread waitingThread_A, waitingThread_B, waitingThread_C, waitingThread_D, waitingThread_E;
    protected int timeoutMs_A, timeoutMs_B, timeoutMs_C, timeoutMs_D, timeoutMs_E, waitInterval;

    protected ArgumentCaptor<Integer> acInt = ArgumentCaptor.forClass(Integer.class);

    @Rule
    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Permissions.TEST_PERMISSIONS_ALL);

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
        locReceiverSpy = appGraph.locReceiver();
        locReceiverGpsSpy = appGraph.locReceiverGps();
        locReceiverNetSpy = appGraph.locReceiverNet();
        locTrackerSpy = (InstrTestLocTracker) appGraph.locTracker();
        utilsTimeSpy = appGraph.utilsTime();
        problemFixerSpy = (InstrTestProblemFixer) appGraph.problemFixer();
        eventReportSpy = appGraph.eventReport();
        locActivatorSpy = appGraph.locActivator();
        dialogsSpy = appGraph.dialogs();
        googleGpsOnDialogSpy = appGraph.googleGpsOnDialog();
        infoSpy = appGraph.info();
        notificationsSpy = appGraph.notifications();
        remindersSpy = appGraph.reminders();
        schedulerMailboxSpy = appGraph.schedulerMailbox();
        schedulerPositionedSpy = appGraph.schedulerPositioned();
        waitingRoomSpy = appGraph.schedulerPositionWaitingRoom();
        mainLoopEngineSpy = (InstrTestMainLoopEngine) appGraph.mainLoopEngine();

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


    public int nEventsScheduled(@NotNull EEventReport eEventReport) {
        int n = 0;
        for (PacketToServer packet : locStorage.getPacketsWaitingForPosition()) {
            final EPacketToServer ePacketToServer = packet.getEPacketToServer();
            if (ePacketToServer.getSymbol() == 'e')
                if (packet.getVars().get(0).equals(eEventReport.getSymbol()))
                    n++;
        }
        return n;
    }
}