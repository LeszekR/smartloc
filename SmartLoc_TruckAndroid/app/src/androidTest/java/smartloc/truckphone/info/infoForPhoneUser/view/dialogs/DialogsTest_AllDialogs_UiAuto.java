package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.os.RemoteException;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import java.io.IOException;

import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import smartloc.truckphone.R;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.testInstrImplementations.TestBaseUiAuto;
import smartloc.truckphone.utils.EInstrTestException;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.truckphone.utils.InstrTestUtils.makeProblemArr;

public class DialogsTest_AllDialogs_UiAuto extends TestBaseUiAuto {

    protected Dialogs dialogsSpy;
    private UiObject uiObject;


    @Before
    public void setUp() {
        super.setUp();
        dialogsSpy = appGraph.dialogs();
        launchApp();
    }

    @Test
    public void whenComingFromBack__showPendingDialogs() throws RemoteException, UiObjectNotFoundException {
        appStateSpy.prepProblems(makeProblemArr(
                GOOGLE_MISSING,
                PERMISSIONS_ANY_OFF,
                GPS_OFF));


        // schedule multiple dialogs
        dialogsSpy.askDoExit();
        dialogsSpy.askInstallGoogle();
        dialogsSpy.askEnableTracking(false, R.string.dialog_enable_tracking_smartloc_needs_location, R.string.dialog_enable_tracking_all_fixed, null);

        // check first dialog shows
        // This is NO-PARAMS DIALOG - DOES NOT need field injection in Dialogs.inject()
        // ...........................................................
        assertNotNull(device.findObject(byTextId(R.string.dialog_button_dont_quit)));

        // NO-PARAMS DIALOG - DOES need field injection in Dialogs.inject()
        // check restored dialog shows and close it
        // ...........................................................
        goToBackground_AndBackToTop();
        device.findObject(byTextId(R.string.dialog_button_dont_quit)).click();

        // check next dialog shows
        // ...........................................................
        assertNotNull(device.findObject(byText(GOOGLE_MISSING.dialogTxt)));
        verify(dialogsSpy, times(1)).inject(any(DialogFragBase.class));

        // WITH-PARAMS DIALOG - PROBLEM SINGLE-FIX - DOES need field injection in Dialogs.inject()
        // check restored dialog shows
        // ...........................................................
        goToBackground_AndBackToTop();
        assertNotNull(device.findObject(byText(GOOGLE_MISSING.dialogTxt)));
        device.findObject(byTextId(R.string.dialog_button_fix_problem)).click();

        // close the dialog and check if next dialog shows
        assertNotNull(device.findObject(byTextId(R.string.dialog_enable_tracking_smartloc_needs_location)));
        verify(dialogsSpy, times(2)).inject(any(DialogFragBase.class));


        // WITH-PARAMS DIALOG - PROBLEM-MULTI-FIX - DOES need field injection in Dialogs.inject()
        // check restored dialog shows
        // ...........................................................
        goToBackground_AndBackToTop();
        assertNotNull(device.findObject(byTextId(R.string.dialog_enable_tracking_smartloc_needs_location)));
        verify(dialogsSpy, times(2)).inject(any(DialogFragBase.class));
    }

    @Ignore("Can't kill app mid-test - test crashes then")
    @Test
    public void whenAppKilled_andRestoredByOS__showPendingDialogs() throws RemoteException, UiObjectNotFoundException, IOException {
        appStateSpy.prepProblems(makeProblemArr(
                GOOGLE_MISSING,
                PERMISSIONS_ANY_OFF,
                GPS_OFF));


        // schedule multiple dialogs
        dialogsSpy.askDoExit();
        dialogsSpy.askInstallGoogle();
        dialogsSpy.askEnableTracking(false, R.string.dialog_enable_tracking_smartloc_needs_location, R.string.dialog_enable_tracking_all_fixed, null);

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
        assertNotNull(device.findObject(byText(GOOGLE_MISSING.dialogTxt)));
        verify(dialogsSpy, times(1)).inject(any(DialogFragBase.class));

        // WITH-PARAMS DIALOG - PROBLEM SINGLE-FIX - DOES need field injection in Dialogs.inject()
        // check restored dialog shows
        // ...........................................................
        goToBackground_Kill_AndBackToTop();
        assertNotNull(device.findObject(byText(GOOGLE_MISSING.dialogTxt)));
        verify(dialogsSpy, times(2)).inject(any(DialogFragBase.class));
        device.findObject(byTextId(R.string.dialog_button_fix_problem)).click();

        // close the dialog and check if next dialog shows
        assertNotNull(device.findObject(byTextId(R.string.dialog_enable_tracking_smartloc_needs_location)));
        verify(dialogsSpy, times(3)).inject(any(DialogFragBase.class));


        // WITH-PARAMS DIALOG - PROBLEM-MULTI-FIX - DOES need field injection in Dialogs.inject()
        // check restored dialog shows
        // ...........................................................
        goToBackground_Kill_AndBackToTop();
        assertNotNull(device.findObject(byTextId(R.string.dialog_enable_tracking_smartloc_needs_location)));
        verify(dialogsSpy, times(4)).inject(any(DialogFragBase.class));
    }

    @Test
    public void whenComingFromBack__showDialogs_scheduledInBack() {
        // go to background

        // schedule some dialogs

        // come back to top

        // check dialogs scheduled in background show

        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    // ============================================================================================
    private void tapFixProblem(EProblem problem) {
//        viewWithProblem(problem).perform(click());
//        verify(problemFixerSpy, times(1)).fix(eq(problem));
//        viewWithProblem(problem).check(doesNotExist());
    }

//    /**
//     * Tricky bit = Espresso hangs on ProgressBars - we must replace animated drawable with static one
//     * source:
//     * https://stackoverflow.com/questions/35186902/testing-progress-bar-on-android-with-espresso
//     * others:
//     * https://blog.baukunst.io/2015/05/test-your-ui-on-android-with-espresso-damn-you-progressbar/
//     * https://gist.github.com/Mauin/62c24c8a53593c0a605e
//     * https://www.reddit.com/r/androiddev/comments/9vl9s8/test_progress_dialog_with_espresso/
//     */
//    private void stopPasswordProgressAnimation() {
//        DialogFrag_ProgressAuth dialog = ((DialogFrag_ProgressAuth) dialogsSpy.getDialogShowingNow());
//        WaitingThread waitingThread = new WaitingThread(100, 2000) {
//            ProgressBar progressBar;
//
//            public boolean task() {
//                return dialog.getProgressPassword() != null;
//            }
//        };
//        waitingThread.start();
//        WaitingUtils.joinWaitingThread(waitingThread);
//        Drawable notAnimatedDrawable = ContextCompat.getDrawable(activityTestRule.getActivity(), R.drawable.main_but_exit);
//        dialog.getProgressPassword().setIndeterminateDrawable(notAnimatedDrawable);
//    }
}