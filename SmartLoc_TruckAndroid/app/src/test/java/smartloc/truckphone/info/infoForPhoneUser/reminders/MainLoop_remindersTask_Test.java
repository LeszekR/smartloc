package smartloc.truckphone.info.infoForPhoneUser.reminders;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForPhoneUser.view.sounds.Sound;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.VisibilityChecker;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ActvMainViewModel;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingLock;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestDialogs;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoop;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GSM_SIGNAL_LOST;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.test_helpers.waiting_counters.EWaiter.MainLoop_RUNALLTASKS;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.makeProblemArr;

@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class MainLoop_remindersTask_Test {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private ActvMainViewModel actvMainViewModel;

    private Main main;
    private Config config;
    private MainStorage mainStorage;
    private ReqsStorage reqsStorage;

    private UnitTestMainLoop mainLoopSpy;
    private Reminders remindersSpy;
    private UnitTestDialogs dialogsSpy;
    private Notifications notificationsSpy;
    private Sound soundSpy;
    private Info infoSpy;
    private GoogleGpsOnDialog googleGpsOnDialogSpy;

    @Mock private UtilsTime utilsTimeMock;
    @Mock private AppState appStateMock;
    @Mock private VisibilityChecker visibilityCheckerMock;
    @Mock private MainLoopEngine mainLoopEngineMock;
    @Mock private LocTracker locTrackerMock;
    @Mock private LocActivator locActivatorMock;
    @Mock private SchedulerPositionedWaitingRoom waitingRoomMock;
    @Mock private Sender senderMock;

    private LoopTask remindersTask;
    //    private LoopTask remindersNotificationTask;
    private long timeNow;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        AppGraph appGraph = Main.getMainContext().appGraph;
        main = appGraph.main();
        config = appGraph.config();
        mainStorage = appGraph.mainStorage();
        reqsStorage = appGraph.reqsStorage();
        Util util = appGraph.util();

        dialogsSpy = spy(new UnitTestDialogs(appStateMock, reqsStorage));
        remindersSpy = spy(new Reminders(appStateMock, util, dialogsSpy, reqsStorage));
        notificationsSpy = spy(new Notifications(main));
        soundSpy = spy(new Sound(main));
        googleGpsOnDialogSpy = spy(new GoogleGpsOnDialog(appStateMock));
        infoSpy = spy(new Info(appStateMock, dialogsSpy, googleGpsOnDialogSpy, notificationsSpy, remindersSpy, soundSpy, util));
        mainLoopSpy = spy(new UnitTestMainLoop(config, utilsTimeMock, appStateMock, mainStorage,
                mainLoopEngineMock, locTrackerMock, locActivatorMock, infoSpy, remindersSpy,
                waitingRoomMock, senderMock, util));

        remindersTask = mainLoopSpy.getTask(EMainTask.MAINLOOP_REMINDERS);
//        remindersNotificationTask = mainLoopSpy.getTask(EMainTask.MAINLOOP_REMINDERS_NOTIFICATION);

        // necessary for TaskRunner.enableTask() NOT to set new task.MAINLOOP_REMINDERS.interval
        // when params.taskRestart=false
        doReturn(true).when(mainLoopEngineMock).isRunning();

        resetMocks();
        WaitingLock.activate();
    }

    private void resetMocks() {
        reset(mainLoopSpy, dialogsSpy, remindersSpy, notificationsSpy, infoSpy);
    }

    @After
    public void tearDown() {
        WaitingLock.deactivate();
    }


    // =============================================================================================
    @Test
    public void remindersTask_appNotVisible() {

        makeAppVisible(false);
        remindersTask.setInterval(config.INTERVAL_REMINDER);


        // NO PROBLEMS
        // - reminders stays DISABLED
        // - (reminders-task keeps unchanged interval)
        // - (reminders-task keeps unchanged timeNextRun)
        // - reminders DIALOG is NOT SHOWN (askReminders is not in dialogQueue)
        // - remindersNotification-task stays DISABLED
        // - reminders NOTIFICATION is NOT SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(null).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0,
                false, 0, 1);


        // WITH PROBLEMS
        // - reminders-task is ENABLED
        // - reminders-task gets SHORT interval
        // - reminders-task gets timeNextRun at next MainLoop-tick
        // - reminders DIALOG is NOT SHOWN
        // - remindersNotification-task is ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON, 0,
                true, 1, 0);


        // NEW PROBLEMS appear - app is NOT visible - reminders interval NOT due yet
        // - reminders-task stays ENABLED
        // - reminders-task keeps SHORT interval
        // - reminders-task gets timeNextRun at next MainLoop-tick
        // - reminders DIALOG is NOT SHOWN
        // - remindersNotification-task stays ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON, 0,
                true, 1, 0);


        // Some PROBLEMS HAVE BEEN FIXED - reminders interval NOT due yet
        // - reminders-task stays ENABLED
        // - reminders-task keeps SHORT interval
        // - reminders-task gets timeNextRun at next MainLoop-tick
        // - reminders DIALOG is NOT SHOWN
        // - remindersNotification-task stays ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(GPS_OFF)).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON, 0,
                true, 1, 0);

        // Finally ALL PROBLEMS FIXED
        // - reminders-task is DISABLED
        // - (reminders-task keeps unchanged interval)
        // - (reminders-task keeps unchanged timeNextRun)
        // - reminders DIALOG is NOT SHOWN
        // - remindersNotification-task is DISABLED
        // - reminders NOTIFICATION is NOT SHOWN
        // - reminders NOTIFICATION is CANCELLED
        // ...........................................................
        long lastTime = timeNow;
        incrementTime(11L);
        doReturn(null).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_FAILED_TASK_COMMON, lastTime + config.INTERVAL_FAILED_TASK_COMMON, 0,
                false, 0, 1);
    }

    @Test  // FIXME 0: fix unit test
    public void remindersTask_appVisible() {

        timeNow = 0;
        makeAppVisible(true);
        remindersTask.setInterval(config.INTERVAL_REMINDER);

        // NO PROBLEMS
        // - reminders-task stays DISABLED
        // - (reminders-task keeps unchanged interval)
        // - (reminders-task keeps unchanged timeNextRun)
        // - reminders DIALOG is NOT SHOWN
        // - remindersNotification-task stays DISABLED
        // - reminders NOTIFICATION is NOT SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(null).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0, false, 0, 1);


        // WITH PROBLEMS
        // - reminders-task is ENABLED
        // - reminders-task gets LONG interval (DIALOG was SHOWN)
        // - reminders-task gets timeNextRun at LONG interval
        // - reminders DIALOG is SHOWN
        // - remindersNotification-task is ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // With THE SAME set of PROBLEMS + reminders is DUE to show
        // - reminders-task stays ENABLED
        // - reminders-task keeps LONG interval (DIALOG was SHOWN)
        // - reminders-task gets timeNextRun at LONG interval
        // - reminders DIALOG is SHOWN
        // - remindersNotification-task is ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(config.INTERVAL_REMINDER + 11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // Some but not all problems HAVE BEEN FIXED + reminders NOT DUE yet
        // - reminders-task stays ENABLED
        // - reminders-task keeps LONG interval
        // - reminders-task keeps previous timeNextRun at LONG interval
        // - reminders DIALOG is NOT shown
        // - remindersNotification-task is ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        long oldNextTime = remindersTask.getTimeNextRun();
        incrementTime(config.INTERVAL_REMINDER / 3);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldNextTime, 0,
                true, 1, 0);


        // NEW PROBLEMS appear - reminders interval NOT due yet
        // - reminders-task stays ENABLED
        // - reminders-task keeps LONG interval
        // - reminders timeNextRun is delayed to timeNow + reminders-long-interval
        // - reminders DIALOG is SHOWN immediately
        // - remindersNotification-task is ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(config.INTERVAL_REMINDER / 3);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // Finally again ALL PROBLEMS FIXED - reduced number of problems until zero
        // - reminders-task is DISABLED
        // - (reminders-task keeps unchanged interval)
        // - (reminders-task keeps unchanged timeNextRun)
        // - reminders DIALOG NOT shown
        // - remindersNotification-task is DISABLED
        // - reminders NOTIFICATION is NOT SHOWN
        // - reminders NOTIFICATION is CANCELLED
        // ...........................................................
        long oldInterval = remindersTask.getInterval();
        oldNextTime = remindersTask.getTimeNextRun();
        incrementTime(config.INTERVAL_REMINDER + 11);
        doReturn(null).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldNextTime, 0,
                false, 0, 1);
    }

    @Test  // FIXME 0: fix unit test
    public void remindersTask_transition_VisibleNotVisible() {

        long oldTimeNextRun, oldInterval;
//        doReturn(true).when(remindersSpy).shouldRunRemindersNow(any(ProblemArr.class));
        doReturn(makeProblemArr(PERMISSION_LOC_OFF)).when(appStateMock).checkForReminders();

        // WITH PROBLEMS - NOT visible => visible
        // - reminders-task stays ENABLED
        // - reminders-task keeps LONG interval
        // - reminders timeNextRun is delayed to timeNow + reminders-long-interval
        // - reminders DIALOG is SHOWN immediately
        // - remindersNotification-task is ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        resetReminderTasks();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0,
                false, 0, 0);

        // app NOT visible
        makeAppVisible(false);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON, 0,
                true, 1, 0);

        // app VISIBLE
        makeAppVisible(true);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // WITH PROBLEMS - visible => NOT visible 
        // - reminders-task stays ENABLED
        // - reminders-task keeps LONG interval
        // - reminders timeNextRun is delayed to timeNow + reminders-long-interval
        // - reminders DIALOG is SHOWN immediately
        // - remindersNotification-task is ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForReminders();
        resetReminderTasks();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0,
                false, 0, 0);

        makeAppVisible(true);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);

        // App NOT visible - BEFORE reminderTask.timeNextRun
        oldTimeNextRun = remindersTask.getTimeNextRun();
        makeAppVisible(false);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldTimeNextRun, 0,
                true, 1, 0);

        // app VISIBLE again - BEFORE reminderTask.timeNextRun
        makeAppVisible(true);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldTimeNextRun, 0,
                true, 1, 0);

        // App NOT visible - AFTER reminderTask.timeNextRun
        makeAppVisible(false);
        incrementTime(config.INTERVAL_REMINDER + 11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON, 0,
                true, 1, 0);

        // App VISIBLE again - AFTER reminderTask.timeNextRun
        makeAppVisible(true);
        incrementTime(config.INTERVAL_REMINDER + 11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);


        // NO PROBLEMS - NOT visible => visible
        // - reminders-task stays ENABLED
        // - reminders-task keeps LONG interval
        // - reminders timeNextRun is delayed to timeNow + reminders-long-interval
        // - reminders DIALOG is SHOWN immediately
        // - remindersNotification-task is ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................

        // NOT visible - WITH PROBLEMS
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForReminders();
        resetReminderTasks();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0,
                false, 0, 0);

        makeAppVisible(false);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON, 0,
                true, 1, 0);

        // NOT visible - PROBLEMS FIXED
        oldTimeNextRun = remindersTask.getTimeNextRun();
        oldInterval = remindersTask.getInterval();
        doReturn(null).when(appStateMock).checkForReminders();
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun, 0,
                false, 0, 1);

        // VISIBLE - NO problems
        makeAppVisible(true);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun, 0,
                false, 0, 1);


        // NO PROBLEMS - visible => NOT visible
        // - reminders-task stays ENABLED
        // - reminders-task keeps LONG interval
        // - reminders timeNextRun is delayed to timeNow + reminders-long-interval
        // - reminders DIALOG is SHOWN immediately
        // - remindersNotification-task is ENABLED
        // - reminders NOTIFICATION is SHOWN
        // - reminders NOTIFICATION is NOT CANCELLED
        // ...........................................................

        // VISIBLE - WITH PROBLEMS
        resetReminderTasks();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0, 0,
                false, 0, 0);

        makeAppVisible(true);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForReminders();
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER, 1,
                true, 1, 0);

        // VISIBLE - PROBLEMS FIXED
        doReturn(null).when(appStateMock).checkForReminders();
        incrementTime(11);
        oldTimeNextRun = remindersTask.getTimeNextRun();
        oldInterval = remindersTask.getInterval();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun, 0,
                false, 0, 1);

        // NOT visible - NO problems
        makeAppVisible(false);
        incrementTime(config.INTERVAL_REMINDER + 11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun, 0,
                false, 0, 1);
    }

    private void mainLoopRunAllTasks_WaitForFinish() {
        WaitingThread waitingThread = WaitingUtils.lockAndStartWaiting(TAG, "MainLoop_RUNALLTASKS",
                0, 1000, 50, true,
                MainLoop_RUNALLTASKS);

        mainLoopSpy.runAllTasks();

        joinWaitingThread(waitingThread);
    }


    // =============================================================================================
    private void makeAppVisible(boolean visible) {
        doReturn(visible).when(appStateMock).isAppVisible();
    }

    private void resetReminderTasks() {
        remindersTask.setActive(false);
        remindersTask.setInterval(config.INTERVAL_REMINDER);
        remindersTask.setTimeNextRun(0);
//        remindersNotificationTask.setActive(false);
//        remindersNotificationTask.setTimeNextRun(0);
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

//        assertEquals("remindNotifTaskActive", remindNotifTaskActive, remindersNotificationTask.isActive());

        verify(dialogsSpy, times(remindDialogShows)).askReminders();
        verify(dialogsSpy, never()).repeatReminders();

        verify(notificationsSpy, times(showRemindNotif)).showAskReminders();
        verify(notificationsSpy, times(cancelRemindNotif)).cancelAskReminders();

        resetMocks();
    }
}
