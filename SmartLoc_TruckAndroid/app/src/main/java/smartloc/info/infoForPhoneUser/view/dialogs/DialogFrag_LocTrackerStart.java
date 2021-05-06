package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_LocTrackerStart extends DialogFragBaseLocTracker {


    public DialogFrag_LocTrackerStart() {
        super();
        layoutId = R.layout.dialog_tracking_start;
        locActivator = main.appGraph.locActivator();
    }

    //    public DialogFrag_LocTrackerStart(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs,
//            @NotNull LocActivator locActivator) {
//
//        super(main, appState, dialogs, locActivator,
//                R.layout.dialog_tracking_start);
//    }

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
        locActivator.disableAutoActivation();
        // TODO make sure passing null here is in line with app docs
        locActivator.enableTracking(null);
        // TODO make sure the event should not be sent by LocActivator
//        eventReport.sendEventPosition(EEventReport.TRACKING_ON);
    }

    private void butStartLaterOnClick() {
        int days = daysPicker.getValue();
        int hours = hoursPicker.getValue();
        int minutes = minutesPicker.getValue();

        locActivator.activateAfter(days, hours, minutes);

        daysPicker.setValue(0);
        hoursPicker.setValue(0);
        minutesPicker.setValue(0);
    }
}