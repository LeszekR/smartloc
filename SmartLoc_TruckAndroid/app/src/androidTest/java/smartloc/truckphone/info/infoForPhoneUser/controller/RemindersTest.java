package smartloc.truckphone.info.infoForPhoneUser.controller;

import org.junit.Before;
import org.junit.Test;

import androidx.annotation.Nullable;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.testInstrImplementations.TestBaseUiAuto;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.Reminders.makeBrotherRemindersName;
import static smartloc.truckphone.utils.InstrTestUtils.isShowing;
import static smartloc.truckphone.utils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.utils.InstrTestUtils.viewWithText;
import static smartloc.truckphone.utils.InstrTestUtils.viewWithTextId;

public class RemindersTest extends TestBaseUiAuto {

    private ReqsStorage reqsStorage;
    private Dialogs dialogsSpy;
    private ProblemArr problems;


    @Before
    public void setUp() {
        super.setUp();
        reqsStorage = appGraph.reqsStorage();
        dialogsSpy = appGraph.dialogs();

        problems = new ProblemArr();

        reset(dialogsSpy);
    }

    @Test
    public void whenSavedReminders_empty__appStarts_withReminders_empty() {
        reqsStorage.setReminders(null);

        // Do NOT create reminders in setUp() - we need to set ReqsStorage first
        Reminders reminders = new Reminders(appStateSpy, dialogsSpy, reqsStorage);
        assertEquals(0, reminders.getProblems().size());
    }

    @Test
    public void whenSavedReminders_full__appStarts_withReminders_full() {
        problems.add(EProblem.RODO_MISSING);
        problems.add(EProblem.PERMISSION_LOC_OFF);
        problems.add(EProblem.GPS_OFF);
        problems.add(EProblem.ORDER_NEW);
        reqsStorage.setReminders(problems.convertToString());

        // Do NOT create reminders in setUp() - we need to set ReqsStorage first
        Reminders reminders = new Reminders(appStateSpy, dialogsSpy, reqsStorage);
        assertTrue(equalProblems(problems, reminders.getProblems()));
    }

    @Test
    public void whenAppVisible_notVisible__showReminders__doesOrNot_ShowSuccessSave() {

        // APP VISIBLE
        launchApp();
        Reminders reminders = appGraph.reminders();
        problems.clear();

        // ...........................................................
        //  with app visible + problems == NULL
        //      + doesn't show
        //      + hasSuccess() returns true
        //      + saves newProblems == null
        reqsStorage.setReminders(null);
        reminders.showReminders(problems);
        viewWithTextId(R.string.dialog_reminders).check(doesNotExist());
        assertNull(reqsStorage.getReminders());

        // ...........................................................
        //  with app visible + problems != null
        //      + shows 
        //      + hasSuccess() returns true 
        //      + saves newProblems != null
        problems.add(EProblem.PERMISSION_LOC_OFF);
        problems.add(EProblem.FIREBASE_MISSING);
        problems.add(EProblem.ORDER_ON_TRACKING_OFF);
        problems.add(EProblem.PASSWORD_MISSING);
        reqsStorage.setReminders(null);
        String remindersStr = problems.convertToString();

        reminders.showReminders(problems);

        viewWithTextId(R.string.dialog_reminders).check(isShowing());
        assertTrue(reminders.hasSuccess(EMainTask.REMINDERS));
        assertEquals(problems.convertToString(), reqsStorage.getReminders());
        viewWithTextId(R.string.dialog_button_cancel);

        // APP NOT VISIBLE
        device.pressHome();

        // ...........................................................
        //  with app not visible + problems != null
        //      + doesn't show
        //      + hasSuccess() returns false
        //      + does not save problems NOT NULL
        problems.remove(EProblem.PERMISSION_LOC_OFF);
        problems.remove(EProblem.FIREBASE_MISSING);
        problems.add(EProblem.SERVER_OUT);
        problems.add(EProblem.ORDER_ON_TRACKING_OFF);
        problems.add(EProblem.PASSWORD_MISSING);

        reminders.showReminders(problems);

        assertFalse(reminders.hasSuccess(EMainTask.REMINDERS));
        assertNotEquals(problems.convertToString(), reqsStorage.getReminders());
        assertEquals(remindersStr, reqsStorage.getReminders());


        // ...........................................................
        //  with app not visible + problems == null
        //      + doesn't show
        //      + hasSuccess() returns false
        //      + does not save problems NULL
        problems.clear();

        reminders.showReminders(problems);

        assertFalse(reminders.hasSuccess(EMainTask.REMINDERS));
        assertNotNull(reqsStorage.getReminders());
        assertEquals(remindersStr, reqsStorage.getReminders());
    }

    @Test
    public void dropReminders() {
        Reminders reminders = appGraph.reminders();
        launchApp();

        // first we show any other dialog to prevent first-scheduled reminders from
        // showing and purging Dialogs.dialogQueue from its brothers
        dialogsSpy.askDoExit();

        // 1.
        problems = makeProblemArr(
                EProblem.SIGNAL_LOST,
                EProblem.PERMISSION_LOC_OFF,
                EProblem.PASSWORD_MISSING);
        appStateSpy.prepProblems(problems);
        reminders.showReminders(problems);

        // 2.
        reminders.showReminders(problems);

        // 3.
        problems.remove(EProblem.PERMISSION_LOC_OFF);
        appStateSpy.prepProblems(problems);
        reminders.showReminders(problems);

        // 4.
        problems = makeProblemArr(EProblem.RODO_DENIED);
        appStateSpy.prepProblems(problems);
        reminders.showReminders(problems);

        // close dialog on top
        viewWithTextId(R.string.dialog_button_dont_quit).perform(click());

        // last scheduled should show - with latest list of problems
        viewWithTextId(R.string.dialog_reminders).check(isShowing());
        viewWithText(EProblem.RODO_DENIED.problemListTxt).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        // all other scheduled reminders should not show
        viewWithTextId(R.string.dialog_reminders).check(doesNotExist());
        verify(dialogsSpy, times(5)).dropDialog(eq(makeBrotherRemindersName()));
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