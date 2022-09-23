package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import smartloc.truckphone.R;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_LocTrackerStart extends DialogFragBaseLocTracker {

    public DialogFrag_LocTrackerStart() {
        super();
        layoutId = R.layout.dialog_tracking_start;
    }

    @Override
    public boolean dropWaitingBrothers() {
        return true;
    }

    @Override
    public String brothersId() {
        return brothersId_LocTrackerStart();
    }

    /**
     * Static for Dialogs to create dialogId while scheduling the dialog in dialogQueue
     */
    @NotNull
    public static String brothersId_LocTrackerStart() {
        return makeBrothersId(DialogFrag_LocTrackerStart.class);
    }

    @Override
    protected DialogParams finishDialogParams(DialogParams.DialogParamsBuilder builder) {
        return builder
                .message("")   // exception fro the rule: here we do not need message - buttons say everything
                .buttonYes(addButton(
                        getString(R.string.dialog_tracking_start_button_start_now),
                        v -> butStartNowOnClick()))
                .buttonNo(addButton(
                        getString(R.string.dialog_tracking_start_button_start_delayed),
                        v -> butStartLaterOnClick()))
                .buttonCancel(addButton(
                        getString(R.string.dialog_button_cancel),
                        null))
                .build();
    }

    private void butStartNowOnClick() {
        MyLog.d(TAG, "=====> butStartNowOnClick()");

        locActivator.disableAutoActivation();
        locActivator.enableTracking(appState.checkForLocatingLater());

        // Dialog will only show if at the time it should show on the screen it gets any problems
        // from AppState. If no problems are found the dialog will not show. We cannot determine
        // here whether it should show since dialogs are shown asynchronously, what means that
        // by the time the dialog prepares to show tracking problems may have changed.
        //
        // Info will only show askFixLocation dialog if this dialog is NOT shown from reminders
        info.askGpsAndProblemsFix(
                R.string.dialog_enable_tracking_startNow_butHasOtherProblems,
                R.string.dialog_enable_tracking_now_fixed,
                DIALOG_IF_HAS_PROBLEMS);
//                shouldAskFixLocatingProblems(DIALOG_IF_HAS_PROBLEMS));
    }

    private void butStartLaterOnClick() {
        MyLog.d(TAG, "=====> butStartLaterOnClick()");

        int days = daysPicker.getValue();
        int hours = hoursPicker.getValue();
        int minutes = minutesPicker.getValue();

        locActivator.setEnableTrackingAfter(days, hours, minutes);

        daysPicker.setValue(0);
        hoursPicker.setValue(0);
        minutesPicker.setValue(0);

        // Dialog will only show if at the time it should show on the screen it gets any problems
        // from AppState. If no problems are found the dialog will not show. We cannot determine
        // here whether it should show since dialogs are shown asynchronously, what means that
        // by the time the dialog prepares to show tracking problems may have changed.
        //
        // Info will only show askFixLocation dialog if this dialog is NOT shown from reminders
        info.askFixTrackingLocating(
//        info.updateUiAll(
                R.string.dialog_enable_tracking_enableLater,
                R.string.dialog_enable_tracking_later_fixed,
                appState.checkAllRequirements(),
                DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF);
//                shouldAskFixLocatingProblems(DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF));
    }

//    private EShowAskTracking shouldAskFixLocatingProblems(@NotNull EShowAskTracking eShowAskTracking) {
//        return info.isCalledFromReminders() ? DIALOG_NEVER : eShowAskTracking;
//    }
//
//    private void butStartCancelOnClick() {
//        // Dialog will only show if at the time it should show on the screen it gets any problems
//        // from AppState. If no problems are found the dialog will not show. We cannot determine
//        // here whether it should show since dialogs are shown asynchronously, what means that
//        // by the time the dialog prepares to show tracking problems may have changed.
//        info.askGpsAndProblemsFix(
//                R.string.dialog_enable_tracking_startNow_butHasOtherProblems,
//                R.string.dialog_enable_tracking_now_fixed,
//                DIALOG_NEVER);
//    }
}