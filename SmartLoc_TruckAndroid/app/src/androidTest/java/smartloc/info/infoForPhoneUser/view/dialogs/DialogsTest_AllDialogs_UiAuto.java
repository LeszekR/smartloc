package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.RemoteException;

import org.junit.Before;
import org.junit.Test;

import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.Until;
import smartloc.exceptions.MException;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.testInstrImplementations.TestBaseUiAuto_AppLaunched;
import smartloc.truckPhone.R;
import smartloc.utils.EInstrTestException;

import static org.junit.Assert.assertNotNull;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.utils.InstrTestUtils.PACKAGE_NAME;
import static smartloc.utils.InstrTestUtils.makeProblemArr;
import static smartloc.utils.InstrTestUtils.returnToApplication;
import static smartloc.utils.InstrTestUtils.waitTime;

public class DialogsTest_AllDialogs_UiAuto extends TestBaseUiAuto_AppLaunched {

    protected Dialogs dialogsSpy;
    private UiObject uiObject;


    @Before
    public void setUp() {
        super.setUp();
        dialogsSpy = appGraph.dialogs();
    }

    // TODO test UiAutomator: test showing pending dialogs after the app went to background
    //  - when some dialogs did not make it to top in time before going to back
    //  - when some dialogs were scheduled while in background (e.g. Reminders, some HTTP response dialogs?)
    @Test
    public void whenComingFromBack__showPendingDialogs() throws RemoteException, UiObjectNotFoundException {
        appStateSpy.prepProblems(makeProblemArr(
                GOOGLE_MISSING,
                PERMISSIONS_ANY_OFF));


        // TU PRZERWAŁEM - TODO add cases for dialogs that need injection
        // schedule multiple dialogs
        dialogsSpy.askDoExit();
        dialogsSpy.askInstallGoogle();
        dialogsSpy.askPermissionsAll();

        // check first dialog shows
        assertNotNull(device.findObject(byTextId(R.string.dialog_button_dont_quit)));

        // go to background, come back to top
        device.pressHome();
        returnToApplication(device);
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());

        // close previous dialog
        device.findObject(byTextId(R.string.dialog_button_dont_quit)).click();

        // check next dialog shows
        assertNotNull(device.findObject(byText(GOOGLE_MISSING.dialogTxt)));
        assertNotNull(device.findObject(byText(PERMISSIONS_ANY_OFF.dialogTxt)));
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