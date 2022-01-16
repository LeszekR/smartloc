package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import smartloc.truckphone.R;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_LocTrackerStop extends DialogFragBaseLocTracker {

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
                        null))
                .build();
    }

    protected void butStopTrackingOnClick() {
        // TODO 9: refactor stop-tracking - old methods, all need corrections
        int days = daysPicker.getValue();
        int hours = hoursPicker.getValue();
        int minutes = minutesPicker.getValue();

        locActivator.activateAfter(days, hours, minutes);
        locActivator.disableTracking(true);

        hoursPicker.setValue(0);
        minutesPicker.setValue(0);
    }
}