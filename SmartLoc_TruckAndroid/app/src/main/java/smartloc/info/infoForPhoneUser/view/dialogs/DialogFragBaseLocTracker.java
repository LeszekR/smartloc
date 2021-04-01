package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;
import android.widget.NumberPicker;

import org.jetbrains.annotations.NotNull;

import smartloc.features.tracking.controller.LocActivator;
import smartloc.features.tracking.controller.TrackingAutoActivator;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

public abstract class DialogFragBaseLocTracker extends DialogFragBase {

    /**
     * Do NOT pass a new <tt>DialogParams.DialogParamsBuilder</tt> here - it will be passed
     * automatically with ready <tt>layoutId</tt>.
     * <br><br>You MUST set message on the <tt>builder</tt> - base class leaves it empty.
     */
    abstract protected DialogParams finishDialogParams(DialogParams.DialogParamsBuilder builder);

    protected NumberPicker daysPicker;
    protected NumberPicker hoursPicker;
    protected NumberPicker minutesPicker;

    protected final EventReport eventReport;
    protected final LocActivator locActivator;
    protected final TrackingAutoActivator trackingAutoActivator;

    private final String BUNDLE_DAYS_ID = "DIALOG_FRAG_LOCTRACKER_DAYS";
    private final String BUNDLE_HOURS_ID = "DIALOG_FRAG_LOCTRACKER_HOURS";
    private final String BUNDLE_MINUTES_ID = "DIALOG_FRAG_LOCTRACKER_MINUTES";
    private final int layoutId;


    public DialogFragBaseLocTracker(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull EventReport eventReport,
            @NotNull LocActivator locActivator,
            @NotNull TrackingAutoActivator trackingAutoActivator,
            int layoutId) {

        super(main, appState, dialogs);
        this.eventReport = eventReport;
        this.locActivator = locActivator;
        this.trackingAutoActivator = trackingAutoActivator;
        this.layoutId = layoutId;
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putInt(BUNDLE_DAYS_ID, daysPicker.getValue());
        outState.putInt(BUNDLE_HOURS_ID, hoursPicker.getValue());
        outState.putInt(BUNDLE_MINUTES_ID, minutesPicker.getValue());
    }

    @NotNull
    final protected DialogParams makeDialogParams() {
        // Message is left empty on purpose - it must be filled by implementations
        // => see docs for: finishDialogParams(builder)
        return finishDialogParams(
                DialogParams.builder(
                        layoutId,
                        ""));
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        daysPicker = view.findViewById(R.id.dialog_tracking_spinner_days);
        daysPicker.setMinValue(0);
        daysPicker.setMaxValue(7);

        hoursPicker = view.findViewById(R.id.dialog_tracking_spinner_hours);
        hoursPicker.setMinValue(0);
        hoursPicker.setMaxValue(23);

        minutesPicker = view.findViewById(R.id.dialog_tracking_spinner_minutes);
        minutesPicker.setMinValue(0);
        minutesPicker.setMaxValue(59);

        // TODO is it working at all?
        if (savedInstanceState != null) {
            daysPicker.setValue(savedInstanceState.getInt(BUNDLE_DAYS_ID));
            hoursPicker.setValue(savedInstanceState.getInt(BUNDLE_HOURS_ID));
            minutesPicker.setValue(savedInstanceState.getInt(BUNDLE_MINUTES_ID));
        }
    }


    private void dlgLocTrackerStart() {
        // LOC TRACKER START
        // ::PICK_spinner_LOCSTSART_dlgLocTrackerStart () {
        //     … set time of restart;
        // BUT_Start_now_dlgLocTrackerStart () {
        //     MAIN_SERVICE.mainEnableTracking;
        //     THIS.dismissDialog;
        // BUT_Start_later_dlgLocTrackerStart () {
        //     MAIN_SERVICE.mainSetTrackingDelay (THIS.spinner.value);
        //     THIS.dismissDialog;
        // BUT_Cancel_dlgLocTrackerStart () {
        //     THIS.dismissDialog;


        // LOC TRACKER STOP
        // ::PICK_spinner_LOCEND_dlgLocTrackerStop () {
        //     … set time of restart;
        // BUT_Stop_until_dlgLocTrackerStop () {
        //     MAIN_SERVICE.mainDisableTracking;
        //     MAIN_SERVICE.mainSetTrackingDelay (THIS.spinner.value);
        //     THIS.dismissDialog;
        // BUT_Cancel_dlgLocTrackerStop () {
        //     THIS.dismissDialog;
    }
}