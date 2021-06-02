package smartloc.truckphone.main.controller.main.mainLoop;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.testImplementations.SpyMainLoop;
import smartloc.truckphone.unitTestTools.EUnitTestException;

import static org.mockito.Mockito.spy;

@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class MainLoop_remindersTask_Test {


    private final String TAG = getClass().getSimpleName();

    private FakeConfig config;
    private UtilsTime utilsTime;

    private SpyMainLoop mainLoopSpy;
    private Reminders remindersSpy;
    private Dialogs dialogsSpy;
    private Notifications notificationsSpy;
    private Info infoSpy;

    @Mock private Main mainMock;
    @Mock private AppState appStateMock;
    @Mock private MainLoopEngine mainLoopEngineMock;
    @Mock private MainStorage mainStorageMock;
    @Mock private ReqsStorage reqsStorageMock;
    @Mock private LocTracker locTrackerMock;
    @Mock private LocActivator locActivatorMock;
    @Mock private SchedulerPositionedWaitingRoom waitingRoomMock;
    @Mock private Sender senderMock;

    private LoopTask remindersTask;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        utilsTime = new UtilsTime();
        config = new FakeConfig();

        dialogsSpy = spy(new Dialogs(appStateMock, reqsStorageMock));
        remindersSpy = spy(new Reminders(appStateMock, dialogsSpy, reqsStorageMock));
        notificationsSpy = spy(new Notifications(mainMock));
        infoSpy = spy(new Info(appStateMock, dialogsSpy, notificationsSpy, remindersSpy));
        mainLoopSpy = spy(new SpyMainLoop(config, utilsTime, appStateMock, mainStorageMock,
                mainLoopEngineMock, locTrackerMock, locActivatorMock, infoSpy, remindersSpy,
                waitingRoomMock, senderMock));

        remindersTask = mainLoopSpy.getTask(EMainTask.REMINDERS);
    }

    // TODO 0: test: when reminders disabled, and now enabled with some problems:
    //  - reminders are immediately scheduled at the end of dialogQueue (with empty queue - shown immediately)
    //  - EMainTask.REMINDER interval is initially short (test with app not visible or other dialog on top)
    //  - EMainTask.REMINDER interval becomes long (1 hr) after first show of Reminders dialog (show app / close other dialog)
    //  - MainLoop: next call to show reminders + no new problems => shows only after reminders-interval
    //  - MainLoop: next call to show reminders + some problems fixed => shows only after reminders-interval
    //  - MainLoop: next call to show reminders + has new problems => shows immediately
    //  - MainLoop: subsequent calls have reduced number of problems until zero => at next reminders-interval does not show at all
    @Test
    public void remindersTask_appNotVisible() {

        // TU PRZERWAŁEM - verify all scenarions for app visible and not - then implement the tests

        // NO PROBLEMS
        // - reminder stays disabled
        // - reminder notification is NOT shown
        // - reminderNotification task stays disabled (?)
        // - reminder dialog is NOT shown (askReminders is not in dialogQueue)
        // ...........................................................

        
        // WITH PROBLEMS
        // - reminder task is enabled
        // - reminder task gets SHORT interval
        // - reminderNotification task is enabled (?)
        // - reminder dialog is NOT shown (askReminders is not in dialogQueue)
        // - reminder notification is shown
        // ...........................................................


        // NEW problems appear - app is NOT visible - reminder interval NOT due yet
        // - reminder task stays enabled
        // - reminder task gets SHORT interval
        // - reminder dialog is NOT shown (waits for interval to expire)
        // - reminder notification is NOT cancelled
        // ...........................................................


        // Some problems HAVE BEEN FIXED - reminder interval NOT due yet
        // - reminder task stays enabled
        // - reminder task keeps SHORT interval
        // - reminder dialog is NOT shown
        // - reminder notification is NOT cancelled
        // ...........................................................


        // Finally again NO PROBLEMS - subsequent calls have reduced number of
        //  problems until zero => at next reminders-interval does not show at all
        // - reminder task is disabled
        // - reminder dialog is dropped from dialogQueue
        // - reminder dialog is NOT shown
        // - reminder notification is cancelled
        // ...........................................................
    }

    @Test
    public void remindersTask_appVisible() {

        // NO PROBLEMS
        // - reminder stays disabled
        // - reminder notification is NOT shown
        // - reminderNotification task stays disabled (?)
        // - reminder dialog is NOT shown (askReminders is not in dialogQueue)
        // ...........................................................


        // WITH PROBLEMS
        // - reminder task stays enabled
        // - reminder task gets LONG interval (dialog was shown)
        // - reminderNotification task is enabled (?)
        // - reminder dialog is shown
        // - reminder notification is NOT cancelled
        // ...........................................................


        // With THE SAME set of PROBLEMS - reminder interval passed
        //  - MainLoop: next call to show reminders + no new problems => shows only after reminders-interval
        // - reminder task stays enabled
        // - reminder task keeps LONG interval
        // - reminder dialog is shown
        // - reminder notification is NOT cancelled
        // ...........................................................


        // Some problems HAVE BEEN FIXED - reminder interval NOT due yet
        // - reminder task stays enabled
        // - reminder task keeps LONG interval
        // - reminder dialog is NOT shown (waits for interval to expire)
        // - reminder notification is NOT cancelled
        // ...........................................................


        // NEW problems appear - reminder interval NOT due yet
        // - reminder task stays enabled
        // - reminder dialog is SHOWN IMMEDIATELY
        // - reminder task keeps LONG interval
        // - reminder task timeNextRun is reset to now + successInterval
        // - reminder notification is NOT cancelled
        // ...........................................................


        // Finally again NO PROBLEMS - subsequent calls have reduced number of
        //  problems until zero => at next reminders-interval does not show at all
        // - reminder task is disabled
        // - reminder dialog is dropped from dialogQueue
        // - reminder dialog is NOT shown
        // - reminder notification is cancelled
        // ...........................................................

    }

    // TODO 0: test reminderNotification - show, cancel
    @Test
    public void remindersNotificationTask() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }
}


// NO PROBLEMS - app NOT VISIBLE
// - reminder stays disabled
// - reminder notification is NOT shown
// - reminderNotification task stays disabled (?)
// - reminder dialog is NOT shown (askReminders is not in dialogQueue)
// ...........................................................


// NO PROBLEMS - app becomes VISIBLE
// - reminder stays disabled
// - reminder notification is NOT shown
// - reminderNotification task stays disabled (?)
// - reminder dialog is NOT shown (askReminders is not in dialogQueue)
// ...........................................................


// WITH PROBLEMS - app NOT VISIBLE
// - reminder task is enabled
// - reminder task gets SHORT interval
// - reminderNotification task is enabled (?)
// - reminder dialog is NOT shown (askReminders is not in dialogQueue)
// - reminder notification is shown
// ...........................................................


// WITH PROBLEMS - app becomes VISIBLE
// - reminder task stays enabled
// - reminder task gets LONG interval (dialog was shown)
// - reminderNotification task is enabled (?)
// - reminder dialog is shown
// - reminder notification is NOT cancelled
// ...........................................................


// With THE SAME set of PROBLEMS - app is VISIBLE - reminder interval passed
//  - MainLoop: next call to show reminders + no new problems => shows only after reminders-interval
// - reminder task stays enabled
// - reminder task keeps LONG interval
// - reminder dialog is shown
// - reminder notification is NOT cancelled
// ...........................................................


// Some problems HAVE BEEN FIXED - app is VISIBLE - reminder interval NOT due yet
// - reminder task stays enabled
// - reminder task keeps LONG interval
// - reminder dialog is NOT shown (waits for interval to expire)
// - reminder notification is NOT cancelled
// ...........................................................


// NEW problems appear - app is VISIBLE - reminder interval NOT due yet
// - reminder task stays enabled
// - reminder dialog is SHOWN IMMEDIATELY
// - reminder task keeps LONG interval
// - reminder task timeNextRun is reset to now + successInterval
// - reminder notification is NOT cancelled
// ...........................................................


// NEW problems appear - app is NOT visible - reminder interval NOT due yet
// - reminder task stays enabled
// - reminder task gets SHORT interval
// - reminder dialog is NOT shown (waits for interval to expire)
// - reminder notification is NOT cancelled
// ...........................................................


// Finally again NO PROBLEMS - app NOT visible - subsequent calls have reduced number of
//  problems until zero => at next reminders-interval does not show at all
// - reminder task is disabled
// - reminder dialog is dropped from dialogQueue
// - reminder dialog is NOT shown
// - reminder notification is cancelled
// ...........................................................


// Finally again NO PROBLEMS - app NOT visible - subsequent calls have reduced number of
//  problems until zero => at next reminders-interval does not show at all
// - reminder task is disabled
// - reminder dialog is dropped from dialogQueue
// - reminder dialog is NOT shown
// - reminder notification is cancelled
// ...........................................................


// Finally again NO PROBLEMS - app VISIBLE - subsequent calls have reduced number of
//  problems until zero => at next reminders-interval does not show at all
// - reminder task is disabled
// - reminder dialog is dropped from dialogQueue
// - reminder dialog is NOT shown
// - reminder notification is cancelled
// ...........................................................

