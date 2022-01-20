package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.os.RemoteException;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import java.io.IOException;

import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import smartloc.truckphone.R;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestDialogs;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_LONG_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_FILES_OFF;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.returnToApplicationFromRecent;

public class DialogsTest_AllDialogs_UiAuto extends InstrTestBaseUiAuto {

    protected InstrTestDialogs dialogsSpy;
    private UiObject uiObject;


    @Before
    public void setUp() {
        super.setUp();
        dialogsSpy = (InstrTestDialogs) appGraph.dialogs();
        launchApp();
    }

    @Test  // TODO 0: fix test
    public void whenComingFromBack__showPendingDialogs() throws RemoteException, UiObjectNotFoundException {
        appStateSpy.prepProblems(makeProblemArr(
                GOOGLE_MISSING,
                PERMISSIONS_ANY_OFF,
                GPS_OFF));


        // schedule multiple dialogs
        dialogsSpy.dlgAskDoExit();
        dialogsSpy.askInstallGoogle();
        dialogsSpy.askEnableTracking(false, R.string.dialog_enable_tracking_loctracker, R.string.dialog_enable_tracking_all_fixed);

        // check first dialog shows
        // ...........................................................
        waitForTextId(R.string.dialog_button_dont_quit);

        // NO-PARAMS DIALOG - does NOT need field injection in Dialogs.inject()
        // check restored dialog shows and close it
        // ...........................................................
        goToBackground_AndBackToTop();

        // check next dialog shows
        // ...........................................................
        device.findObject(byTextId(R.string.dialog_button_dont_quit)).click();
        waitForTextId(GOOGLE_MISSING.dialogTxt);
        // for unknown reason Mockito calls inject() on verify - causing it testCrash on null argument
//        verify(dialogsSpy, times(1)).inject(any(DialogFragBase.class));

        // WITH-PARAMS DIALOG - PROBLEM SINGLE-FIX - DOES need field injection in Dialogs.inject()
        // check restored dialog shows
        // ...........................................................
        goToBackground_AndBackToTop();
        waitForTextId(GOOGLE_MISSING.dialogTxt);

        // close the dialog and check if next dialog shows
        device.findObject(byTextId(R.string.dialog_button_fix_problem)).click();
        waitForTextId(R.string.dialog_enable_tracking_loctracker);
        // for unknown reason Mockito calls inject() on verify - causing it testCrash on null argument
//        verify(dialogsSpy, times(2)).inject(any(DialogFragBase.class));

        // WITH-PARAMS DIALOG - PROBLEM-MULTI-FIX - DOES need field injection in Dialogs.inject()
        // check restored dialog shows
        // ...........................................................
        goToBackground_AndBackToTop();
        waitForTextId(R.string.dialog_enable_tracking_loctracker);
        // for unknown reason Mockito calls inject() on verify - causing it testCrash on null argument
//        verify(dialogsSpy, times(2)).inject(any(DialogFragBase.class));
    }

    // Test that dialogQueue is restored from reqsStorage and all scheduled dialogs show after the
    // app has been KILLED.
    // The below test is only done manually - via ActvDebug button. So far no way to test it
    // automatically since test framework crashes whey app is killed during test.
    @Test  // TODO 0: fix test
    public void whenComingFromBack__showDialogs_scheduledInBack() throws UiObjectNotFoundException {
        appStateSpy.prepProblems(makeProblemArr(
                NETWORK_LONG_OFF,
                PERMISSION_FILES_OFF,
                GOOGLE_OFF));

        // go to background
        device.pressHome();

        // schedule some dialogs
        dialogsSpy.dlgAskEnableNetwork();          // should show as second - FIFO
        dialogsSpy.dlgAskEnableGallery();          // should show as third - FIFO
        dialogsSpy.dlgCantCopyFromUnreadOrd();         // should show as first - is scheduled LIFO

        // come back to top
        returnToApplicationFromRecent(device);

        // check if dialogs scheduled in background start to show
//        device.findObject(byTextId(R.string.dialog_info_cant_copy_unread_order));
        waitForTextId(R.string.dialog_info_cant_copy_unread_order);
        clickUiAuto_textIdContains(R.string.dialog_button_ok);

        // check if remaining dialogs show properly
        clickUiAuto_textIdContains(NETWORK_LONG_OFF.problemListTxt);
        clickUiAuto_textIdContains(PERMISSION_FILES_OFF.problemListTxt);
    }

    @Ignore("Can't kill app in mid-test - test framework crashes then")
    @Test
    public void whenAppKilled_andRestoredByOS__showPendingDialogs() throws RemoteException, UiObjectNotFoundException, IOException {
        appStateSpy.prepProblems(makeProblemArr(
                GOOGLE_MISSING,
                PERMISSIONS_ANY_OFF,
                GPS_OFF));


        // schedule multiple dialogs
        dialogsSpy.dlgAskDoExit();
        dialogsSpy.askInstallGoogle();
        dialogsSpy.askEnableTracking(false, R.string.dialog_enable_tracking_loctracker, R.string.dialog_enable_tracking_all_fixed);

        // check first dialog shows
        // This is NO-PARAMS DIALOG - DOES NOT need field injection in Dialogs.inject()
        // ...........................................................
        assertNotNull(device.findObject(byTextId(R.string.dialog_button_dont_quit)));

        // NO-PARAMS DIALOG - DOES need field injection in Dialogs.inject()
        // check restored dialog shows and close it
        // ...........................................................
        goToBackground_Kill_AndBackToTop();
        device.findObject(byTextId(R.string.dialog_button_dont_quit)).click();

        // check next dialog shows
        // ...........................................................
        assertNotNull(device.findObject(byTextId(GOOGLE_MISSING.dialogTxt)));
        verify(dialogsSpy, times(1)).inject(any(DialogFragBase.class));

        // WITH-PARAMS DIALOG - PROBLEM SINGLE-FIX - DOES need field injection in Dialogs.inject()
        // check restored dialog shows
        // ...........................................................
        goToBackground_Kill_AndBackToTop();
        assertNotNull(device.findObject(byTextId(GOOGLE_MISSING.dialogTxt)));
        verify(dialogsSpy, times(2)).inject(any(DialogFragBase.class));
        device.findObject(byTextId(R.string.dialog_button_fix_problem)).click();

        // close the dialog and check if next dialog shows
        assertNotNull(device.findObject(byTextId(R.string.dialog_enable_tracking_loctracker)));
        verify(dialogsSpy, times(3)).inject(any(DialogFragBase.class));


        // WITH-PARAMS DIALOG - PROBLEM-MULTI-FIX - DOES need field injection in Dialogs.inject()
        // check restored dialog shows
        // ...........................................................
        goToBackground_Kill_AndBackToTop();
        assertNotNull(device.findObject(byTextId(R.string.dialog_enable_tracking_loctracker)));
        verify(dialogsSpy, times(4)).inject(any(DialogFragBase.class));
    }
}