package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;

import smartloc.truckPhone.activities.MainActivity;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.tracking.LocationReadSave;
import smartloc.truckPhone.tracking.TrackingAutoActivator;
import smartloc.truckPhone.tracking.TrackingOnOff;


//==================================================================================================
public class TurnOnTrackingTimeDialog {


    // PUBLIC
    //==============================================================================================
    @NonNull
    public static Dialog newInstance(@NonNull Activity activity) {

        // show tracking-off dialog_window
        final Dialog dialog = new Dialog(activity);

        dialog.setContentView(R.layout.dialog_turn_on_tracking_time);
        Button butCancel = dialog.findViewById(R.id.cancel);
        Button butOk = dialog.findViewById(R.id.ok);

        final NumberPicker hoursPicker = dialog.findViewById(R.id.hours);
        final NumberPicker minutesPicker = dialog.findViewById(R.id.minutes);

        hoursPicker.setMinValue(0);
        hoursPicker.setMaxValue(99);
        minutesPicker.setMinValue(0);
        minutesPicker.setMaxValue(59);


        // cancel callback
        // ...............................................................................
        butCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                dialog.cancel();
            }
        });


        // ok callback
        // ...............................................................................
        butOk.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {

                final TrackingAutoActivator trackingAutoActivator = Main.getInstance().getTrackingAutoActivator();

                // first, disable tracking auto activator if it's active, so it doesn't
                // enable tracking while the user is setting time
                trackingAutoActivator.disable();

                // TODO: saving last position before switching off should be a special message to the server
                // send current position while we still can,
                LocationReadSave.saveCurrentLocation();

                // switch off tracking
                // (only after saving current location, otherwise it can't be accessed in LocationReadSave.getLocation())
                TrackingOnOff.disableTrackingInPersistent();

                // set time after which tracking will be automatically activated
                int hours = hoursPicker.getValue();
                int minutes = minutesPicker.getValue();
                trackingAutoActivator.activateAfter(hours, minutes);

                // set tracking state_list_button_main
                ((MainActivity) activity).updateTrackingButton();

                dialog.cancel();
            }
        });

        return dialog;
    }
}
