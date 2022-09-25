package smartloc.truckphone.info.infoForPhoneUser.controller;

import org.junit.Before;
import org.junit.Test;

import androidx.annotation.Nullable;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;

import static androidx.test.espresso.action.ViewActions.click;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.Reminders.makeBrotherRemindersName;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems.brothersId_Problems;
import static smartloc.truckphone.main.controller.requirements.EProblem.GSM_SIGNAL_LOST;
import static smartloc.truckphone.main.controller.requirements.EProblem.NETWORK_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PASSWORD_MISSING;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.RODO_DENIED;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.mainThread;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;

public class Reminders_Test extends InstrTestBase {

    Config config;
    UtilsTime utilsTime;
    private ReqsStorage reqsStorage;

    private final String brothersId = brothersId_Problems(R.string.dialog_reminders_with_problems, R.string.dialog_reminders_ok);
    private LoopTask remindersTask;
    private ProblemArr problems;


    @Before
    public void setUp() {
        super.setUp();
        config = appGraph.config();
        utilsTime = appGraph.utilsTime();
        reqsStorage = appGraph.reqsStorage();
        problems = new ProblemArr();
        remindersTask = mainLoopSpy.getTask(EMainTask.MAINLOOP_REMINDERS);
    }

    @Test
    public void whenSavedReminders_empty__appStarts_withReminders_empty() {
        reqsStorage.setReminders(null);

        // Do NOT create remindersDialog in setUp() - we need to set ReqsStorage first
        Reminders reminders = new Reminders(appStateSpy, dialogsSpy, reqsStorage);
        assertEquals(0, reminders.getProblems().size());
    }

    @Test
    public void whenSavedReminders_full__appStarts_withReminders_full() {
        problems.add(EProblem.RODO_MISSING);
        problems.add(PERMISSION_LOC_OFF);
        problems.add(EProblem.GPS_OFF);
        problems.add(EProblem.ORDER_NEW);
        reqsStorage.setReminders(problems.convertToString());

        // Do NOT create remindersDialog in setUp() - we need to set ReqsStorage first
        Reminders reminders = new Reminders(appStateSpy, dialogsSpy, reqsStorage);
        assertTrue(equalProblems(problems, reminders.getProblems()));
    }

    @Test
    public void whenAppVisible_notVisible__showReminders__doesOrNot_ShowSuccessSave() {
        // APP VISIBLE
        uiLaunchApp();

        // ...........................................................
        //  withSimple app visible + problems == NULL
        //      + shows ok message
        //      + hasSuccess() returns true
        //      + saves newProblems == null
        problems.clear();
        appStateSpy.prepProblems(problems);
        reqsStorage.setReminders(null);

        mainThread(() -> reminders.showReminders(problems, false));

        assertNotExistsWithTextId(R.string.dialog_reminders_with_problems);
        viewWaitWithTextId(R.string.dialog_reminders_ok).check(isShowing());
        assertNull(reqsStorage.getReminders());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());
        assertNotExistsWithTextId(R.string.dialog_reminders_ok);


        // ...........................................................
        //  withSimple app visible + problems != null
        //      + shows 
        //      + hasSuccess() returns true 
        //      + saves newProblems != null
        problems.add(PERMISSION_LOC_OFF);
        problems.add(EProblem.FIREBASE_MISSING);
        problems.add(EProblem.ORDER_ON_TRACKING_OFF);
        problems.add(PASSWORD_MISSING);
        appStateSpy.prepProblems(problems);
        reqsStorage.setReminders(null);
        String remindersStr = problems.convertToString();

        mainThread(() -> reminders.showReminders(problems, false));

        uiWaitAssertVisible(uiByTextId(R.string.dialog_reminders_with_problems)); // Espresso fails here in ver 30
        assertTrue(reminders.hasSuccess(EMainTask.MAINLOOP_REMINDERS));
        assertEquals(problems.convertToString(), reqsStorage.getReminders());

        // APP NOT VISIBLE
        device.pressHome();

        // ...........................................................
        //  withSimple app NOT visible + problems!=null
        //      + doesn't show
        //      + hasSuccess() returns false
        //      + does not save problems NOT NULL
        problems.remove(PERMISSION_LOC_OFF);
        problems.remove(EProblem.FIREBASE_MISSING);
        problems.add(EProblem.SERVER_OUT);
        problems.add(EProblem.ORDER_ON_TRACKING_OFF);
        problems.add(PASSWORD_MISSING);
        appStateSpy.prepProblems(problems);

        mainThread(() -> reminders.showReminders(problems, false));

        assertFalse(reminders.hasSuccess(EMainTask.MAINLOOP_REMINDERS));
        assertNotEquals(problems.convertToString(), reqsStorage.getReminders());
        assertEquals(remindersStr, reqsStorage.getReminders());


        // ...........................................................
        //  withSimple app NOT visible + problems==null
        //      + doesn't show
        //      + hasSuccess() returns false
        //      + does not save problems NULL
        problems.clear();
        appStateSpy.prepProblems(problems);

        mainThread(() -> reminders.showReminders(problems, false));

        assertFalse(reminders.hasSuccess(EMainTask.MAINLOOP_REMINDERS));
        assertNotNull(reqsStorage.getReminders());
        assertEquals(remindersStr, reqsStorage.getReminders());
    }

    @Test
    public void dropReminders() {
        Reminders reminders = appGraph.reminders();
        uiLaunchApp();

        // first we show any other dialog to prevent first-scheduled remindersDialog from
        // showing and purging Dialogs.dialogQueue from its brothers
        mainThread(() -> dialogsSpy.dlgAskDoExit());

        // 1.
        problems = makeProblemArr(
                GSM_SIGNAL_LOST,
                PERMISSION_LOC_OFF,
                PASSWORD_MISSING);
        appStateSpy.prepProblems(problems);
        mainThread(() -> reminders.showReminders(problems, false));

        // 2.
        mainThread(() -> reminders.showReminders(problems, false));

        // 3.
        problems.remove(PERMISSION_LOC_OFF);
        appStateSpy.prepProblems(problems);
        mainThread(() -> reminders.showReminders(problems, false));

        // 4.
        problems = makeProblemArr(RODO_DENIED);
        appStateSpy.prepProblems(problems);
        mainThread(() -> reminders.showReminders(problems, false));

        // close dialog on top
        viewWaitWithTextId(R.string.dialog_button_dont_quit).perform(click());

        // last scheduled should show - withSimple latest list of problems
        viewWaitWithTextId(R.string.dialog_reminders_with_problems).check(isShowing());
        viewWaitWithProblem(RODO_DENIED).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());

        // all other scheduled remindersDialog should not show
        assertNotExistsWithTextId(R.string.dialog_reminders_with_problems);
        verify(dialogsSpy, times(5)).dropDialog(eq(makeBrotherRemindersName()));
    }

    @Test
    public void notifCheckShowReminders_withProblems() {

        mainLoopSpy.doNothingExceptInTasks(EMainTask.MAINLOOP_REMINDERS);
        doNothing().when(mainLoopEngineSpy).startLoop(isNull(), anyLong());
        doNothing().when(mainLoopEngineSpy).startLoop(any(ProblemArr.class), anyLong());

        uiLaunchApp();


        // CREATE SOME PROBLEMS FOR MAINLOOP_REMINDERS
        appStateSpy.prepProblems(makeProblemArr(NETWORK_OFF, PERMISSION_LOC_OFF));


        //  SCENARIO - WITH on top - withSimple problems
        //  - opening dialog from notification when other dialog is in foreground - new dialog
        //    should appear immediately after closing the visible one
        //  - remindersDialog show problems
        //  - MainLoop task[MAINLOOP_REMINDERS] timeNextRun is set as now + successInterval
        //  - previously scheduled Dialogs.askReminders() dialog is dropped after showing remindersDialog from notification
        // ...........................................................
        // APP VISIBLE
        clearRemindersStorage();
        showSomeDialog_addRemindersToDialogQueue(brothersId);
        prepRemindersTask(config, remindersTask, true);
        showNotifReminders_tapNotif_assertReminders(
                true, R.string.dialog_reminders_with_problems, R.string.dialog_button_cancel, true);

        // ...........................................................
        // APP NOT VISIBLE
        clearRemindersStorage();
        showSomeDialog_addRemindersToDialogQueue(brothersId);
        prepRemindersTask(config, remindersTask, false);
        device.pressHome();
        showNotifReminders_tapNotif_assertReminders(
                true, R.string.dialog_reminders_with_problems, R.string.dialog_button_cancel, true);


        //  SCENARIO - app visible - NO dialog on top - withSimple problems
        //  - remindersDialog show problems
        //  - MainLoop task[MAINLOOP_REMINDERS] timeNextRun is set as now + successInterval
        //  - previously scheduled Dialogs.askReminders() dialog is dropped after showing remindersDialog from notification
        // ...........................................................
        // APP VISIBLE
        clearRemindersStorage();
        prepRemindersTask(config, remindersTask, false);
        showNotifReminders_tapNotif_assertReminders(
                true, R.string.dialog_reminders_with_problems, R.string.dialog_button_cancel, false);

        // ...........................................................
        // APP NOT VISIBLE
        clearRemindersStorage();
        prepRemindersTask(config, remindersTask, true);
        device.pressHome();
        showNotifReminders_tapNotif_assertReminders(
                true, R.string.dialog_reminders_with_problems, R.string.dialog_button_cancel, false);


    }

    @Test
    public void notifCheckShowReminders_noProblems() {
        uiLaunchApp();

        // ***************************************************************************************
        // NO PROBLEMS FOR MAINLOOP_REMINDERS
        mainLoopSpy.doNothingExceptInTasks(EMainTask.MAINLOOP_REMINDERS);
        appStateSpy.killProblemsAll();


        //  SCENARIO - WITH dialog on top - NO problems
        //  - remindersDialog show ok-message
        //  - MainLoop task[MAINLOOP_REMINDERS] is disabled
        //  - previously scheduled Dialogs.askReminders() dialog is dropped
        // ...........................................................
        // APP VISIBLE
        clearRemindersStorage();
        showSomeDialog_addRemindersToDialogQueue(brothersId);
        prepRemindersTask(config, remindersTask, false);
        showNotifReminders_tapNotif_assertReminders(
                false, R.string.dialog_reminders_ok, R.string.dialog_button_ok, true);

        // ...........................................................
        // APP NOT VISIBLE
        clearRemindersStorage();
        showSomeDialog_addRemindersToDialogQueue(brothersId);
        prepRemindersTask(config, remindersTask, true);
        device.pressHome();
        showNotifReminders_tapNotif_assertReminders(
                false, R.string.dialog_reminders_ok, R.string.dialog_button_ok, true);


        //  SCENARIO - with NO dialog on top - NO problems
        //  - remindersDialog show ok-message
        //  - MainLoop task[MAINLOOP_REMINDERS] is disabled
        //  - previously scheduled Dialogs.askReminders() dialog is dropped
        // ...........................................................
        // APP VISIBLE
        // wait for last dialog to call Dialogs.showNextDialog->Info.updateUi - otherwise we get
        // racing conditions between Notifications.showReminders and
        // Dialogs.showNextDialog->Info.updateUi->Notifications.cancelReminders
        uiWaitAssertAppVisible();
        clearRemindersStorage();
        prepRemindersTask(config, remindersTask, false);
        MyLog.d(TAG, "-----> TEST");
        showNotifReminders_tapNotif_assertReminders(
                false, R.string.dialog_reminders_ok, R.string.dialog_button_ok, false);

        // ...........................................................
        // APP NOT VISIBLE
        uiWaitAssertAppVisible();
        clearRemindersStorage();
        prepRemindersTask(config, remindersTask, true);
        device.pressHome();
        showNotifReminders_tapNotif_assertReminders(
                false, R.string.dialog_reminders_ok, R.string.dialog_button_ok, false);
    }


    // =============================================================================================
    private void showSomeDialog_addRemindersToDialogQueue(String brothersId) {
        // show some dialog + put askReminders dialog in Dialogs.dialogQueue

        // to stop showing askReminders() immediately but force adding it to dialogQueue instead
        // IMPORTANT: you must close this dialog after app comes to front from notification click
        // see: showNotifReminders_tapNotif_assertReminders() below
        mainThread(() -> dialogsSpy.dlgAskDoExit());

        // simulate other remindersDialog waiting to show (just one, Reminders drop others on scheduling new)
        mainThread(() -> dialogsSpy.askReminders());

        assertEquals(1, dialogsSpy.countBrothers(brothersId));
        uiWaitAssertVisible(uiByTextId(R.string.dialog_button_dont_quit));
    }

    private void clearRemindersStorage() {
        reqsStorage.setDialogQueue(null);
        reqsStorage.setDialogId(null);
    }

    private void prepRemindersTask(Config config, LoopTask remindersTask, boolean active) {
        remindersTask.setActive(active);
        remindersTask.setInterval(config.DELAY_INSTANT_RUN_ONCE);
        remindersTask.setTimeNextRun(0);
        assertEquals(config.DELAY_INSTANT_RUN_ONCE, remindersTask.getInterval());
        assertEquals(0, remindersTask.getTimeNextRun());
    }

    private void showNotifReminders_tapNotif_assertReminders(boolean taskShouldBeActive,
                                                             int textIdWithProblems,
                                                             int closeButtonTextId,
                                                             boolean dialogExitOpenedPrior) {

        // get approx time of call to MainLoop that should set task MAINLOOP_REMINDERS params
        final long timeNow = utilsTime.nowMillis();

        // TEST ACTION - tap notification
        MyLog.d(TAG, "-----> notifications.showAskReminders()");
        notifications.showAskReminders();
        uiWaitClick_Notification(R.string.notif_reminders_title);

        // Here we must close dialog opened before tapping notification, whose purpose was to
        // add Reminders to dialog queue without showing them immediately
        // see: showSomeDialog_addRemindersToDialogQueue() above
        if (dialogExitOpenedPrior) {
            uiWaitAssertVisible(uiByTextId(R.string.dialog_button_dont_quit));
            espressoWaitClick_checkNotShowing_ByTextIds(R.string.dialog_button_dont_quit);
        }

        // ASSERT remindersDialog dialog is showing, and contains required text
        assertTrue(deviceWaitForVisible(uiByTextContainsId(textIdWithProblems)));

        // ASSERT MainLoop task[MAINLOOP_REMINDERS] is enabled|disabled as required
        if (taskShouldBeActive) {
            assertTrue(remindersTask.isActive());
            assertTrue(remindersTask.getTimeNextRun() > timeNow + config.INTERVAL_CHECK_REQUIREMENTS_NORMAL * 2);
            assertEquals(config.INTERVAL_REMINDER, remindersTask.getInterval());
        } else
            assertFalse(remindersTask.isActive());

        // ASSERT Reminders have dropped all brothers before showing remindersDialog dialog
        assertEquals(0, dialogsSpy.countBrothers(brothersId));

        // close Reminders dialog
        uiWaitFindBy(uiByTextContainsId(closeButtonTextId)).click();
    }


    // =============================================================================================
    public boolean equalProblems(@Nullable ProblemArr a, @Nullable ProblemArr b) {
        if (a == b)
            return true;

        if (a == null ^ b == null)
            return false;

        if (a.size() != b.size())
            return false;

        for (EProblem problem : b)
            if (!a.contains(problem))
                return false;

        return true;
    }
}