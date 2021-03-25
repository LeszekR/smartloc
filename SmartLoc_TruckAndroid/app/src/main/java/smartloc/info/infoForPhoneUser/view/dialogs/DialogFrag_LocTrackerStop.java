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

public class DialogFrag_LocTrackerStop extends DialogFrag_LocTracker {

    public DialogFrag_LocTrackerStop(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull EventReport eventReport,
            @NotNull LocActivator locActivator,
            @NotNull TrackingAutoActivator trackingAutoActivator) {

        super(main, appState, dialogs, eventReport,locActivator, trackingAutoActivator);
    }

    @Override
    final protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        super.prepViewCustom(view,savedInstanceState);
        ((TextView)view.findViewById(R.id.dialog_textview_tracking_toggle_now))
                .setText(R.string.dialog_tracking_string_stop_now);
        ((TextView)view.findViewById(R.id.dialog_textview_tracking_toggle_later))
                .setText(R.string.dialog_tracking_string_stop_later);
    }

    @Override
    protected DialogParams finishDialogParams(DialogParams.DialogParamsBuilder builder) {
        return builder
                .message(getString(R.string.dialog_tracking_off_message))
                .buttonYes(addButton(
                        getString(R.string.dialog_tracking_button_stop_now),
                        v -> butStopNowOnClick()))
                .buttonNo(addButton(
                        getString(R.string.dialog_tracking_button_stop_delayed),
                        v -> butStopLaterOnClick()))
                .buttonCancel(addButton(
                        getString(R.string.button_cancel),
                        null))
                .build();
    }

    protected void butStopNowOnClick() {
        // TODO refactor stop-tracking - old methods, all need corrections
        int hours = hoursPicker.getValue();
        int minutes = minutesPicker.getValue();

        locActivator.disableTracking();
        trackingAutoActivator.activateAfter(hours, minutes);
        eventReport.sendEventPosition(EEventReport.TRACKING_OFF);

        hoursPicker.setValue(0);
        minutesPicker.setValue(0);
    }

    private void butStopLaterOnClick() {
        int hours = hoursPicker.getValue();
        int minutes = minutesPicker.getValue();

        trackingAutoActivator.deactivateAfter(hours, minutes);

        hoursPicker.setValue(0);
        minutesPicker.setValue(0);
    }
}