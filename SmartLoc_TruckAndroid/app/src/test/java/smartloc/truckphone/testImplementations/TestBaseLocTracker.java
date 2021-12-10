package smartloc.truckphone.testImplementations;

import org.junit.Before;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import smartloc.truckphone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;

import static org.mockito.Mockito.spy;


public class TestBaseLocTracker {

    protected TestLocTracker locTrackerSpy;

    @Mock protected Config configMock;
    @Mock protected UtilsTime utilsTimeMock;
    @Mock protected AppState appStateMock;
    @Mock protected LocStorage locStorageMock;
    @Mock protected LocProvider locProviderMock;
    @Mock protected PositionFactory positionFactoryMock;
    @Mock protected SchedulerMailbox schedulerMailboxMock;
    @Mock protected SchedulerPositionedWaitingRoom waitingRoomMock;
    @Mock protected Info infoMock;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        locTrackerSpy = spy(new TestLocTracker(
                configMock,
                utilsTimeMock,
                appStateMock,
                locStorageMock,
                locProviderMock,
                positionFactoryMock,
                schedulerMailboxMock,
                waitingRoomMock,
                infoMock
        ));

        // uncomment if spy is needed
//        locProviderMock.setListener(locTrackerSpy);
    }
}
