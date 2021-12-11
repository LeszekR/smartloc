package smartloc.truckphone.testImplementations;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.robolectric.RobolectricTestRunner;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.netGsmComm.controller.compression.CompressorTools;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;

import static org.mockito.Mockito.spy;

@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerTestBase {

    protected TestLocTracker locTrackerSpy;

    protected FakeConfig fConfig;
    protected LocStorage fLocStorage;
    protected PositionFactory positionFactorySpy;

    protected LoopTask savePositions;
    protected LoopTask releasePacketsWaiting;

    @Mock protected UtilsTime utilsTimeMock;
    @Mock protected AppState appStateMock;
    @Mock protected LocProvider locProviderMock;
    @Mock protected SchedulerMailbox schedulerMailboxMock;
    @Mock protected SchedulerPositionedWaitingRoom waitingRoomMock;
    @Mock protected Info infoMock;
    @Mock protected MainLoop mainLoopMock;

    @Rule public MockitoRule mockitoRule = MockitoJUnit.rule();


    @Before
    public void setUp() throws Exception {
        fConfig = new FakeConfig();
        fLocStorage = new LocStorage(ApplicationProvider.getApplicationContext());

        positionFactorySpy = spy(new PositionFactory(new CompressorTools(), utilsTimeMock));

        final TestLocTracker testLocTracker = new TestLocTracker(
                fConfig,
                utilsTimeMock,
                appStateMock,
                fLocStorage,
                locProviderMock,
                positionFactorySpy,
                schedulerMailboxMock,
                waitingRoomMock,
                infoMock
        );

        locTrackerSpy = spy(testLocTracker);
        locTrackerSpy.setMainLoop(mainLoopMock);
        locTrackerSpy.createTasks();

        savePositions = testLocTracker.getTask(ELocTask.SAVE_POSITION);
        releasePacketsWaiting = testLocTracker.getTask(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION);

        // uncomment if spy is needed
//        locProviderMock.setListener(locTrackerSpy);
    }

    @After
    public void tearDown() {
        fLocStorage = null;
        locTrackerSpy = null;
    }
}
