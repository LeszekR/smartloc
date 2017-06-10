package smartloc.driver.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;

import smartloc.driver.R;

public class TurnOnTrackingTimeDialog {
    public static Dialog newInstance(Activity activity) {
        final Dialog dialog = new Dialog(activity);

        dialog.setContentView(R.layout.dialog_turn_on_tracking_time);
        dialog.setCancelable(false);

        Button cancel = (Button)dialog.findViewById(R.id.cancel);
        Button ok = (Button)dialog.findViewById(R.id.ok);

        final NumberPicker hoursPicker = (NumberPicker)dialog.findViewById(R.id.hours);
        final NumberPicker minutesPicker = (NumberPicker)dialog.findViewById(R.id.minutes);

        hoursPicker.setMinValue(0);
        hoursPicker.setMaxValue(99);
        minutesPicker.setMinValue(0);
        minutesPicker.setMaxValue(59);
        hoursPicker.setValue(1);

        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                dialog.cancel();
            }
        });

        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                int hours = hoursPicker.getValue();
                int minutes = minutesPicker.getValue();

                //TODO

                dialog.cancel();
            }
        });

        return dialog;
    }
}
