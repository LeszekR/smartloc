package smartloc.info.infoForPhoneUser.view.dialogs;

import org.junit.Test;

import smartloc.exceptions.MException;
import smartloc.testInstrImplementations.DialogsTestBase;
import smartloc.truckPhone.R;
import smartloc.utils.EInstrTestException;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.utils.InstrTestUtils.makeProblemArr;
import static smartloc.utils.InstrTestUtils.viewWithText;
import static smartloc.utils.InstrTestUtils.viewWithTextId;

public class DialogsTest_DialogQueue extends DialogsTestBase {

    // SCHEDULED AT QUEUE END
    // dialogsSpy.askInstallGoogle();
    // dialogsSpy.askTurnOnGoogle();
    // dialogsSpy.askPermissionsAll();
    // dialogsSpy.showAuthProgres();
    // dialogsSpy.infoServerStatus(null);
    // dialogs.askEnableNetwork(null)
    // dialogs.askEnableCamera(null)
    // dialogs.askEnableGallery(null)
    // dialogs.askEnableAuth(null)
    // dialogs.askEnableTracking(true, ...)

    // SCHEDULED AT QUEUE FRONT
    // dialogsSpy.askDoExit();
    // dialogsSpy.askDoNotExit();
    // dialogs.cantCopyFromUnreadOrd()
    // dialogs.infoZeroCurrOrders()
    // dialogs.locTrackerStart()
    // dialogs.locTrackerStop()
    // dialogs.askEnableTracking(false, ...)
    // dialogs.askRodo()
    // dialogs.askInstallGoogle()
    // dialogs.askTurnOnGoogle()
    // dialogs.askPermissionsAll()

    // MULTIPLE DIALOGS
    // =============================================================================================
    @Test
    public void d08_withOneDialogScheduled__whenScheduleAnother_itShows_immediatelyAfterFirst() {
        dialogsSpy.infoZeroCurrOrders();
        dialogsSpy.askDoExit();

        viewWithTextId(R.string.dialog_info_zero_curr_orders).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        viewWithTextId(R.string.dialog_quit).check(matches(isDisplayed()));
    }

    @Test
    public void d10_withTwoDialogsScheduled__whenScheduleAnother_asLast__itShows_last() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));

        dialogsSpy.askDoNotExit();          // Dialogs schedule it FIRST in dialogQueue
        dialogsSpy.askInstallGoogle();      // Dialogs schedule it LAST in dialogQueue
        dialogsSpy.askPermissionsAll();     // Dialogs schedule it LAST in dialogQueue

        viewWithTextId(R.string.dialog_really_quit).check(matches(isDisplayed()));
        viewWithTextId(R.string.button_dont_quit).perform(click());

        viewWithText(GOOGLE_MISSING.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        viewWithText(PERMISSIONS_ANY_OFF.dialogTxt).check(matches(isDisplayed()));
    }

    @Test
    public void d12_withTwoDialogsScheduled__whenScheduleAnother_asFirst__itShows_immediatelyFirst() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));

        dialogsSpy.askInstallGoogle();      // Dialogs schedule it LAST in dialogQueue
        dialogsSpy.askPermissionsAll();     // Dialogs schedule it LAST in dialogQueue
        dialogsSpy.askDoNotExit();          // Dialogs schedule it FIRST in dialogQueue

        viewWithText(GOOGLE_MISSING.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        viewWithTextId(R.string.dialog_really_quit).check(matches(isDisplayed()));
        viewWithTextId(R.string.button_dont_quit).perform(click());

        viewWithText(PERMISSIONS_ANY_OFF.dialogTxt).check(matches(isDisplayed()));
    }


    // REMOVE DIALOG
    // =============================================================================================
    @Test
    public void f14_withSingleAskFix_dialogScheduled__whenProblemFixed__itNeverShows() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));

        // 1
        dialogsSpy.askDoNotExit();          // should show
        // 2
        dialogsSpy.askInstallGoogle();      // should show - and we click fix the problem here
        // 3
        dialogsSpy.askPermissionsAll();     // should show
        // 4
        dialogsSpy.askInstallGoogle();      // should NOT SHOW - the problem has been fixed by now
        // 5
        dialogsSpy.infoServerStatus(null);  // should show - DialogFrag_Problems_ServerStatus has ok message, so will show alson on null problems
        // 6
        dialogsSpy.askInstallGoogle();      // should NOT SHOW - the problem has been fixed by now
        // 7
        dialogsSpy.infoServerStatus(null);  // should NOT SHOW - it has been dropped in Dialogs.showNextDialog() because prev instance returned true from dropWaitingBrothers()


        // 1. should SHOW
        viewWithTextId(R.string.dialog_really_quit).check(matches(isDisplayed()));
        viewWithTextId(R.string.button_dont_quit).perform(click());

        // 2. should SHOW
        viewWithText(GOOGLE_MISSING.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_fix_problem).perform(click());

        // 3. should SHOW
        viewWithText(PERMISSIONS_ANY_OFF.dialogTxt).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        // 4 should NOT show
        viewWithText(GOOGLE_MISSING.dialogTxt).check(doesNotExist());

        // 5. should SHOW
        viewWithTextId(R.string.dialog_problems_server_ok).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        // 6. should NOT show
        viewWithText(GOOGLE_MISSING.dialogTxt).check(doesNotExist());

        // 7. should NOT show
        viewWithTextId(R.string.dialog_problems_server_ok).check(doesNotExist());
    }

    @Test
    public void f16_withMultipleAskFix_dialogsScheduled__whenProlemFixed__itNeverShows() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    // MULTI PROBLEM FIX DIALOG
    // =============================================================================================
    @Test
    public void h18_whenProblemsFound__shows_theProblems_andRepeatsFirst_immediatelyOnDismiss() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void h20_whenProblemsNotFound__shows_noProblemsVersion_andNeverCallsRepeat() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void h22_whenOneProblemFound__showsTheProblem__andWhenProblemFixed__shows_noProblemsVersion_immediately() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void h24_whenLastProblemFixed__andNotNullStringAllFixed__shows_noProblemsVersion_immediately() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void h26_whenLastProblemFixed__andNullStringAllFixed__neverShows_noProblemsVersion() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    // MULTI PROBLEM FIX REMOVE BROTHERS
    // =============================================================================================
    @Test
    public void j28_with_noRemoveBrothersDialog_multipleScheduled__whenProblemsAllFixed__allShowAnyway() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j30_with_noRemoveBrothersDialog_multipleScheduled__whenProblemsNotFixed__allShow() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j32_with_doRemoveBrothersDialog_multipleScheduled__whenProblemsAllFixed__neverShowsAgain() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j34_with_doRemoveBrothersDialog_multipleScheduled__whenProblemsNotFixed__allShow() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    // MULTI-THREAD
    // =============================================================================================
    @Test
    public void l36_whenMultiThreadsScheduleDialogs_atTheSameMoment__allDialogsAreShown() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void l38_whenMultiProblemIsShowing_andOtherThreadFixesProblem__theDialogReturns_lessTheProblem() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}
