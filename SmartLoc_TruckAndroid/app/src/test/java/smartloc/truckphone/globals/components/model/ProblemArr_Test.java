package smartloc.truckphone.globals.components.model;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.Main;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.when;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.FIREBASE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.MESSAGE_NEW;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_CAMERA_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PHONE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.RODO_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERVER_OUT;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_INTERNAL_ERR;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.truckphone.globals.configuration.StringConstants.SAVED_LIST_SEPARATOR;

@RunWith(PowerMockRunner.class)
@PrepareForTest(Main.class)
public class ProblemArr_Test {

    @Before
    public void setUp() {
        PowerMockito.mockStatic(Main.class);
        when(Main.getMainContext()).thenReturn(new Main());
    }

    @Test
    public void convertToString() {
        EProblem[] problems = new EProblem[]{
                GOOGLE_MISSING,
                RODO_MISSING,
                SERV_INTERNAL_ERR,
                MESSAGE_NEW
        };

        ProblemArr problemArr = new ProblemArr();
        String expected = "";

        for (EProblem problem : problems) {
            problemArr.add(problem);
            expected += SAVED_LIST_SEPARATOR + problem.ordinal();
        }

        String actual = problemArr.convertToString();
        expected = expected.substring(SAVED_LIST_SEPARATOR.length());

        assertEquals(expected, actual);
    }

    @Test
    public void restoreFromString() {
        EProblem[] problems = new EProblem[]{
                GOOGLE_MISSING,
                RODO_MISSING,
                SERV_INTERNAL_ERR,
                MESSAGE_NEW
        };

        ProblemArr problemArr = new ProblemArr();
        ProblemArr expected = new ProblemArr();
        String problemArrStr = "";

        for (EProblem problem : problems) {
            problemArrStr += SAVED_LIST_SEPARATOR + problem.ordinal();
            expected.add(problem);
        }
        problemArrStr = problemArrStr.substring(SAVED_LIST_SEPARATOR.length());

        problemArr.restoreFromString(problemArrStr);

        if (problemArr.size() != expected.size())
            fail();

        for (int i = 0; i < problemArr.size(); i++)
            if (problemArr.get(i) != expected.get(i))
                fail();
    }

    @Test
    public void containsAny() {
    }

    @Test
    public void containsNone() {
    }

    @Test
    public void prepForProblemList() {
        ProblemArr problemArr = new ProblemArr();
        ArrayList<EProblem> expected = new ArrayList<>();

        // sorting case 1
        // ...........................................................
        problemArr.add(GOOGLE_MISSING);
        problemArr.add(RODO_MISSING);
        problemArr.add(SERV_INTERNAL_ERR);
        problemArr.add(MESSAGE_NEW);

        expected.add(RODO_MISSING);
        expected.add(GOOGLE_MISSING);
        expected.add(SERV_INTERNAL_ERR);
        expected.add(MESSAGE_NEW);

        assertTrue(compareProblemLists(expected, problemArr.prepForProblemList()));
        problemArr.clear();
        expected.clear();


        // sorting case 2
        // ...........................................................
        problemArr.add(PHONE_MISSING);
        problemArr.add(GOOGLE_OFF);
        problemArr.add(SERVER_OUT);
        problemArr.add(TRACKING_OFF);
        problemArr.add(PERMISSION_CAMERA_OFF);

        expected.add(PHONE_MISSING);
        expected.add(PERMISSION_CAMERA_OFF);
        expected.add(GOOGLE_OFF);
        expected.add(SERVER_OUT);
        expected.add(TRACKING_OFF);

        assertTrue(compareProblemLists(expected, problemArr.prepForProblemList()));
        problemArr.clear();
        expected.clear();


        // dependant children removal case 1
        // ...........................................................
        problemArr.add(GOOGLE_MISSING);
        problemArr.add(GOOGLE_OFF);         // should be removed
        problemArr.add(FIREBASE_MISSING);   // should be removed
        problemArr.add(TRACKING_OFF);       // should be removed
        problemArr.add(PERMISSION_LOC_OFF); // should be replaced with umbrella

        expected.add(PERMISSIONS_ANY_OFF);
        expected.add(GOOGLE_MISSING);

        assertTrue(compareProblemLists(expected, problemArr.prepForProblemList()));
        problemArr.clear();
        expected.clear();


        // dependant children removal case 2
        // ...........................................................
        problemArr.clear();
        expected.clear();


        // sorting and dependant children removal
        // ...........................................................
    }

    private boolean compareProblemLists(ArrayList<EProblem> expected, ArrayList<EProblem> actual) {
        final String expectedStr = problemArrToString(expected);
        final String actualStr = problemArrToString(actual);
        boolean equal = expectedStr.equals(actualStr);
        System.out.println("\n========\nexpected: " + expectedStr + "\n  actual: " + actualStr);
        return equal;
    }

    private String problemArrToString(ArrayList<EProblem> problems) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < problems.size(); i++)
            stringBuilder.append(" | ").append(problems.get(i).name());
        return stringBuilder.substring(3);
    }

    @Test
    public void addAllElements() {
    }

    @Test
    public void missesElementFrom() {
    }

    @Test
    public void testPrepForProblemList() {
    }
}