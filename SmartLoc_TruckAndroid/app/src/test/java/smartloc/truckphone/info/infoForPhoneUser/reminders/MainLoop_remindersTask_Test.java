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
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ActvMainViewModel;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingLock;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestDialogs;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMain;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoop;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoopEngine;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.main.controller.requirements.EProblem.GPS_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.GSM_SIGNAL_LOST;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_LOC_OFF;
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
    @Mock private UnitTestMainLoopEngine mainLoopEngineMock;
    @Mock private LocTracker locTrackerMock;
    @Mock private LocActivator locActivatorMock;
    @Mock private SchedulerPositionedWaitingRoom waitingRoomMock;
    @Mock private Sender senderMock;

    private LoopTask remindersTask;
    private long timeNow;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // TU PRZERWAEM - make unit test use UnitTestMain etc - otherwise MainLoopEngine runs MainLoop not UnitTestMainLoop
//        main = new UnitTestMain();
//        main.onCreate();
//        AppGraph appGraph = main.appGraph;

//        dialogsSpy = (UnitTestDialogs) appGraph.dialogs();
//        remindersSpy = appGraph.reminders();
//        notificationsSpy = appGraph.notifications();
//        soundSpy = appGraph.sound();
//        googleGpsOnDialogSpy = appGraph.googleGpsOnDialog();
//        infoSpy = appGraph.info();
//        mainLoopSpy = (UnitTestMainLoop) appGraph.mainLoop();

        AppGraph appGraph = UnitTestMain.getMainContext().appGraph;
        main = appGraph.main();
        config = appGraph.config();
        mainStorage = appGraph.mainStorage();
        reqsStorage = appGraph.reqsStorage();
        Util util = appGraph.util();

        mainLoopSpy.stop();

        dialogsSpy = spy(new UnitTestDialogs(appStateMock, reqsStorage));
        remindersSpy = spy(new Reminders(appStateMock, dialogsSpy, reqsStorage));
        notificationsSpy = spy(new Notifications(main));
        soundSpy = spy(new Sound(main));
        googleGpsOnDialogSpy = spy(new GoogleGpsOnDialog(appStateMock));
        infoSpy = spy(new Info(appStateMock, dialogsSpy, googleGpsOnDialogSpy, notificationsSpy, remindersSpy, soundSpy, util));
        mainLoopSpy = spy(new UnitTestMainLoop(config, utilsTimeMock, appStateMock, mainStorage,
                mainLoopEngineMock, locTrackerMock, locActivatorMock, infoSpy, remindersSpy,
                waitingRoomMock, senderMock, util));
        mainLoopSpy.reCreateSpyDependencies(
                mainLoopEngineMock, locTrackerMock, locActivatorMock, infoSpy, remindersSpy);

        remindersTask = mainLoopSpy.getTask(EMainTask.MAINLOOP_REMINDERS);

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
        // - remindersDialog stays DISABLED
        // - (remindersDialog-task keeps unchanged interval)
        // - (remindersDialog-task keeps unchanged timeNextRun)
        // - remindersDialog DIALOG is NOT SHOWN (askReminders is not in dialogQueue)
        // - remindersDialog NOTIFICATION is NOT SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(null).when(appStateMock).checkForReminders();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0,
                0,
                0, 1);


        // WITH PROBLEMS
        // - remindersDialog-task is ENABLED
        // - remindersDialog-task gets SHORT interval
        // - remindersDialog-task gets timeNextRun at next MainLoop-tick
        // - remindersDialog DIALOG is NOT SHOWN
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForLocatingNow();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON,
                0,
                1, 0);


        // NEW PROBLEMS appear - app is NOT visible - remindersDialog interval NOT due yet
        // - remindersDialog-task stays ENABLED
        // - remindersDialog-task keeps SHORT interval
        // - remindersDialog-task gets timeNextRun at next MainLoop-tick
        // - remindersDialog DIALOG is NOT SHOWN
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForLocatingNow();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON,
                0,
                1, 0);


        // Some PROBLEMS HAVE BEEN FIXED - remindersDialog interval NOT due yet
        // - remindersDialog-task stays ENABLED
        // - remindersDialog-task keeps SHORT interval
        // - remindersDialog-task gets timeNextRun at next MainLoop-tick
        // - remindersDialog DIALOG is NOT SHOWN
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(GPS_OFF)).when(appStateMock).checkForLocatingNow();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON,
                0,
                1, 0);

        // Finally ALL PROBLEMS FIXED
        // - remindersDialog-task is DISABLED
        // - (remindersDialog-task keeps unchanged interval)
        // - (remindersDialog-task keeps unchanged timeNextRun)
        // - remindersDialog DIALOG is NOT SHOWN
        // - remindersDialog NOTIFICATION is NOT SHOWN
        // - remindersDialog NOTIFICATION is CANCELLED
        // ...........................................................
        long lastTime = timeNow;
        incrementTime(11L);
        doReturn(null).when(appStateMock).checkForLocatingNow();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_FAILED_TASK_COMMON, lastTime + config.INTERVAL_FAILED_TASK_COMMON,
                0,
                0, 1);
    }

    @Test
    public void remindersTask_appVisible() {

        timeNow = 0;
        makeAppVisible(true);
        remindersTask.setInterval(config.INTERVAL_REMINDER);

        // NO PROBLEMS
        // - remindersDialog-task stays DISABLED
        // - (remindersDialog-task keeps unchanged interval)
        // - (remindersDialog-task keeps unchanged timeNextRun)
        // - remindersDialog DIALOG is NOT SHOWN
        // - remindersDialog NOTIFICATION is NOT SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0,
                0,
                0, 1);


        // WITH PROBLEMS
        // - remindersDialog-task is ENABLED
        // - remindersDialog-task gets LONG interval (DIALOG was SHOWN)
        // - remindersDialog-task gets timeNextRun at LONG interval
        // - remindersDialog DIALOG is SHOWN
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForLocatingNow();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER,
                1,
                1, 0);


        // With THE SAME set of PROBLEMS + remindersDialog is DUE to show
        // - remindersDialog-task stays ENABLED
        // - remindersDialog-task keeps LONG interval (DIALOG was SHOWN)
        // - remindersDialog-task gets timeNextRun at LONG interval
        // - remindersDialog DIALOG is SHOWN
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(config.INTERVAL_REMINDER + 11L);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForLocatingNow();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER,
                1,
                1, 0);


        // Some but not all problems HAVE BEEN FIXED + remindersDialog NOT DUE yet
        // - remindersDialog-task stays ENABLED
        // - remindersDialog-task keeps LONG interval
        // - remindersDialog-task keeps previous timeNextRun at LONG interval
        // - remindersDialog DIALOG is NOT shown
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        long oldNextTime = remindersTask.getTimeNextRun();
        incrementTime(config.INTERVAL_REMINDER / 3);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForLocatingNow();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldNextTime,
                0,
                1, 0);


        // NEW PROBLEMS appear - remindersDialog interval NOT due yet
        // - remindersDialog-task stays ENABLED
        // - remindersDialog-task keeps LONG interval
        // - remindersDialog timeNextRun is delayed to timeNow + remindersDialog-long-interval
        // - remindersDialog DIALOG is SHOWN immediately
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        incrementTime(config.INTERVAL_REMINDER / 3);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForLocatingNow();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER,
                1,
                1, 0);


        // Finally again ALL PROBLEMS FIXED - reduced number of problems until zero
        // - remindersDialog-task is DISABLED
        // - (remindersDialog-task keeps unchanged interval)
        // - (remindersDialog-task keeps unchanged timeNextRun)
        // - remindersDialog DIALOG NOT shown
        // - remindersDialog NOTIFICATION is NOT SHOWN
        // - remindersDialog NOTIFICATION is CANCELLED
        // ...........................................................
        long oldInterval = remindersTask.getInterval();
        oldNextTime = remindersTask.getTimeNextRun();
        incrementTime(config.INTERVAL_REMINDER + 11);
        doReturn(null).when(appStateMock).checkForLocatingNow();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldNextTime,
                0,
                0, 1);
    }

    @Test  // FIXME 0: fix unit test
    public void remindersTask_transition_VisibleNotVisible() {

        long oldTimeNextRun, oldInterval;

        // WITH PROBLEMS - NOT visible => visible
        // - remindersDialog-task stays ENABLED
        // - remindersDialog-task keeps LONG interval
        // - remindersDialog timeNextRun is delayed to timeNow + remindersDialog-long-interval
        // - remindersDialog DIALOG is SHOWN immediately
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        resetReminderTask();
        doReturn(makeProblemArr(PERMISSION_LOC_OFF)).when(appStateMock).checkForLocatingNow();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0,
                0,
                0, 0);

        // app NOT visible
        makeAppVisible(false);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON,
                0,
                1, 0);

        // app VISIBLE
        makeAppVisible(true);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER,
                1,
                1, 0);


        // WITH PROBLEMS - visible => NOT visible 
        // - remindersDialog-task stays ENABLED
        // - remindersDialog-task keeps LONG interval
        // - remindersDialog timeNextRun is delayed to timeNow + remindersDialog-long-interval
        // - remindersDialog DIALOG is SHOWN immediately
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST)).when(appStateMock).checkForLocatingNow();
        resetReminderTask();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0,
                0,
                0, 0);

        makeAppVisible(true);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER,
                1,
                1, 0);

        // App NOT visible - BEFORE reminderTask.timeNextRun
        oldTimeNextRun = remindersTask.getTimeNextRun();
        makeAppVisible(false);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldTimeNextRun,
                0,
                1, 0);

        // app VISIBLE again - BEFORE reminderTask.timeNextRun
        makeAppVisible(true);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldTimeNextRun,
                0,
                1, 0);

        // App NOT visible - AFTER reminderTask.timeNextRun
        makeAppVisible(false);
        incrementTime(config.INTERVAL_REMINDER + 11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON,
                0,
                1, 0);

        // App VISIBLE again - AFTER reminderTask.timeNextRun
        makeAppVisible(true);
        incrementTime(config.INTERVAL_REMINDER + 11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER,
                1,
                1, 0);


        // NO PROBLEMS - NOT visible => visible
        // - remindersDialog-task stays ENABLED
        // - remindersDialog-task keeps LONG interval
        // - remindersDialog timeNextRun is delayed to timeNow + remindersDialog-long-interval
        // - remindersDialog DIALOG is SHOWN immediately
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................

        // NOT visible - WITH PROBLEMS
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForLocatingNow();
        resetReminderTask();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0,
                0,
                0, 0);

        makeAppVisible(false);
        incrementTime(11L);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON,
                0,
                1, 0);

        // NOT visible - PROBLEMS FIXED
        oldTimeNextRun = remindersTask.getTimeNextRun();
        oldInterval = remindersTask.getInterval();
        doReturn(null).when(appStateMock).checkForLocatingNow();
        incrementTime(11L);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun,
                0,
                0, 1);

        // VISIBLE - NO problems
        makeAppVisible(true);
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun,
                0,
                0, 1);


        // NO PROBLEMS - visible => NOT visible
        // - remindersDialog-task stays ENABLED
        // - remindersDialog-task keeps LONG interval
        // - remindersDialog timeNextRun is delayed to timeNow + remindersDialog-long-interval
        // - remindersDialog DIALOG is SHOWN immediately
        // - remindersDialog NOTIFICATION is SHOWN
        // - remindersDialog NOTIFICATION is NOT CANCELLED
        // ...........................................................

        // VISIBLE - WITH PROBLEMS
        resetReminderTask();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0,
                0,
                0, 0);

        makeAppVisible(true);
        doReturn(makeProblemArr(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF)).when(appStateMock).checkForLocatingNow();
        incrementTime(11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER,
                1,
                1, 0);

        // VISIBLE - PROBLEMS FIXED
        doReturn(null).when(appStateMock).checkForLocatingNow();
        incrementTime(11);
        oldTimeNextRun = remindersTask.getTimeNextRun();
        oldInterval = remindersTask.getInterval();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun,
                0,
                0, 1);

        // NOT visible - NO problems
        makeAppVisible(false);
        incrementTime(config.INTERVAL_REMINDER + 11);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun,
                0,
                0, 1);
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

    private void resetReminderTask() {
        remindersTask.setActive(false);
        remindersTask.setInterval(config.INTERVAL_REMINDER);
        remindersTask.setTimeNextRun(0);
    }

    private void incrementTime(long increment) {
        timeNow += increment;
        doReturn(timeNow).when(utilsTimeMock).nowMillis();
    }

    private void assertReminderTasksDialogNotif(
            boolean remindTaskActive, long remindTaskInterval, long remindTaskTimeNext,
            int remindDialogShow,
            int remindNotifShow, int remindNotifCancel) {

        assertEquals("remindTaskActive", remindTaskActive, remindersTask.isActive());

        if (remindTaskActive)
            assertEquals("remindTaskInterval", remindTaskInterval, remindersTask.getInterval());

        assertEquals("remindTaskTimeNext", remindTaskTimeNext, remindersTask.getTimeNextRun());

        verify(dialogsSpy, times(remindDialogShow)).askReminders();
        verify(dialogsSpy, never()).repeatReminders();

        verify(notificationsSpy, times(remindNotifShow)).showAskReminders();
        verify(notificationsSpy, times(remindNotifCancel)).cancelAskReminders();

        resetMocks();
    }
}
