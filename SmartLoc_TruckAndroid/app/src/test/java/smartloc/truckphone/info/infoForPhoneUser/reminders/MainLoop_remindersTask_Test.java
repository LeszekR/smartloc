package smartloc.truckphone.info.infoForPhoneUser.reminders;

import org.junit.Before;
import org.junit.Test;

import androidx.annotation.Nullable;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBaseRobo;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.main.controller.requirements.EProblem.GPS_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.GSM_SIGNAL_LOST;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.test_helpers.waiting_counters.EWaiter.MainLoop_RUNALLTASKS;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.makeProblemArr;

public class MainLoop_remindersTask_Test extends UnitTestBaseRobo {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private LoopTask remindersTask;
    private long timeNow;

    @Override
    @Before
    public void setUp() {
        super.setUp();
        remindersTask = mainLoopSpy.getTask(EMainTask.MAINLOOP_REMINDERS);

        // necessary for TaskRunner.enableTask() NOT to set new task.MAINLOOP_REMINDERS.interval
        // when params.taskRestart=false
        doReturn(true).when(mainLoopEngineSpy).isRunning();
    }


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
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL * 2);
        fixAllReminderProblems();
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
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL * 2);
        makeReminderProblems(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST);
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
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL * 2);
        makeReminderProblems(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF);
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
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL * 2);
        makeReminderProblems(GPS_OFF);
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
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL * 2);
        fixAllReminderProblems();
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
        fixAllReminderProblems();
        incrementTime(config.INTERVAL_REMINDER + 11L);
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
        incrementTime(config.INTERVAL_REMINDER + 11L);
        makeReminderProblems(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST);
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
        makeReminderProblems(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST);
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
        makeReminderProblems(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST);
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
        makeReminderProblems(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF);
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
        fixAllReminderProblems();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldNextTime,
                0,
                0, 1);
    }

    @Test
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
        makeReminderProblems(PERMISSION_LOC_OFF);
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
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL + 11L);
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
        makeReminderProblems(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST);
        resetReminderTask();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0,
                0,
                0, 0);

        makeAppVisible(true);
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL + 11L);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER,
                1,
                1, 0);

        // App NOT visible - BEFORE reminderTask.timeNextRun
        oldTimeNextRun = remindersTask.getTimeNextRun();
        makeAppVisible(false);
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL + 11L);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, oldTimeNextRun,
                0,
                1, 0);

        // app VISIBLE again - BEFORE reminderTask.timeNextRun
        makeAppVisible(true);
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL + 11L);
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
        makeReminderProblems(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF);
        resetReminderTask();
        assertReminderTasksDialogNotif(
                false, config.INTERVAL_REMINDER, 0,
                0,
                0, 0);

        makeAppVisible(false);
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL + 11L);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_FAILED_TASK_COMMON, timeNow + config.INTERVAL_FAILED_TASK_COMMON,
                0,
                1, 0);

        // NOT visible - PROBLEMS FIXED
        oldTimeNextRun = remindersTask.getTimeNextRun();
        oldInterval = remindersTask.getInterval();
        fixAllReminderProblems();
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL + 11L);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun,
                0,
                0, 1);

        // VISIBLE - NO problems
        makeAppVisible(true);
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL + 11L);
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
        makeReminderProblems(PERMISSION_LOC_OFF, GSM_SIGNAL_LOST, GPS_OFF);
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL + 11L);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                true, config.INTERVAL_REMINDER, timeNow + config.INTERVAL_REMINDER,
                1,
                1, 0);

        // VISIBLE - PROBLEMS FIXED
        fixAllReminderProblems();
        incrementTime(config.INTERVAL_CHECK_REQUIREMENTS_NORMAL + 11L);
        oldTimeNextRun = remindersTask.getTimeNextRun();
        oldInterval = remindersTask.getInterval();
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun,
                0,
                0, 1);

        // NOT visible - NO problems
        makeAppVisible(false);
        incrementTime(config.INTERVAL_REMINDER + 11L);
        mainLoopRunAllTasks_WaitForFinish();
        assertReminderTasksDialogNotif(
                false, oldInterval, oldTimeNextRun,
                0,
                0, 1);
    }

    private void mainLoopRunAllTasks_WaitForFinish() {
        WaitingThread waitingThread = WaitingUtils.lockAndStartWaiting(TAG, "MainLoop_RUNALLTASKS",
                0, 100000, 50, true,
                MainLoop_RUNALLTASKS);

        mainLoopSpy.runAllTasks();

        joinWaitingThread(waitingThread);
    }


    // =============================================================================================
    private void makeAppVisible(boolean visible) {
        doReturn(visible).when(appStateSpy).isAppVisible();
    }

    private void resetReminderTask() {
        remindersTask.setActive(false);
        remindersTask.setInterval(config.INTERVAL_REMINDER);
        remindersTask.setTimeNextRun(0);
    }

    private void incrementTime(long increment) {
        timeNow += increment;
        doReturn(timeNow).when(utilsTimeSpy).nowMillis();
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

    private void fixAllReminderProblems() {
        doReturn(null).when(appStateSpy).checkForApp();
        doReturn(null).when(appStateSpy).checkForServer();
        doReturn(null).when(appStateSpy).checkForLocatingNow();
        doReturn(null).when(appStateSpy).checkForLocatingLater();
    }

    private void makeReminderProblems(@Nullable EProblem... problems) {
        doReturn(null).when(appStateSpy).checkForApp();
        doReturn(null).when(appStateSpy).checkForServer();
        doReturn(makeProblemArr(problems)).when(appStateSpy).checkForLocatingNow();
        doReturn(makeProblemArr(problems)).when(appStateSpy).checkForLocatingLater();
    }
}
