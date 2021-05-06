package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_LocTrackerStop extends DialogFragBaseLocTracker {

    public DialogFrag_LocTrackerStop() {
        super();
        layoutId = R.layout.dialog_tracking_stop;
    }


//    public DialogFrag_LocTrackerStop(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs,
//            @NotNull EventReport eventReport,
//            @NotNull LocActivator locActivator) {
//
//        super(main, appState, dialogs, locActivator,
//                R.layout.dialog_tracking_stop);
//    }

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
        // TODO refactor stop-tracking - old methods, all need corrections
        int days = daysPicker.getValue();
        int hours = hoursPicker.getValue();
        int minutes = minutesPicker.getValue();

        locActivator.disableTracking();
        locActivator.activateAfter(days, hours, minutes);

        hoursPicker.setValue(0);
        minutesPicker.setValue(0);
    }
}