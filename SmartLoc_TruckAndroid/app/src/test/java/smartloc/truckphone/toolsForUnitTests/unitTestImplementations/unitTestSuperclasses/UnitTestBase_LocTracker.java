package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.robolectric.RobolectricTestRunner;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.netGsmComm.controller.compression.CompressorTools;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules.UnitTestDependenciesSetter;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestLocTracker;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoop;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

@Ignore("base class for others to inherit and run tests, ignore here to stop showing red during tests")
@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class UnitTestBase_LocTracker {

    protected UnitTestLocTracker locTrackerSpy;

    protected LoopTask savePositions;
    protected LoopTask releasePacketsWaiting;

    protected UnitTestConfig config;
    protected LocStorage LocStorage;
    protected PositionFactory positionFactorySpy;

    @Mock protected UtilsTime utilsTimeMock;
    @Mock protected AppState appStateMock;
    @Mock protected LocReceiver locReceiverSpy;
    @Mock protected SchedulerMailbox schedulerMailboxMock;
    @Mock protected SchedulerPositionedWaitingRoom waitingRoomMock;
    @Mock protected Info infoMock;
    @Mock protected MainLoop mainLoopMock;

    @Rule public MockitoRule mockitoRule = MockitoJUnit.rule();


    @Before
    public void setUp() throws Exception {
        config = new UnitTestConfig();
        LocStorage = new LocStorage(ApplicationProvider.getApplicationContext());

        positionFactorySpy = spy(new PositionFactory(new CompressorTools(), utilsTimeMock));

        final UnitTestLocTracker testLocTracker = new UnitTestLocTracker(
                config,
                utilsTimeMock,
                appStateMock,
                LocStorage,
                locReceiverSpy,
                positionFactorySpy,
                schedulerMailboxMock,
                waitingRoomMock
        );

        locTrackerSpy = spy(testLocTracker);

        new UnitTestDependenciesSetter().reCreateAllDependencies(
                locTrackerSpy, locReceiverSpy, mock(UnitTestMainLoop.class), null, null, infoMock, null, null);

        savePositions = locTrackerSpy.getTask(ELocTask.LOCTRACK_SAVE_POSITION);
        releasePacketsWaiting = locTrackerSpy.getTask(ELocTask.LOCTRACK_RELEASE_PACKETS_WITH_LOCATION);
    }

    @After
    public void tearDown() {
        LocStorage = null;
        locTrackerSpy = null;
    }

    @Ignore("base class for others to inherit and run tests, ignore here to stop showing red during tests")
    @Test
    public void noTest() {
        // only for Android Studio to stop showing it red while running all unit tests
    }
}
