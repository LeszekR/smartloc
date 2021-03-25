package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import org.jetbrains.annotations.NotNull;

import smartloc.features.tracking.controller.LocActivator;
import smartloc.features.tracking.controller.TrackingAutoActivator;
import smartloc.info.infoForServer.EEventReport;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_LocTrackerStart extends DialogFrag_LocTracker {

    public DialogFrag_LocTrackerStart(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull EventReport eventReport,
            @NotNull LocActivator locActivator,
            @NotNull TrackingAutoActivator trackingAutoActivator) {

        super(main, appState, dialogs, eventReport,locActivator, trackingAutoActivator);
    }

    @Override
    protected DialogParams finishDialogParams(DialogParams.DialogParamsBuilder builder) {
        return builder
                .message(getString(R.string.dialog_tracking_on_message))
                .buttonYes(addButton(
                        getString(R.string.dialog_tracking_button_start_now),
                        v -> butStartNowOnClick()))
                .buttonNo(addButton(
                        getString(R.string.dialog_tracking_button_start_delayed),
                        v -> butStartLaterOnClick()))
                .buttonCancel(addButton(
                        getString(R.string.button_cancel),
                        null))
                .build();
    }

    @Override
    final protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        super.prepViewCustom(view,savedInstanceState);
        ((TextView)view.findViewById(R.id.dialog_textview_tracking_toggle_now))
                .setText(R.string.dialog_tracking_string_start_now);
        ((TextView)view.findViewById(R.id.dialog_textview_tracking_toggle_later))
                .setText(R.string.dialog_tracking_string_start_later);
    }

    private void butStartNowOnClick() {
        trackingAutoActivator.disable();
        // TODO make sure passing null here is in line with app docs
        locActivator.enableTracking(null);
        // TODO make sure the event should not be sent by LocActivator
        eventReport.sendEventPosition(EEventReport.TRACKING_ON);
    }

    private void butStartLaterOnClick() {
        int hours = hoursPicker.getValue();
        int minutes = minutesPicker.getValue();

        trackingAutoActivator.activateAfter(hours, minutes);

        hoursPicker.setValue(0);
        minutesPicker.setValue(0);
    }
}