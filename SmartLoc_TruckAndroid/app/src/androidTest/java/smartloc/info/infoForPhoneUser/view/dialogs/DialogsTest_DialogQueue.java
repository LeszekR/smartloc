package smartloc.info.infoForPhoneUser.view.dialogs;

import org.junit.Test;

import smartloc.exceptions.MException;
import smartloc.testInstrImplementations.DialogsTestBase;
import smartloc.truckPhone.R;
import smartloc.utils.EInstrTestException;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_CAMERA_OFF;
import static smartloc.utils.InstrTestUtils.makeProblemArr;
import static smartloc.utils.InstrTestUtils.viewWithText;
import static smartloc.utils.InstrTestUtils.viewWithTextId;

public class DialogsTest_DialogQueue extends DialogsTestBase {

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
        appStateSpy.prepProblems(makeProblemArr(PERMISSIONS_ANY_OFF));
        appStateSpy.prepProblems(makeProblemArr(PERMISSION_CAMERA_OFF));

        dialogsSpy.infoZeroCurrOrders();
        dialogsSpy.askPermissionsAll();
        dialogsSpy.askEnableCamera(null);

        // TU PRZERWAŁEM - uporządkować, może testować kolejkę na mockach a nie instrumented
        // bo na prawdziwych zbyt wiele mechanizmów - dużo dialogów ma priorytet showFirst

        viewWithTextId(R.string.dialog_info_zero_curr_orders).check(matches(isDisplayed()));
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        viewWithText(PERMISSIONS_ANY_OFF.dialogTxt).check(matches(isDisplayed()));
        problemFixerSpy.fix(PERMISSIONS_ANY_OFF);
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        viewWithText(PERMISSION_CAMERA_OFF.dialogTxt).check(matches(isDisplayed()));
//        viewWithTextId(R.string.dialog_quit).check(matches(isDisplayed()));
    }

    @Test
    public void d12_withTwoDialogsScheduled__whenScheduleAnother_asFirst__itShows_immediatelyFirst() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    // REMOVE DIALOG
    // =============================================================================================
    @Test
    public void f14_withSingleDialogScheduled__whenRemove__itNeverShows() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f16_withMultipleInstancesScheduled__whenRemove__itNeverShows() {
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
