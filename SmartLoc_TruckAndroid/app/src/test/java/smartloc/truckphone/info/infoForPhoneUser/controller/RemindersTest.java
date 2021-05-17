package smartloc.truckphone.info.infoForPhoneUser.controller;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.ReqsStorage;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;


public class RemindersTest {

    private Reminders reminders;

    @Mock AppState appStateSpy;
    @Mock Dialogs dialogMock;
    @Mock ReqsStorage reqsStorageMock;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        reminders = new Reminders(appStateSpy, dialogMock, reqsStorageMock);
    }

    @Test
    public void shouldRunOnStart() {
        // TU PRZERWAŁEM - EProblems need Main to initialize - move to Robolectric? Instrumented test?

        doReturn(true).when(appStateSpy).isAppVisible();
        ProblemArr problems = new ProblemArr();

        // NO PROBLEMS
        // ...........................................................
        assertFalse(reminders.shouldRunOnStart(problems));
        reminders.showReminders(problems);      // here new problems are set in reminders
        assertFalse(reminders.shouldRunOnStart(problems));


        // SOME PROBLEMS
        // ...........................................................
        problems.add(EProblem.RODO_MISSING);

        assertTrue(reminders.shouldRunOnStart(problems));
        reminders.showReminders(problems);      // here new problems are set in reminders
        assertFalse(reminders.shouldRunOnStart(problems));


        // MORE PROBLEMS
        // ...........................................................
        problems.add(EProblem.NETWORK_OFF);
        problems.add(EProblem.PASSWORD_MISSING);
        problems.add(EProblem.GOOGLE_OFF);

        assertFalse(reminders.shouldRunOnStart(problems));
        reminders.showReminders(problems);      // here new problems are set in reminders
        assertTrue(reminders.shouldRunOnStart(problems));


        // NEW PROBLEM- BUT NUMBER OF PROBLEMS UNCHANGED
        // ...........................................................
        problems.remove(EProblem.PASSWORD_MISSING);
        problems.add(EProblem.FIREBASE_MISSING);

        assertFalse(reminders.shouldRunOnStart(problems));
        reminders.showReminders(problems);      // here new problems are set in reminders
        assertTrue(reminders.shouldRunOnStart(problems));


        // LESS PROBLEMS
        // ...........................................................
        problems.remove(EProblem.NETWORK_OFF);

        assertFalse(reminders.shouldRunOnStart(problems));
        reminders.showReminders(problems);      // here new problems are set in reminders
        assertFalse(reminders.shouldRunOnStart(problems));

        problems.clear();

        assertFalse(reminders.shouldRunOnStart(problems));
        reminders.showReminders(problems);      // here new problems are set in reminders
        assertFalse(reminders.shouldRunOnStart(problems));
    }
}