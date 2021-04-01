package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import smartloc.features.tracking.controller.LocActivator;
import smartloc.features.tracking.controller.TrackingAutoActivator;
import smartloc.info.infoForServer.EEventReport;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_LocTrackerStop extends DialogFragBaseLocTracker {

    public DialogFrag_LocTrackerStop(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull EventReport eventReport,
            @NotNull LocActivator locActivator,
            @NotNull TrackingAutoActivator trackingAutoActivator) {

        super(main, appState, dialogs, eventReport,locActivator, trackingAutoActivator,
                R.layout.dialog_tracking_stop);
    }

    @Override
    public boolean dismissWaitingBrothers() {
        return true;
    }

    @Override
    protected DialogParams finishDialogParams(DialogParams.DialogParamsBuilder builder) {
        return builder
                .message(getString(R.string.dialog_tracking_off_message))
                .buttonYes(addButton(
                        getString(R.string.dialog_tracking_button_stop),
                        v -> butStopTrackingOnClick()))
                .buttonCancel(addButton(
                        getString(R.string.dialog_tracking_button_cancel),
                        null))
                .build();
    }

    protected void butStopTrackingOnClick() {
        // TODO refactor stop-tracking - old methods, all need corrections
        int days = daysPicker.getValue();
        int hours = hoursPicker.getValue();
        int minutes = minutesPicker.getValue();

        locActivator.disableTracking();
        trackingAutoActivator.activateAfter(days, hours, minutes);
        eventReport.sendEventPosition(EEventReport.TRACKING_OFF);

        hoursPicker.setValue(0);
        minutesPicker.setValue(0);
    }
}