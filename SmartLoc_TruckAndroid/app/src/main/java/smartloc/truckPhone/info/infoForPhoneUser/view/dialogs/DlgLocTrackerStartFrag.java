package smartloc.truckPhone.info.infoForPhoneUser.view.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.NumberPicker;

import java.util.Objects;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import smartloc.truckPhone.R;
import smartloc.truckPhone.features.tracking.controller.LocActivator;
import smartloc.truckPhone.features.tracking.controller.TrackingAutoActivator;
import smartloc.truckPhone.info.infoForServer.EEventReport;
import smartloc.truckPhone.info.infoForServer.EventReport;
import smartloc.truckPhone.main.controller.main.Main;



// =================================================================================================
public class DlgLocTrackerStartFrag extends DialogFragment {

    public static final String LOG_TAG = "TIME_DIALOG";
    public static int MINUTES = -1;
    public static int HOURS = -1;

    private NumberPicker hoursPicker;
    private NumberPicker minutesPicker;
    private Button cancelButton;
    private Button okButton;

    private Activity activity;

    @Inject protected EventReport eventReport;
    @Inject protected LocActivator locActivator;
    @Inject protected TrackingAutoActivator trackingAutoActivator;



    // =============================================================================================
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        ((Main) Objects.requireNonNull(getActivity())
                .getApplicationContext())
                .appGraph
                .inject(this);
    }


    // ---------------------------------------------------------------------------------------------
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        View view = inflater.inflate(R.layout.dialog_turn_on_tracking_time, container, false);

        hoursPicker = view.findViewById(R.id.hours);
        minutesPicker = view.findViewById(R.id.minutes);
        cancelButton = view.findViewById(R.id.cancel);
        okButton = view.findViewById(R.id.ok);

        hoursPicker.setMinValue(0);
        hoursPicker.setMaxValue(99);

        minutesPicker.setMinValue(0);
        minutesPicker.setMaxValue(59);

        hoursPicker.setOnValueChangedListener((picker, oldVal, newVal) -> HOURS = newVal);

        minutesPicker.setOnValueChangedListener((picker, oldVal, newVal) -> MINUTES = newVal);

        cancelButton.setOnClickListener(v -> getDialog().dismiss());

        okButton.setOnClickListener(v -> {

            HOURS = -1;
            MINUTES = -1;

            trackingAutoActivator.disable();

            eventReport.sendEventPosition(EEventReport.TRACKING_ON);

            locActivator.disableTracking();

            int hours = hoursPicker.getValue();
            int minutes = minutesPicker.getValue();

            trackingAutoActivator.activateAfter(hours, minutes);

//            ((ActvMain)activity).updateTrackingButton();
            getDialog().dismiss();
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // TODO restore variables state
        if (HOURS != -1) {
            hoursPicker.setValue(HOURS);
        }

        if (MINUTES != -1) {
            minutesPicker.setValue(MINUTES);
        }
    }

    @Override
    public void onDestroyView() {
        Dialog dialog = getDialog();

        if (dialog != null && getRetainInstance()) {
            dialog.setDismissMessage(null);
        }

        super.onDestroyView();
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }
}
