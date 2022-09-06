package smartloc.truckphone.info.infoForPhoneUser.reminders;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.model.ReqsStorage;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;


@RunWith(RobolectricTestRunner.class)
public class Reminders_Test {

    private Reminders reminders;

    @Mock AppState appStateSpy;
    @Mock Dialogs dialogMock;
    @Mock ReqsStorage reqsStorageMock;

    private final Util util = new Util(new Main());

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        reminders = new Reminders(appStateSpy, util, dialogMock, reqsStorageMock);
    }

    @Test
    public void shouldRunRemindersNow() {

        doReturn(true).when(appStateSpy).isAppVisible();
        ProblemArr newProblems = new ProblemArr();

        // NO PROBLEMS
        // ...........................................................
        assertFalse(reminders.shouldRunRemindersNow(newProblems));
        reminders.showReminders(newProblems, false);      // here new problems are set in remindersDialog
        assertFalse(reminders.shouldRunRemindersNow(newProblems));


        // SOME PROBLEMS
        // ...........................................................
        newProblems.add(EProblem.RODO_MISSING);

        assertTrue(reminders.shouldRunRemindersNow(newProblems));
        reminders.showReminders(newProblems, true);      // here new problems are set in remindersDialog
        assertFalse(reminders.shouldRunRemindersNow(newProblems));


        // MORE PROBLEMS
        // ...........................................................
        newProblems.add(EProblem.NETWORK_OFF);
        newProblems.add(EProblem.PASSWORD_MISSING);
        newProblems.add(EProblem.GOOGLE_OFF);

        assertTrue(reminders.shouldRunRemindersNow(newProblems));
        reminders.showReminders(newProblems, false);      // here new problems are set in remindersDialog
        assertFalse(reminders.shouldRunRemindersNow(newProblems));


        // NEW PROBLEM- BUT NUMBER OF PROBLEMS UNCHANGED
        // ...........................................................
        newProblems.remove(EProblem.PASSWORD_MISSING);
        newProblems.add(EProblem.FIREBASE_MISSING);

        assertTrue(reminders.shouldRunRemindersNow(newProblems));
        reminders.showReminders(newProblems, true);      // here new problems are set in remindersDialog
        assertFalse(reminders.shouldRunRemindersNow(newProblems));


        // LESS PROBLEMS
        // ...........................................................
        newProblems.remove(EProblem.NETWORK_OFF);

        assertFalse(reminders.shouldRunRemindersNow(newProblems));
        reminders.showReminders(newProblems, false);      // here new problems are set in remindersDialog
        assertFalse(reminders.shouldRunRemindersNow(newProblems));

        newProblems.clear();

        assertFalse(reminders.shouldRunRemindersNow(newProblems));
        reminders.showReminders(newProblems, true);      // here new problems are set in remindersDialog
        assertFalse(reminders.shouldRunRemindersNow(newProblems));
    }
}