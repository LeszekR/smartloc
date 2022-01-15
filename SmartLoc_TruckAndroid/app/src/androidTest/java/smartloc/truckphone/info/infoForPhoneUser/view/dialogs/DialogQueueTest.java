package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.junit.Before;
import org.junit.Test;

import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static smartloc.truckphone.globals.configuration.StringConstants.SAVED_LIST_SEPARATOR;

public class DialogQueueTest extends InstrTestBase {

    private DialogQueue dialogQueue;
    private String expected, actual;
    StringBuilder sbExpected;

    @Before
    public void setUp() {
        super.setUp();
        dialogQueue = new DialogQueue();
    }

    @Test
    public void convertToString() {
        sbExpected = new StringBuilder();
        expected = "";

        addDialog(DialogFrag_AskDoExit.brothersId_AskDoExit());
        addDialog(DialogFrag_InfoMessage.brothersId_InfoMessage(1));
        addDialog(DialogFrag_Problem_SingleFix.brothersId_SingleFix(EProblem.NETWORK_LONG_OFF));
        addDialog(DialogFrag_InfoMessage.brothersId_InfoMessage(2456));
        addDialog(DialogFrag_Problems.brothersId_Problems(88, 999));
        addDialog(DialogFrag_LocTrackerStart.brothersId_LocTrackerStart());

        expected = sbExpected.substring(1);
        actual = dialogQueue.convertToString();
        assertEquals(expected, actual);
        System.out.println("\n\nexpected:\n" + expected.replace(SAVED_LIST_SEPARATOR,"\n"));
        System.out.println("\n\nactual:\n" + actual.replace(SAVED_LIST_SEPARATOR,"\n"));
    }

    @Test
    public void restoreFromString() {
        sbExpected = new StringBuilder();
        expected = "";

        addDialog(DialogFrag_InfoMessage.brothersId_InfoMessage(1));
        addDialog(DialogFrag_Problems.brothersId_Problems(88, 999));
        addDialog(DialogFrag_Problem_SingleFix.brothersId_SingleFix(EProblem.PERMISSION_SMS_OFF));
        addDialog(DialogFrag_AskDoExit.brothersId_AskDoExit());
        addDialog(DialogFrag_LocTrackerStart.brothersId_LocTrackerStart());
        addDialog(DialogFrag_InfoMessage.brothersId_InfoMessage(2456));

        String dialogQueueStr = sbExpected.substring(1);
        DialogQueue actualDialogQueue = new DialogQueue();
        actualDialogQueue.restoreFromString(dialogQueueStr);

        Object[] expectedArr = dialogQueue.toArray();
        Object[] actualArr = actualDialogQueue.toArray();

        assertArrayEquals(expectedArr, actualArr);
    }

    private void addDialog(String dialogId) {
        sbExpected.append(SAVED_LIST_SEPARATOR).append(dialogId);
        dialogQueue.add(dialogId);
    }
}