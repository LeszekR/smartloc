package smartloc.truckPhone.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.NumberPicker;

import smartloc.truckPhone.R;

public class TrackingTimeDialogFragment extends DialogFragment {

    public static final String LOG_TAG = "TIME_DIALOG";

    private NumberPicker hoursPicker;
    private NumberPicker minutesPicker;
    private Button cancelButton;
    private Button okButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        View view = inflater.inflate(R.layout.dialog_turn_on_tracking_time, container, false);

        hoursPicker = view.findViewById(R.id.hours);
        minutesPicker = view.findViewById(R.id.minutes);
        cancelButton = view.findViewById(R.id.cancel);
        okButton = view.findViewById(R.id.ok);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // TODO restore variables state
    }

    @Override
    public void onDestroyView() {
        Dialog dialog = getDialog();

        if (dialog != null && getRetainInstance()) {
            dialog.setDismissMessage(null);
        }

        super.onDestroyView();
    }
}
