package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.tracking.TrackingAutoActivator;


//==================================================================================================
public class TurnOnTrackingTimeDialog {


    // PUBLIC
    //==============================================================================================
    @NonNull
    public static Dialog newInstance(@NonNull Activity activity) {

        // first, disable tracking auto activator if it's active, so it doesn't
        // enable tracking while the user is choosing time
        final TrackingAutoActivator trackingAutoActivator = Main.getInstance().getTrackingAutoActivator();
        trackingAutoActivator.disable();

        final Dialog dialog = new Dialog(activity);

        dialog.setContentView(R.layout.dialog_turn_on_tracking_time);
        dialog.setCancelable(false);

        Button cancel = dialog.findViewById(R.id.cancel);
        Button ok = dialog.findViewById(R.id.ok);

        final NumberPicker hoursPicker = dialog.findViewById(R.id.hours);
        final NumberPicker minutesPicker = dialog.findViewById(R.id.minutes);

        hoursPicker.setMinValue(0);
        hoursPicker.setMaxValue(99);
        minutesPicker.setMinValue(0);
        minutesPicker.setMaxValue(59);

        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                dialog.cancel();
            }
        });

        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                int hours = hoursPicker.getValue();
                int minutes = minutesPicker.getValue();

                if( hours != 0 || minutes != 0 )
                    trackingAutoActivator.activateAfter(hours, minutes);

                dialog.cancel();
            }
        });

        return dialog;
    }
}
