package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;
import org.junit.Test;

import lombok.AllArgsConstructor;
import smartloc.truckphone.R;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseEspresso;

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
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GSM_SIGNAL_LOST;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_LONG_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.ORDER_ON_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_CAMERA_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_FILES_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_NET_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.RODO_DENIED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.mainThread;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTimeMs;

public class DialogsTest_DialogQueue extends InstrTestBaseEspresso {

//    // SCHEDULED AT QUEUE FRONT
//    /* 1 */ mainThread(() -> dialogsSpy.askPhoneNo());
//    /* 1 */ mainThread(() -> dialogsSpy.dlgLocTrackerStart());
//    /* 1 */ mainThread(() -> dialogsSpy.dlgCantCopyFromUnreadOrd());
//    /* 1 */ mainThread(() -> dialogsSpy.infoZeroCurrOrders());
//    /* 1 */ mainThread(() -> dialogsSpy.dlgAskDoExit());
//    /* 1 */ mainThread(() -> dialogsSpy.dlgAskDoNotExit());
//    /* 1 */ mainThread(() -> dialogsSpy.dlgLocTrackerStop());
//    /* 1 */ dialogsSpy.askEnableTracking(true, R.string.dialog_enable_tracking_mainactivity, R.string.dialog_enable_tracking_all_fixed);
//    /* 1 */ mainThread(() -> dialogsSpy.askRodo());
//
//    // SCHEDULED AT QUEUE END
//    /* 100 */ mainThread(() -> dialogsSpy.askInstallGoogle());
//    /* 100 */ mainThread(() -> dialogsSpy.askTurnOnGoogle());
//    /* 100 */ mainThread(() -> dialogsSpy.dlgAskPermissionsAll());
//    /* 100 */ mainThread(() -> dialogsSpy.dlgShowAuthProgres());
//    /* 100 */ mainThread(() -> dialogsSpy.infoServerStatus());
//    /* 100 */ mainThread(() -> dialogsSpy.dlgAskEnableNetwork());
//    /* 100 */ mainThread(() -> dialogsSpy.dlgAskEnableCamera());
//    /* 100 */ mainThread(() -> dialogsSpy.dlgAskEnableGallery());
//    /* 100 */ dialogsSpy.dlgAskEnableAuth(null);
//    /* 100 */ dialogsSpy.askEnableTracking(false, R.string.dialog_enable_tracking_wont_start_until_fix, R.string.dialog_enable_tracking_all_fixed);

    // MULTIPLE DIALOGS
    // =============================================================================================
    @Test
    public void withOneDialogScheduled__whenScheduleAnother_itShows_immediatelyAfterFirst() {

        // SCHEDULED AT QUEUE FRONT
        // ...........................................................
        mainThread(() -> dialogsSpy.infoZeroCurrOrders());
        mainThread(() -> dialogsSpy.dlgAskDoExit());

        // TU PRZERWAŁEM - dialogs show in reversed sequence
        viewWaitWithTextId(R.string.dialog_info_zero_curr_orders).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());

        viewWaitWithTextId(R.string.dialog_quit).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_dont_quit).perform(click());
        assertNotExistsWithTextId(R.string.dialog_quit);


        // SCHEDULED AT QUEUE END
        // ...........................................................
        mainThread(() -> dialogsSpy.infoZeroCurrOrders());
        mainThread(() -> dialogsSpy.infoServerStatus());

        viewWaitWithTextId(R.string.dialog_info_zero_curr_orders).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());

        viewWaitWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
    }

    @Test
    public void withTwoDialogsScheduled__whenScheduleAnother_asLast__itShows_last() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));
        mainThread(() -> dialogsSpy.dlgAskDoNotExit());          // Dialogs schedule it FIRST in dialogQueue
        mainThread(() -> dialogsSpy.askInstallGoogle());      // Dialogs schedule it LAST in dialogQueue
        mainThread(() -> dialogsSpy.dlgAskPermissionsAll());     // Dialogs schedule it LAST in dialogQueue

        viewWaitWithTextId(R.string.dialog_really_quit).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_dont_quit).perform(click());

        viewWaitWithTextId(GOOGLE_MISSING.dialogTxt).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());

        viewWaitWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(isShowing());
    }

    @Test
    public void withTwoDialogsScheduled__whenScheduleAnother_asFirst__itShows_immediatelyFirst() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));

        mainThread(() -> dialogsSpy.askInstallGoogle());      // Dialogs schedule it LAST in dialogQueue
        mainThread(() -> dialogsSpy.dlgAskPermissionsAll());     // Dialogs schedule it LAST in dialogQueue
        mainThread(() -> dialogsSpy.dlgAskDoNotExit());          // Dialogs schedule it FIRST in dialogQueue

        viewWaitWithTextId(GOOGLE_MISSING.dialogTxt).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());

        viewWaitWithTextId(R.string.dialog_really_quit).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_dont_quit).perform(click());

        viewWaitWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(isShowing());
    }


    // REMOVE DIALOG
    // =============================================================================================
    @Test
    public void withSingleAskFix_dialogScheduled__whenProblemFixed__itNeverShows() {
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_OFF, PERMISSIONS_ANY_OFF));

        // 1.
        mainThread(() -> dialogsSpy.dlgAskDoExit());
        // 2.
        mainThread(() -> dialogsSpy.askTurnOnGoogle());
        // 3.
        mainThread(() -> dialogsSpy.dlgAskEnableNetwork());

        // let's fix the problem befor askTurnOnGoogle() shows - so it should not show
        assertTrue(appStateSpy.hasProblem(GOOGLE_OFF));
        problemFixerSpy.fix(GOOGLE_OFF);
        assertFalse(appStateSpy.hasProblem(GOOGLE_OFF));

        // 1. should SHOW
        viewWaitWithTextId(R.string.dialog_quit).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_dont_quit).perform(click());

        // 2. should NOT SHOW - the problem has been fixed by now
        viewWithProblem(GOOGLE_OFF).check(doesNotExist());

        // 3. should SHOW
        viewWaitWithTextId(R.string.dialog_problems_network_ok).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());
    }

    @Test
    public void withMultiple_askFixDialog_Scheduled__whenProblemFixed__itNeverShowsAgain() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        // hence we must create the problems, otherwise the test will fail due to the dialogs not showing
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));

        // 1
        mainThread(() -> dialogsSpy.dlgAskDoNotExit());          // should show
        // 2
        mainThread(() -> dialogsSpy.askInstallGoogle());      // should show - and we click fix the problem here
        // 3
        mainThread(() -> dialogsSpy.dlgAskPermissionsAll());     // should show
        // 4
        mainThread(() -> dialogsSpy.askInstallGoogle());      // should NOT SHOW - the problem has been fixed by now
        // 5
        mainThread(() -> dialogsSpy.infoServerStatus());  // should show - DialogFrag_Problems_ServerStatus has ok message, so will show alson on null problems
        // 6
        mainThread(() -> dialogsSpy.askInstallGoogle());      // should NOT SHOW - the problem has been fixed by now
        // 7
        mainThread(() -> dialogsSpy.infoServerStatus());  // should NOT SHOW - it has been dropped in Dialogs.showNextDialog() because prev instance returned true from dropWaitingBrothers());


        // 1. should SHOW
        viewWaitWithTextId(R.string.dialog_really_quit).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_dont_quit).perform(click());

        // 2. should SHOW
        viewWaitWithTextId(GOOGLE_MISSING.dialogTxt).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_fix_problem).perform(click());

        // 3. should SHOW
        viewWaitWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());

        // 4 should NOT show
        assertNotExistsWithTextId(GOOGLE_MISSING.dialogTxt);

        // 5. should SHOW
        viewWaitWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());

        // 6. should NOT show
        assertNotExistsWithTextId(GOOGLE_MISSING.dialogTxt);

        // 7. should NOT show
        assertNotExistsWithTextId(R.string.dialog_problems_server_ok);
    }


    // MULTI PROBLEM FIX DIALOG
    // =============================================================================================
    @Test
    public void whenCancel__neverShowsAgain() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_FILES_OFF,
                PERMISSION_CAMERA_OFF
        ));
        mainThread(() -> dialogsSpy.dlgAskEnableCamera());

        viewWaitWithTextId(R.string.dialog_problems_camera).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());

        assertNotExistsWithTextId(R.string.dialog_problems_camera);
    }

    @Test
    public void whenProblemsFound__shows_theProblems__andAfterProblemFix_returnsImmediately() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_NET_OFF,
                NETWORK_LONG_OFF
        ));
        mainThread(() -> dialogsSpy.dlgAskEnableAuth());

        viewWaitWithTextId(R.string.dialog_problems_auth).check(isShowing());
        tapFixProblem(PERMISSIONS_ANY_OFF);

        viewWaitWithTextId(R.string.dialog_problems_auth).check(isShowing());
        tapFixProblem(NETWORK_LONG_OFF);

        uiWaitAssertVisible(uiByTextId(R.string.dialog_problems_auth_ok));
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());

        assertNotExistsWithTextId(R.string.dialog_problems_auth);
        assertNotExistsWithTextId(R.string.dialog_problems_auth_ok);
    }

    @Test
    public void whenProblemsNotFound__shows_noProblemsVersion_andNeverCallsRepeat() {
        mainThread(() -> dialogsSpy.infoServerStatus());
        viewWaitWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());

        verify(dialogsSpy, never()).repeatInfoServerStatus();
        assertNotExistsWithTextId(R.string.dialog_problems_server_out);
        assertNotExistsWithTextId(R.string.dialog_problems_server_ok);
    }

    @Test  // FIXED: 22-03-28
    public void whenOneProblemFound__showsTheProblem__andWhenProblemFixed__shows_noProblemsVersion_immediately() {
        appStateSpy.prepProblems(makeProblemArr(
                NETWORK_OFF
        ));
        mainThread(() -> dialogsSpy.infoServerStatus());

        viewWaitWithTextId(R.string.dialog_problems_server_out).check(isShowing());
        viewWaitWithProblem(NETWORK_OFF).perform(click());

        viewWaitWithTextId(R.string.dialog_problems_server_ok).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());

        assertNotExistsWithTextId(R.string.dialog_problems_server_out);
        assertNotExistsWithTextId(R.string.dialog_problems_server_ok);
    }

    @Test
    public void whenNullProblemsFound__andNotNullStringAllFixed__shows_noProblemsVersion_immediately() {
        mainThread(() -> dialogsSpy.dlgAskEnableAuth());
        uiWaitAssertVisible(uiByTextId(R.string.dialog_problems_auth_ok));
        viewWaitWithTextId(R.string.dialog_button_ok).check(isShowing());
    }

    @Test
    public void whenNullProblemsFound__andNullStringAllFixed__neverShowsAgain() {
        appStateSpy.prepProblems(makeProblemArr(NETWORK_LONG_OFF));

        // We show another dialog for the test to prove that it never found dlgAskEnableGallery
        // not because it looked for it before it had a chance to show, but because it really
        // never showed. (debug DialogFrag_Problems.onDetach() - you'll see it is called after
        // first assertion here)
        mainThread(() -> dialogsSpy.dlgAskEnableGallery());
        mainThread(() -> dialogsSpy.dlgAskEnableNetwork());

        assertNotExistsWithTextId(R.string.dialog_problems_files);
        viewWaitWithTextId(R.string.dialog_problems_network).check(isShowing());
//        assertNotExistsWithTextId(R.string.dialog_button_ok);
    }


    // REMOVE BROTHERS
    // =============================================================================================
    @Test
    public void with_infoMessageDialog_multipleScheduled__onlyFirstShows() {
        mainThread(() -> dialogsSpy.dlgCantCopyFromUnreadOrd());
        mainThread(() -> dialogsSpy.infoZeroCurrOrders());
        mainThread(() -> dialogsSpy.dlgCantCopyFromUnreadOrd());
        mainThread(() -> dialogsSpy.dlgCantCopyFromUnreadOrd());
        mainThread(() -> dialogsSpy.infoZeroCurrOrders());
        mainThread(() -> dialogsSpy.infoZeroCurrOrders());

        viewWaitWithTextId(R.string.dialog_info_cant_copy_unread_order).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());

        viewWaitWithTextId(R.string.dialog_info_zero_curr_orders).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_ok).perform(click());

        assertNotExistsWithTextId(R.string.dialog_info_cant_copy_unread_order);
        assertNotExistsWithTextId(R.string.dialog_info_zero_curr_orders);
    }

//    @Ignore("So far no DialogFrag_Problems withSimple dropWaitingBrothers() ever returns false")
//    @Test  // TODO 1: make test
//    public void with_notDropBrothersDialog_multipleScheduled__whenProblemsNotFixed__allShow() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }
//
//    @Ignore("So far no DialogFrag_Problems withSimple dropWaitingBrothers() ever returns false")
//    @Test  // TODO 1: make test
//    public void with_doDropBrothersDialog_multipleScheduled__whenProblemsAllFixed__neverShowsAgain() {
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
//    }

    @Test
    public void with_doDropBrothersDialog_multipleScheduled__whenProblemsNotFixed__allShow() {
        // ask...() dialogs check if problem persists before show, and do not show if it doesn't
        // hence we must create the problems, otherwise the test will fail due to the dialogs not showing
        appStateSpy.prepProblems(makeProblemArr(GOOGLE_MISSING, PERMISSIONS_ANY_OFF));

        // 1
        mainThread(() -> dialogsSpy.dlgAskDoNotExit());          // should show
        // 2
        mainThread(() -> dialogsSpy.askInstallGoogle());      // should show - we click CANCEL
        // 3
        mainThread(() -> dialogsSpy.dlgAskPermissionsAll());     // should show
        // 4
        mainThread(() -> dialogsSpy.askInstallGoogle());      // should NOT show - problems still not fixed (cancelled) - BUT we clicked CANCEL
        // 5
        mainThread(() -> dialogsSpy.infoServerStatus());      // should show - DialogFrag_Problems_ServerStatus has ok message, so will show also on null problems
        // 6
        mainThread(() -> dialogsSpy.askInstallGoogle());      // should NOT show - clicked cancel - eveh though problems still not fixed (cancelled) - we click FIX
        // 7
        mainThread(() -> dialogsSpy.infoServerStatus());      // should NOT show - clicked cancel - we just fixed GOOGLE_MISSING problem in askInstallGoogle()); dialog above


        // 1. should SHOW
        viewWaitWithTextId(R.string.dialog_really_quit).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_dont_quit).perform(click());

        // 2. should SHOW
        viewWaitWithTextId(GOOGLE_MISSING.dialogTxt).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());

        // 3. should SHOW
        viewWaitWithTextId(PERMISSIONS_ANY_OFF.dialogTxt).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());

        // 4 should NOT SHOW
        assertNotExistsWithTextId(GOOGLE_MISSING.dialogTxt);
//        viewWaitWithTextId(GOOGLE_MISSING.dialogTxt).check(isNotifShowing());
//        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());

        // 5. should SHOW
        viewWaitWithTextId(R.string.dialog_problems_server_out).check(isShowing());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());

        // 6. should NOT SHOW
        assertNotExistsWithTextId(GOOGLE_MISSING.dialogTxt);
//        viewWaitWithProblem(GOOGLE_MISSING).check(isNotifShowing());
//        viewWaitWithTextId(R.string.dialog_button_fix_problem).perform(click());

        // 7. should NOT SHOW
        assertNotExistsWithTextId(R.string.dialog_problems_server_ok);
//        viewWaitWithTextId(R.string.dialog_problems_server_ok).check(isNotifShowing());
    }


    // MULTI-THREAD
    // =============================================================================================
    @Test
    public void whenMultiThreadsScheduleDialogs_atTheSameMoment__allDialogsAreShown() {
        long timeStartMs = System.currentTimeMillis();
        long offsetMs = (int) (waitTimeMs() * 2);

//        showDialogOnTime(timeStartMs + offsetMs, () -> dialogsSpy.dlgCantCopyFromUnreadOrd(), "dlgCantCopyFromUnreadOrd");
//        showDialogOnTime(timeStartMs + offsetMs, () -> dialogsSpy.infoZeroCurrOrders(), "infoZeroCurrOrders");
//        showDialogOnTime(timeStartMs + offsetMs, () -> dialogsSpy.dlgAskDoExit(), "dlgAskDoExit");
        showDialogOnTime(timeStartMs + offsetMs, () -> mainThread(() -> dialogsSpy.dlgCantCopyFromUnreadOrd()), "dlgCantCopyFromUnreadOrd");
        showDialogOnTime(timeStartMs + offsetMs, () -> mainThread(() -> dialogsSpy.infoZeroCurrOrders()), "infoZeroCurrOrders");
        showDialogOnTime(timeStartMs + offsetMs, () -> mainThread(() -> dialogsSpy.dlgAskDoExit()), "dlgAskDoExit");

        // leave time for the first dialog to show
        appIsShowing = false;
        uiWaitAssertVisible(uiByTextId(R.string.button_main_all_orders));
//        uiWaitAssertVisibleTextContainsId(R.string.button_main_all_orders);
        appIsShowing = true;

        // wait for the first dialog to show (activity will drop to back)
        uiWaitAssertGone(uiByTextId(R.string.button_main_all_orders), (int) (waitTimeMs() * 2));

        assertTrue(checkDialogShowing(
                new DialogTextIds(R.string.dialog_info_cant_copy_unread_order, R.string.dialog_button_ok),
                new DialogTextIds(R.string.dialog_info_zero_curr_orders, R.string.dialog_button_ok),
                new DialogTextIds(R.string.dialog_button_dont_quit, R.string.dialog_button_dont_quit)
        ));
        assertTrue(checkDialogShowing(
                new DialogTextIds(R.string.dialog_info_cant_copy_unread_order, R.string.dialog_button_ok),
                new DialogTextIds(R.string.dialog_info_zero_curr_orders, R.string.dialog_button_ok),
                new DialogTextIds(R.string.dialog_button_dont_quit, R.string.dialog_button_dont_quit)
        ));
        assertTrue(checkDialogShowing(
                new DialogTextIds(R.string.dialog_info_cant_copy_unread_order, R.string.dialog_button_ok),
                new DialogTextIds(R.string.dialog_info_zero_curr_orders, R.string.dialog_button_ok),
                new DialogTextIds(R.string.dialog_button_dont_quit, R.string.dialog_button_dont_quit)
        ));
    }

    @Test
    public void whenMultiProblemIsShowing_andOtherThreadFixesProblem__theDialogReturns_lessTheProblem() {
        appStateSpy.prepProblems(makeProblemArr(
                PERMISSION_LOC_OFF,
                RODO_DENIED,
                NETWORK_LONG_OFF,
                GSM_SIGNAL_LOST,
                ORDER_ON_TRACKING_OFF,
                TRACKING_OFF,
                GPS_OFF,
                SWITCH_TO_GPS
        ));

        mainThread(() -> dialogsSpy.askEnableTracking(
                false,
                R.string.dialog_enable_tracking_during_order,
                R.string.dialog_enable_tracking_now_fixed
        ));

        viewWaitWithTextId(R.string.dialog_enable_tracking_during_order).check(isShowing());
        viewWaitWithProblem(PERMISSIONS_ANY_OFF).check(isShowing());

        // Other thread fixes the problem
        WaitingThread waitingThread = WaitingUtils.justStartWaiting(200);
        new Thread(() -> problemFixerSpy.fix(PERMISSION_LOC_OFF)).start();
        waitingThread.threadJoin();

        // The user clicks anything - the problem fixed in other thread is gone
        viewWaitWithProblem(RODO_DENIED).perform(click());
        viewWithProblem(PERMISSIONS_ANY_OFF).check(doesNotExist());
        viewWaitWithTextId(R.string.dialog_button_cancel).perform(click());
    }


    // ============================================================================================
    private void tapFixProblem(EProblem problem) {
        viewWaitWithProblem(problem).perform(click());
        verify(problemFixerSpy, times(1)).fix(eq(problem));
        viewWithProblem(problem).check(doesNotExist());
    }

    private boolean appIsShowing;

    private void showDialogOnTime(long timestampMs, @NotNull Runnable dialogRun, @NotNull String dialogName) {
        if (timestampMs <= System.currentTimeMillis())
            throw new RuntimeException("Too short time for showing: " + dialogName);

        // interval as small as possible for all threads to fire their dialogs as close as possible
        WaitingThread waitingThread = new WaitingThread(timestampMs, 0.01) {
            public boolean task() {
                return appIsShowing;
            }
        };
        waitingThread.setRunAtTheEnd(dialogRun);
        waitingThread.start();
    }

    private boolean checkDialogShowing(DialogTextIds... dialogTextIds) {
        boolean first = true;
        for (DialogTextIds dialog : dialogTextIds)
            try {
                // on purpose I am not using prepared methods but raw Espresso - to make it
                // throw on view not found
                onView(withText(dialog.textId)).check(isShowing());
                onView(withText(dialog.buttonId)).perform(click());

                // if we got past this line then the dialog is showing;
                return true;

            } catch (Exception e) {
                // dialog is not showing, try next one
            }

        return false;
    }

    @AllArgsConstructor
    private static class DialogTextIds {
        final int textId;
        final int buttonId;
    }
}
