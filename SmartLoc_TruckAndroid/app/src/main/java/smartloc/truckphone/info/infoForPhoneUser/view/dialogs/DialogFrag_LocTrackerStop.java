package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import smartloc.truckphone.R;

import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_LocTrackerStop extends DialogFragBaseLocTracker {

    // TODO 1: remove button "start now" from dialog "tracking stop" - now it shows just like in "tracking start"

    public DialogFrag_LocTrackerStop() {
        super();
        layoutId = R.layout.dialog_tracking_stop;
    }

    @Override
    public boolean dropWaitingBrothers() {
        return true;
    }

    @Override
    public String brothersId() {
        return brothersId_LocTrackerStop();
    }

    /**
     * Static for Dialogs to create dialogId while scheduling the dialog in dialogQueue
     */
    @NotNull
    public static String brothersId_LocTrackerStop() {
        return makeBrothersId(DialogFrag_LocTrackerStop.class);
    }

    @Override
    protected DialogParams finishDialogParams(DialogParams.DialogParamsBuilder builder) {
        return builder
                .message(getString(R.string.dialog_tracking_stop_message))
                .buttonYes(addButton(
                        getString(R.string.dialog_tracking_stop_button_stop),
                        v -> butStopTrackingOnClick()))
                .buttonCancel(addButton(
                        getString(R.string.dialog_tracking_stop_button_dont_stop),
                        v -> butCancelOnClick()))
                .build();
    }

    protected void butStopTrackingOnClick() {
        int days = daysPicker.getValue();
        int hours = hoursPicker.getValue();
        int minutes = minutesPicker.getValue();

        locActivator.setEnableTrackingAfter(days, hours, minutes);
        locActivator.disableTracking();

        hoursPicker.setValue(0);
        minutesPicker.setValue(0);

        // Dialog will only show if at the time it should show on the screen it gets any problems
        // from AppState. If no problems are found the dialog will not show. We cannot determine
        // here whether it should show since dialogs are shown asynchronously, what means that
        // by the time the dialog prepares to show tracking problems may all have been fixed.
        info.askFixTrackingLocating(
                R.string.dialog_enable_tracking_enableLater,
                R.string.dialog_enable_tracking_later_fixed,
                appState.checkAllRequirements(),
                DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF,
                false);
    }

    protected void butCancelOnClick() {
        if (!appState.isLocatingAvailableCheck())
            info.askGpsAndProblemsFix(
                    R.string.dialog_enable_tracking_startNow_butHasOtherProblems,
                    R.string.dialog_enable_tracking_now_fixed,
                    DIALOG_IF_HAS_PROBLEMS,
                    true, false);
        else if (!appState.isGpsOn())
            info.askGpsAndProblemsFix(
                    R.string.dialog_enable_tracking_onNow_butSwitchToGps,
                    R.string.dialog_enable_tracking_now_fixed,
                    DIALOG_IF_HAS_PROBLEMS,
                    true, false);
    }
}