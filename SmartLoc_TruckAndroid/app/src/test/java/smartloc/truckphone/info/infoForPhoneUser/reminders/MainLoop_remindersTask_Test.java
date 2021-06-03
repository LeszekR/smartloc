package smartloc.truckphone.info.infoForPhoneUser.reminders;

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
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.testImplementations.SpyDialogs;
import smartloc.truckphone.testImplementations.SpyMainLoop;
import smartloc.truckphone.unitTestTools.EUnitTestException;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SIGNAL_LOST;
import static smartloc.truckphone.unitTestTools.UnitTestUtils.makeProblemArr;

@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class MainLoop_remindersTask_Test {

    private final String TAG = getClass().getSimpleName();

    private Main main;
    private Config config;
    private MainStorage mainStorage;
    private ReqsStorage reqsStorage;

    private SpyMainLoop mainLoopSpy;
    private Reminders remindersSpy;
    private SpyDialogs dialogsSpy;
    private Notifications notificationsSpy;
    private Info infoSpy;

    @Mock private UtilsTime utilsTimeMock;
    @Mock private AppState appStateMock;
    @Mock private MainLoopEngine mainLoopEngineMock;
    @Mock private LocTracker locTrackerMock;
    @Mock private LocActivator locActivatorMock;
    @Mock private SchedulerPositionedWaitingRoom waitingRoomMock;
    @Mock private Sender senderMock;

    private LoopTask remindersTask;
    private LoopTask remindersNotificationTask;
    private long timeNow;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        AppGraph appGraph = Main.getMainContext().appGraph;
        main = appGraph.main();
        config = appGraph.config();
        mainStorage = appGraph.mainStorage();
        reqsStorage = appGraph.reqsStorage();

        dialogsSpy = spy(new SpyDialogs(appStateMock, reqsStorage));
        remindersSpy = spy(new Reminders(appStateMock, dialogsSpy, reqsStorage));
        notificationsSpy = spy(new Notifications(main));
        infoSpy = spy(new Info(appStateMock, dialogsSpy, notificationsSpy, remindersSpy));
        mainLoopSpy = spy(new SpyMainLoop(config, utilsTimeMock, appStateMock, mainStorage,
                mainLoopEngineMock, locTrackerMock, locActivatorMock, infoSpy, remindersSpy,
                waitingRoomMock, senderMock));

        remindersTask = mainLoopSpy.getTask(EMainTask.REMINDERS);
        remindersNotificationTask = mainLoopSpy.getTask(EMainTask.REMINDERS_NOTIFICATION);

        // necessary for TaskRunner.enableTask() NOT to set new task.REMINDERS.interval
        // when params.taskRestart=false
        doReturn(true).when(mainLoopEngineMock).isRunning();

        resetMocks();
    }

    private void resetMocks() {
        reset(mainLoopSpy, dialogsSpy, remindersSpy, notificationsSpy, infoSpy);
    }


    // =============================================================================================
    @Test
    public void remindersTask_appNotVisible() {

        makeAppVisible(false);
        remindersTask.setInterval(config.INTERVAL_REMINDER);

        // NO PROBLEMS
        // - reminder stays DISABLED
        // - (reminder-task keeps unchanged interval)
        // - (reminder-task keeps unchanged timeNextRun)
        // - reminder DIALOG is NOT SHOWN (askReminders is not in dialogQueue)
        // - reminderNotification-task stays DISABLED
        // - reminder NOTIFICATION is NOT SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(null).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0,
                false, 0, 0);


        // WITH PROBLEMS
        // - reminder-task is ENABLED
        // - reminder-task gets SHORT interval
        // - reminder-task gets timeNextRun at next MainLoop-tick
        // - reminder DIALOG is NOT SHOWN
        // - reminderNotification-task is ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, SIGNAL_LOST)).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_BASE, timeNow + config.INTERVAL_BASE, 0,
                true, 1, 0);


        // NEW PROBLEMS appear - app is NOT visible - reminder interval NOT due yet
        // - reminder-task stays ENABLED
        // - reminder-task keeps SHORT interval
        // - reminder-task gets timeNextRun at next MainLoop-tick
        // - reminder DIALOG is NOT SHOWN
        // - reminderNotification-task stays ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_BASE, timeNow + config.INTERVAL_BASE, 0,
                true, 1, 0);


        // Some PROBLEMS HAVE BEEN FIXED - reminder interval NOT due yet
        // - reminder-task stays ENABLED
        // - reminder-task keeps SHORT interval
        // - reminder-task gets timeNextRun at next MainLoop-tick
        // - reminder DIALOG is NOT SHOWN
        // - reminderNotification-task stays ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(GPS_OFF)).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_BASE, timeNow + config.INTERVAL_BASE, 0,
                true, 1, 0);

        // Finally ALL PROBLEMS FIXED
        // - reminder-task is DISABLED
        // - (reminder-task keeps unchanged interval)
        // - (reminder-task keeps unchanged timeNextRun)
        // - reminder DIALOG is NOT SHOWN
        // - reminderNotification-task is DISABLED
        // - reminder NOTIFICATION is NOT SHOWN
        // - reminder NOTIFICATION is CANCELLED
        // ...........................................................
        long lastTime = timeNow;
        incrementTime(11L);
        doReturn(null).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_BASE, lastTime + config.INTERVAL_BASE, 0,
                false, 0, 1);
    }

    @Test
    public void remindersTask_appVisible() {

        timeNow = 0;
        makeAppVisible(true);
        remindersTask.setInterval(config.INTERVAL_REMINDER);

        // NO PROBLEMS
        // - reminder-task stays DISABLED
        // - (reminder-task keeps unchanged interval)
        // - (reminder-task keeps unchanged timeNextRun)
        // - reminder DIALOG is NOT SHOWN
        // - reminderNotification-task stays DISABLED
        // - reminder NOTIFICATION is NOT SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(null).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0, false, 0, 0);


        // WITH PROBLEMS
        // - reminder-task is ENABLED
        // - reminder-task gets LONG interval (DIALOG was SHOWN)
        // - reminder-task gets timeNextRun at LONG interval
        // - reminder DIALOG is SHOWN
        // - reminderNotification-task is ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, SIGNAL_LOST)).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // With THE SAME set of PROBLEMS + reminder is DUE to show
        // - reminder-task stays ENABLED
        // - reminder-task keeps LONG interval (DIALOG was SHOWN)
        // - reminder-task gets timeNextRun at LONG interval
        // - reminder DIALOG is SHOWN
        // - reminderNotification-task is ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(config.INTERVAL_REMINDER + 11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, SIGNAL_LOST)).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // Some but not all problems HAVE BEEN FIXED + reminder NOT DUE yet
        // - reminder-task stays ENABLED
        // - reminder-task keeps LONG interval
        // - reminder-task keeps previous timeNextRun at LONG interval
        // - reminder DIALOG is NOT shown
        // - reminderNotification-task is ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        long oldNextTime = remindersTask.getTimeNextRun();
        incrementTime(config.INTERVAL_REMINDER / 3);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, SIGNAL_LOST)).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldNextTime, 0,
                true, 1, 0);


        // NEW PROBLEMS appear - reminder interval NOT due yet
        // - reminder-task stays ENABLED
        // - reminder-task keeps LONG interval
        // - reminder timeNextRun is delayed to timeNow + reminder-long-interval
        // - reminder DIALOG is SHOWN immediately
        // - reminderNotification-task is ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(config.INTERVAL_REMINDER / 3);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // Finally again ALL PROBLEMS FIXED - reduced number of problems until zero
        // - reminder-task is DISABLED
        // - (reminder-task keeps unchanged interval)
        // - (reminder-task keeps unchanged timeNextRun)
        // - reminder DIALOG NOT shown
        // - reminderNotification-task is DISABLED
        // - reminder NOTIFICATION is NOT SHOWN
        // - reminder NOTIFICATION is CANCELLED
        // ...........................................................
        long oldInterval = remindersTask.getInterval();
        oldNextTime = remindersTask.getTimeNextRun();
        incrementTime(config.INTERVAL_REMINDER + 11);
        doReturn(null).when(appStateMock).checkForReminders();
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                false, oldInterval, oldNextTime, 0,
                false, 0, 1);
    }

    @Test
    public void remindersTask_transition_VisibleNotVisible() {

        long oldTimeNextRun;
//        doReturn(true).when(remindersSpy).shouldRunOnStart(any(ProblemArr.class));
        doReturn(makeProblemArr(PERMISSION_LOC_OFF)).when(appStateMock).checkForReminders();

        // WITH PROBLEMS - NOT visible => visible
        // - reminder-task stays ENABLED
        // - reminder-task keeps LONG interval
        // - reminder timeNextRun is delayed to timeNow + reminder-long-interval
        // - reminder DIALOG is SHOWN immediately
        // - reminderNotification-task is ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        resetReminderTasks();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0,
                false, 0, 0);

        // app NOT visible
        makeAppVisible(false);
        incrementTime(11);
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_BASE, timeNow + config.INTERVAL_BASE, 0,
                true, 1, 0);

        // app VISIBLE
        makeAppVisible(true);
        incrementTime(11);
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // WITH PROBLEMS - visible => NOT visible 
        // - reminder-task stays ENABLED
        // - reminder-task keeps LONG interval
        // - reminder timeNextRun is delayed to timeNow + reminder-long-interval
        // - reminder DIALOG is SHOWN immediately
        // - reminderNotification-task is ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, SIGNAL_LOST)).when(appStateMock).checkForReminders();
        resetReminderTasks();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0,
                false, 0, 0);

        makeAppVisible(true);
        incrementTime(11);
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);

        // App NOT visible - BEFORE reminderTask.timeNextRun
        oldTimeNextRun = remindersTask.getTimeNextRun();
        makeAppVisible(false);
        incrementTime(11);
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldTimeNextRun, 0,
                true, 1, 0);

        // app VISIBLE again - BEFORE reminderTask.timeNextRun
        makeAppVisible(true);
        incrementTime(11);
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldTimeNextRun, 0,
                true, 1, 0);

        // App NOT visible - AFTER reminderTask.timeNextRun
        makeAppVisible(false);
        incrementTime(config.INTERVAL_REMINDER + 11);
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_BASE, timeNow + config.INTERVAL_BASE, 0,
                true, 1, 0);

        // App VISIBLE again - AFTER reminderTask.timeNextRun
        makeAppVisible(true);
        incrementTime(config.INTERVAL_REMINDER + 11);
        mainLoopSpy.runAllTasks(null);
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // NO PROBLEMS - NOT visible => visible
        // - reminder-task stays ENABLED
        // - reminder-task keeps LONG interval
        // - reminder timeNextRun is delayed to timeNow + reminder-long-interval
        // - reminder DIALOG is SHOWN immediately
        // - reminderNotification-task is ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................
        // TU PRZERWAŁEM - continue the test + (optionally: - remindersSpy returns false on same
        // problems against doReturn above - this makes the test fail - workaround: adding problems
        // - fix this mock return if necessary, leave it if not)


        // NO PROBLEMS - visible => NOT visible 
        // - reminder-task stays ENABLED
        // - reminder-task keeps LONG interval
        // - reminder timeNextRun is delayed to timeNow + reminder-long-interval
        // - reminder DIALOG is SHOWN immediately
        // - reminderNotification-task is ENABLED
        // - reminder NOTIFICATION is SHOWN
        // - reminder NOTIFICATION is NOT CANCELLED
        // ...........................................................

    }

    private void makeAppVisible(boolean visible) {
        doReturn(visible).when(appStateMock).isAppVisible();
    }

    private void resetReminderTasks() {
        remindersTask.setActive(false);
        remindersTask.setInterval(config.INTERVAL_REMINDER);
        remindersTask.setTimeNextRun(0);
        remindersNotificationTask.setActive(false);
        remindersNotificationTask.setTimeNextRun(0);
    }

    private void incrementTime(long increment) {
        timeNow += increment;
        doReturn(timeNow).when(utilsTimeMock).nowMillis();
    }

    private void assertReminderTasksDialogNotif(
            boolean remindTaskActive, long remindTaskInterval, long remindTaskTimeNext, int remindDialogShows,
            boolean remindNotifTaskActive, int showRemindNotif, int cancelRemindNotif) {

        assertEquals("remindTaskActive", remindTaskActive, remindersTask.isActive());

        if (remindTaskActive)
            assertEquals("remindTaskInterval", remindTaskInterval, remindersTask.getInterval());

        assertEquals("remindTaskTimeNext", remindTaskTimeNext, remindersTask.getTimeNextRun());

        assertEquals("remindNotifTaskActive", remindNotifTaskActive, remindersNotificationTask.isActive());

        verify(dialogsSpy, times(remindDialogShows)).askReminders();
        verify(dialogsSpy, never()).repeatReminders();

        verify(notificationsSpy, times(showRemindNotif)).showAskReminders();
        verify(notificationsSpy, times(cancelRemindNotif)).cancelAskReminders();

        resetMocks();
    }

    // TODO 0: test reminderNotification - show, cancel
    @Test
    public void remindersNotificationTask() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }
}


// NO PROBLEMS - app NOT VISIBLE
// - reminder stays DISABLED
// - reminder NOTIFICATION is NOT SHOWN
// - reminderNotification-task stays DISABLED
// - reminder DIALOG is NOT SHOWN (askReminders is not in dialogQueue)
// ...........................................................


// NO PROBLEMS - app becomes VISIBLE
// - reminder stays DISABLED
// - reminder NOTIFICATION is NOT SHOWN
// - reminderNotification-task stays DISABLED
// - reminder DIALOG is NOT SHOWN (askReminders is not in dialogQueue)
// ...........................................................


// WITH PROBLEMS - app NOT VISIBLE
// - reminder-task is ENABLED
// - reminder-task gets SHORT interval
// - reminderNotification-task is ENABLED
// - reminder DIALOG is NOT SHOWN (askReminders is not in dialogQueue)
// - reminder NOTIFICATION is SHOWN
// ...........................................................


// WITH PROBLEMS - app becomes VISIBLE
// - reminder-task stays ENABLED
// - reminder-task gets LONG interval (DIALOG was SHOWN)
// - reminderNotification-task is ENABLED
// - reminder DIALOG is SHOWN
// - reminder NOTIFICATION is NOT CANCELLED
// ...........................................................


// With THE SAME set of PROBLEMS - app is VISIBLE - reminder interval passed
//  - MainLoop: next call to show reminders + no new problems => shows only after reminders-interval
// - reminder-task stays ENABLED
// - reminder-task keeps LONG interval
// - reminder DIALOG is SHOWN
// - reminder NOTIFICATION is NOT CANCELLED
// ...........................................................


// Some problems HAVE BEEN FIXED - app is VISIBLE - reminder interval NOT due yet
// - reminder-task stays ENABLED
// - reminder-task keeps LONG interval
// - reminder DIALOG is NOT SHOWN (waits for interval to expire)
// - reminder NOTIFICATION is NOT CANCELLED
// ...........................................................


// NEW problems appear - app is VISIBLE - reminder interval NOT due yet
// - reminder-task stays ENABLED
// - reminder DIALOG is SHOWN IMMEDIATELY
// - reminder-task keeps LONG interval
// - reminder-task timeNextRun is reset to now + successInterval
// - reminder NOTIFICATION is NOT CANCELLED
// ...........................................................


// NEW problems appear - app is NOT visible - reminder interval NOT due yet
// - reminder-task stays ENABLED
// - reminder-task gets SHORT interval
// - reminder DIALOG is NOT SHOWN (waits for interval to expire)
// - reminder NOTIFICATION is NOT CANCELLED
// ...........................................................


// Finally again NO PROBLEMS - app NOT visible - subsequent calls have reduced number of
//  problems until zero => at next reminders-interval does not show at all
// - reminder-task is DISABLED
// - reminder DIALOG is dropped from dialogQueue
// - reminder DIALOG is NOT SHOWN
// - reminder NOTIFICATION is CANCELLED
// ...........................................................


// Finally again NO PROBLEMS - app NOT visible - subsequent calls have reduced number of
//  problems until zero => at next reminders-interval does not show at all
// - reminder-task is DISABLED
// - reminder DIALOG is dropped from dialogQueue
// - reminder DIALOG is NOT SHOWN
// - reminder NOTIFICATION is CANCELLED
// ...........................................................


// Finally again NO PROBLEMS - app VISIBLE - subsequent calls have reduced number of
//  problems until zero => at next reminders-interval does not show at all
// - reminder-task is DISABLED
// - reminder DIALOG is dropped from dialogQueue
// - reminder DIALOG is NOT SHOWN
// - reminder NOTIFICATION is CANCELLED
// ...........................................................

