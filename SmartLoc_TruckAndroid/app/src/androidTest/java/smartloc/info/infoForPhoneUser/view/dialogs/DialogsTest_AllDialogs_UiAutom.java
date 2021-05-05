package smartloc.info.infoForPhoneUser.view.dialogs;

import org.junit.Test;

import smartloc.exceptions.MException;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.testInstrImplementations.TestBaseUiAutomator;
import smartloc.utils.EInstrTestException;

public class DialogsTest_AllDialogs_UiAutom extends TestBaseUiAutomator {

    // TODO test UiAutomator: test showing pending dialogs after the app went to background
    //  - when some dialogs did not make it to top in time before going to back
    //  - when some dialogs were scheduled while in background (e.g. Reminders, some HTTP response dialogs?)
    @Test
    public void whenComingFromBack__showPendingDialogs() {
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