package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;
import org.junit.Ignore;
import org.junit.Test;

import lombok.AllArgsConstructor;
import smartloc.truckphone.R;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.EInstrTestException;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_LONG_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.ORDER_ON_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_CAMERA_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_FILES_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_NET_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.RODO_DENIED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SIGNAL_LOST;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.isShowing;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithProblem;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithTextId;

public class DialogsTest_DialogQueue extends InstrTestBase {

//    // SCHEDULED AT QUEUE FRONT
//    /* 1 */ dialogsSpy.askPhoneNo();
//    /* 1 */ dialogsSpy.dlgLocTrackerStart();
//    /* 1 */ dialogsSpy.dlgCantCopyFromUnreadOrd();
//    /* 1 */ dialogsSpy.infoZeroCurrOrders();
//    /* 1 */ dialogsSpy.dlgAskDoExit();
//    /* 1 */ dialogsSpy.dlgAskDoNotExit();
//    /* 1 */ dialogsSpy.dlgLocTrackerStop();
//    /* 1 */ dialogsSpy.askEnableTracking(true, R.string.dialog_enable_tracking_mainactivity, R.string.dialog_enable_tracking_all_fixed);
//    /* 1 */ dialogsSpy.askRodo();
//
//    // SCHEDULED AT QUEUE END
//    /* 100 */ dialogsSpy.askInstallGoogle();
//    /* 100 */ dialogsSpy.askTurnOnGoogle();
//    /* 100 */ dialogsSpy.dlgAskPermissionsAll();
//    /* 100 */ dialogsSpy.dlgShowAuthProgres();
//    /* 100 */ dialogsSpy.infoServerStatus();
//    /* 100 */ dialogsSpy.dlgAskEnableNetwork();
//    /* 100 */ dialogsSpy.dlgAskEnableCamera();
//    /* 100 */ dialogsSpy.dlgAskEnableGallery();
//    /* 100 */ dialogsSpy.dlgAskEnableAuth(null);
//    /* 100 */ dialogsSpy.askEnableTracking(false, R.string.dialog_enable_tracking_wont_start_until_fix, R.string.dialog_enable_tracking_all_fixed);

    // MULTIPLE DIALOGS
    // =============================================================================================
    @Test
    public void withOneDialogScheduled__whenScheduleAnother_itShows_immediatelyAfterFirst() {

        // SCHEDULED AT QUEUE FRONT
        // ...........................................................
        dialogsSpy.infoZeroCurrOrders();
        dialogsSpy.dlgAskDoExit();

        viewWithTextId(R.string.dialog_info_zero_curr_orders).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        viewWithTextId(R.string.dialog_quit).check(isShowing());
        viewWithTextId(R.string.dialog_button_dont_quit).perform(click());
        viewWithTextId(R.string.dialog_quit).check(doesNotExist());


        // SCHEDULED AT QUEUE END
        // ...........................................................
        dialogsSpy.infoZeroCurrOrders();
        dialogsSpy.infoServerStatus();

        viewWithTextId(R.string.dialog_info_zero_curr_orders).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        viewWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
    }

    @Test
    public void withTwoDialogsScheduled__whenScheduleAnother_asLast__itShows_last() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));
        dialogsSpy.dlgAskDoNotExit();          // Dialogs schedule it FIRST in dialogQueue
        dialogsSpy.askInstallGoogle();      // Dialogs schedule it LAST in dialogQueue
        dialogsSpy.dlgAskPermissionsAll();     // Dialogs schedule it LAST in dialogQueue

        viewWithTextId(R.string.dialog_really_quit).check(isShowing());
        viewWithTextId(R.string.dialog_button_dont_quit).perform(click());

        viewWithTextId(GOOGLE_MISSING.dialogTxt).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        viewWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(isShowing());
    }

    @Test
    public void withTwoDialogsScheduled__whenScheduleAnother_asFirst__itShows_immediatelyFirst() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));

        dialogsSpy.askInstallGoogle();      // Dialogs schedule it LAST in dialogQueue
        dialogsSpy.dlgAskPermissionsAll();     // Dialogs schedule it LAST in dialogQueue
        dialogsSpy.dlgAskDoNotExit();          // Dialogs schedule it FIRST in dialogQueue

        viewWithTextId(GOOGLE_MISSING.dialogTxt).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        viewWithTextId(R.string.dialog_really_quit).check(isShowing());
        viewWithTextId(R.string.dialog_button_dont_quit).perform(click());

        viewWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(isShowing());
    }


    // REMOVE DIALOG
    // =============================================================================================
    @Test
    public void withSingleAskFix_dialogScheduled__whenProblemFixed__itNeverShows() {
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_OFF, PERMISSIONS_ANY_OFF));

        // 1.
        dialogsSpy.dlgAskDoExit();
        // 2.
        dialogsSpy.askTurnOnGoogle();
        // 3.
        dialogsSpy.dlgAskEnableNetwork();

        // let's fix the problem befor askTurnOnGoogle() shows - so it should not show
        assertTrue(appStateSpy.hasProblem(GOOGLE_OFF));
        problemFixerSpy.fix(GOOGLE_OFF);
        assertFalse(appStateSpy.hasProblem(GOOGLE_OFF));

        // 1. should SHOW
        viewWithTextId(R.string.dialog_quit).check(isShowing());
        viewWithTextId(R.string.dialog_button_dont_quit).perform(click());

        // 2. should NOT SHOW - the problem has been fixed by now
        viewWithProblem(GOOGLE_OFF).check(doesNotExist());

        // 3. should SHOW
        viewWithTextId(R.string.dialog_problems_network_ok).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).perform(click());
    }

    @Test
    public void withMultiple_askFixDialog_Scheduled__whenProblemFixed__itNeverShowsAgain() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        // hence we must create the problems, otherwise the test will fail due to the dialogs not showing
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));

        // 1
        dialogsSpy.dlgAskDoNotExit();          // should show
        // 2
        dialogsSpy.askInstallGoogle();      // should show - and we click fix the problem here
        // 3
        dialogsSpy.dlgAskPermissionsAll();     // should show
        // 4
        dialogsSpy.askInstallGoogle();      // should NOT SHOW - the problem has been fixed by now
        // 5
        dialogsSpy.infoServerStatus();  // should show - DialogFrag_Problems_ServerStatus has ok message, so will show alson on null problems
        // 6
        dialogsSpy.askInstallGoogle();      // should NOT SHOW - the problem has been fixed by now
        // 7
        dialogsSpy.infoServerStatus();  // should NOT SHOW - it has been dropped in Dialogs.showNextDialog() because prev instance returned true from dropWaitingBrothers()


        // 1. should SHOW
        viewWithTextId(R.string.dialog_really_quit).check(isShowing());
        viewWithTextId(R.string.dialog_button_dont_quit).perform(click());

        // 2. should SHOW
        viewWithTextId(GOOGLE_MISSING.dialogTxt).check(isShowing());
        viewWithTextId(R.string.dialog_button_fix_problem).perform(click());

        // 3. should SHOW
        viewWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        // 4 should NOT show
        viewWithTextId(GOOGLE_MISSING.dialogTxt).check(doesNotExist());

        // 5. should SHOW
        viewWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        // 6. should NOT show
        viewWithTextId(GOOGLE_MISSING.dialogTxt).check(doesNotExist());

        // 7. should NOT show
        viewWithTextId(R.string.dialog_problems_server_ok).check(doesNotExist());
    }


    // MULTI PROBLEM FIX DIALOG
    // =============================================================================================
    @Test
    public void whenCancel__neverShowsAgain() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_FILES_OFF,
                PERMISSION_CAMERA_OFF
        ));
        dialogsSpy.dlgAskEnableCamera();

        viewWithTextId(R.string.dialog_problems_camera).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        onView(withText(R.string.dialog_problems_camera)).check(doesNotExist());
    }

    @Test
    public void whenProblemsFound__shows_theProblems__andAfterProblemFix_returnsImmediately() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_NET_OFF,
                NETWORK_LONG_OFF
        ));
        dialogsSpy.dlgAskEnableAuth();

        viewWithTextId(R.string.dialog_problems_auth).check(isShowing());
        tapFixProblem(PERMISSIONS_ANY_OFF);

        viewWithTextId(R.string.dialog_problems_auth).check(isShowing());
        tapFixProblem(NETWORK_LONG_OFF);

        viewWithTextId(R.string.dialog_problems_auth_ok).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        onView(withText(R.string.dialog_problems_auth)).check(doesNotExist());
        onView(withText(R.string.dialog_problems_auth_ok)).check(doesNotExist());
    }

    @Test
    public void whenProblemsNotFound__shows_noProblemsVersion_andNeverCallsRepeat() {
        dialogsSpy.infoServerStatus();
        viewWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        verify(dialogsSpy, never()).repeatInfoServerStatus();
        viewWithTextId(R.string.dialog_problems_server_out).check(doesNotExist());
        viewWithTextId(R.string.dialog_problems_server_ok).check(doesNotExist());
    }

    @Test  // TODO 0: fix test
    public void whenOneProblemFound__showsTheProblem__andWhenProblemFixed__shows_noProblemsVersion_immediately() {
        appStateSpy.prepProblems(makeProblemArr(
                NETWORK_LONG_OFF
        ));
        dialogsSpy.infoServerStatus();

        viewWithTextId(R.string.dialog_problems_server_out).check(isShowing());
        viewWithProblem(NETWORK_LONG_OFF).perform(click());

        viewWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        viewWithTextId(R.string.dialog_problems_server_out).check(doesNotExist());
        viewWithTextId(R.string.dialog_problems_server_ok).check(doesNotExist());
    }

    @Test
    public void whenNullProblemsFound__andNotNullStringAllFixed__shows_noProblemsVersion_immediately() {
        dialogsSpy.dlgAskEnableAuth();
        viewWithTextId(R.string.dialog_problems_auth_ok).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).check(isShowing());
    }

    @Test
    public void whenNullProblemsFound__andNullStringAllFixed__neverShowsAgain() {
        appStateSpy.prepProblems(makeProblemArr(NETWORK_LONG_OFF));

        // We show another dialog for the test to prove that it never found dlgAskEnableGallery
        // not because it looked for it before it had a chance to show, but because it really
        // never showed. (debug DialogFrag_Problems.onDetach() - you'll see it is called after
        // first assertion here)
        dialogsSpy.dlgAskEnableGallery();
        dialogsSpy.dlgAskEnableNetwork();

        viewWithTextId(R.string.dialog_problems_files).check(doesNotExist());
        viewWithTextId(R.string.dialog_problems_network).check(isShowing());
//        viewWithTextId(R.string.dialog_button_ok).check(doesNotExist());
    }


    // REMOVE BROTHERS
    // =============================================================================================
    @Test
    public void with_infoMessageDialog_multipleScheduled__onlyFirstShows() {
        dialogsSpy.dlgCantCopyFromUnreadOrd();
        dialogsSpy.infoZeroCurrOrders();
        dialogsSpy.dlgCantCopyFromUnreadOrd();
        dialogsSpy.dlgCantCopyFromUnreadOrd();
        dialogsSpy.infoZeroCurrOrders();
        dialogsSpy.infoZeroCurrOrders();

        viewWithTextId(R.string.dialog_info_cant_copy_unread_order).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        viewWithTextId(R.string.dialog_info_zero_curr_orders).check(isShowing());
        viewWithTextId(R.string.dialog_button_ok).perform(click());

        viewWithTextId(R.string.dialog_info_cant_copy_unread_order).check(doesNotExist());
        viewWithTextId(R.string.dialog_info_zero_curr_orders).check(doesNotExist());
    }

    @Ignore("So far no DialogFrag_Problems withSimple dropWaitingBrothers() ever returns false")
    @Test
    public void with_notDropBrothersDialog_multipleScheduled__whenProblemsNotFixed__allShow() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Ignore("So far no DialogFrag_Problems withSimple dropWaitingBrothers() ever returns false")
    @Test
    public void with_doDropBrothersDialog_multipleScheduled__whenProblemsAllFixed__neverShowsAgain() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void with_doDropBrothersDialog_multipleScheduled__whenProblemsNotFixed__allShow() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        // hence we must create the problems, otherwise the test will fail due to the dialogs not showing
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));

        // 1
        dialogsSpy.dlgAskDoNotExit();          // should show
        // 2
        dialogsSpy.askInstallGoogle();      // should show - we click CANCEL
        // 3
        dialogsSpy.dlgAskPermissionsAll();     // should show
        // 4
        dialogsSpy.askInstallGoogle();      // should NOT show - problems still not fixed (cancelled) - BUT we clicked CANCEL
        // 5
        dialogsSpy.infoServerStatus();      // should show - DialogFrag_Problems_ServerStatus has ok message, so will show also on null problems
        // 6
        dialogsSpy.askInstallGoogle();      // should NOT show - clicked cancel - eveh though problems still not fixed (cancelled) - we click FIX
        // 7
        dialogsSpy.infoServerStatus();      // should NOT show - clicked cancel - we just fixed GOOGLE_MISSING problem in askInstallGoogle() dialog above


        // 1. should SHOW
        viewWithTextId(R.string.dialog_really_quit).check(isShowing());
        viewWithTextId(R.string.dialog_button_dont_quit).perform(click());

        // 2. should SHOW
        viewWithTextId(GOOGLE_MISSING.dialogTxt).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        // 3. should SHOW
        viewWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        // 4 should NOT SHOW
        viewWithTextId(GOOGLE_MISSING.dialogTxt).check(doesNotExist());
//        viewWithTextId(GOOGLE_MISSING.dialogTxt).check(isNotifShowing());
//        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        // 5. should SHOW
        viewWithTextId(R.string.dialog_problems_server_out).check(isShowing());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());

        // 6. should NOT SHOW
        viewWithTextId(GOOGLE_MISSING.dialogTxt).check(doesNotExist());
//        viewWithProblem(GOOGLE_MISSING).check(isNotifShowing());
//        viewWithTextId(R.string.dialog_button_fix_problem).perform(click());

        // 7. should NOT SHOW
        viewWithTextId(R.string.dialog_problems_server_ok).check(doesNotExist());
//        viewWithTextId(R.string.dialog_problems_server_ok).check(isNotifShowing());
    }


    // MULTI-THREAD
    // =============================================================================================
    @Test
    public void whenMultiThreadsScheduleDialogs_atTheSameMoment__allDialogsAreShown() {
        long timeStart = System.currentTimeMillis() + 100;
        long offset = 0;

        showDialogOnTime(timeStart + offset, () -> dialogsSpy.dlgCantCopyFromUnreadOrd(), "dlgCantCopyFromUnreadOrd");
        showDialogOnTime(timeStart + offset, () -> dialogsSpy.infoZeroCurrOrders(), "infoZeroCurrOrders");
        showDialogOnTime(timeStart + offset, () -> dialogsSpy.dlgAskDoExit(), "dlgAskDoExit");

        assertTrue(checkDialogShowing(
                new DialogShowCheck(R.string.dialog_info_cant_copy_unread_order, R.string.dialog_button_ok),
                new DialogShowCheck(R.string.dialog_info_zero_curr_orders, R.string.dialog_button_ok),
                new DialogShowCheck(R.string.dialog_button_dont_quit, R.string.dialog_button_dont_quit)
        ));
        assertTrue(checkDialogShowing(
                new DialogShowCheck(R.string.dialog_info_cant_copy_unread_order, R.string.dialog_button_ok),
                new DialogShowCheck(R.string.dialog_info_zero_curr_orders, R.string.dialog_button_ok),
                new DialogShowCheck(R.string.dialog_button_dont_quit, R.string.dialog_button_dont_quit)
        ));
        assertTrue(checkDialogShowing(
                new DialogShowCheck(R.string.dialog_info_cant_copy_unread_order, R.string.dialog_button_ok),
                new DialogShowCheck(R.string.dialog_info_zero_curr_orders, R.string.dialog_button_ok),
                new DialogShowCheck(R.string.dialog_button_dont_quit, R.string.dialog_button_dont_quit)
        ));
    }

    @Test
    public void whenMultiProblemIsShowing_andOtherThreadFixesProblem__theDialogReturns_lessTheProblem() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_LOC_OFF,
                RODO_DENIED,
                NETWORK_LONG_OFF,
                SIGNAL_LOST,
                ORDER_ON_TRACKING_OFF,
                TRACKING_OFF,
                GPS_OFF,
                SWITCH_TO_GPS
        ));

        dialogsSpy.askEnableTracking(
                false,
                R.string.dialog_enable_tracking_during_order,
                R.string.dialog_enable_tracking_now_fixed
        );

        viewWithTextId(R.string.dialog_enable_tracking_during_order).check(isShowing());
        viewWithProblem(PERMISSIONS_ANY_OFF).check(isShowing());

        // Other thread fixes the problem
        WaitingThread waitingThread = WaitingUtils.justStartWaiting(200);
        new Thread(() -> problemFixerSpy.fix(PERMISSION_LOC_OFF)).start();
        waitingThread.threadJoin();

        // The user clicks anything - the problem fixed in other thread is gone
        viewWithProblem(RODO_DENIED).perform(click());
        viewWithProblem(PERMISSIONS_ANY_OFF).check(doesNotExist());
        viewWithTextId(R.string.dialog_button_cancel).perform(click());
    }


    // ============================================================================================
    private void tapFixProblem(EProblem problem) {
        viewWithProblem(problem).perform(click());
        verify(problemFixerSpy, times(1)).fix(eq(problem));
        viewWithProblem(problem).check(doesNotExist());
    }

    private void showDialogOnTime(long timestamp, @NotNull Runnable dialogRun, @NotNull String dialogName) {
        if (timestamp <= System.currentTimeMillis())
            throw new RuntimeException("Too short time for showing: " + dialogName);

        WaitingThread waitingThread = new WaitingThread(timestamp, 1.0) {
            public boolean task() {
                return true;
            }
        };
        waitingThread.start();
        waitingThread.threadJoin();
        new Thread(dialogRun).start();
    }

    private boolean checkDialogShowing(DialogShowCheck... dialogShowChecks) {
        for (DialogShowCheck dialog : dialogShowChecks)
            try {
                viewWithTextId(dialog.textId).check(isShowing());
                viewWithTextId(dialog.buttonId).perform(click());
                // if we got past this line then the dialog is showing;
                return true;
            } catch (Exception e) {
                // dialog is not showing, try next one
            }

        return false;
    }

    @AllArgsConstructor
    private static class DialogShowCheck {
        final int textId;
        final int buttonId;
    }
}
