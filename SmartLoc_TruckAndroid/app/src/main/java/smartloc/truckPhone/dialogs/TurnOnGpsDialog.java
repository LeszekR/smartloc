package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.provider.Settings;
import android.support.annotation.NonNull;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.Util;

public class TurnOnGpsDialog {
    public static AlertDialog newInstance(@NonNull final Activity activity) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(activity);
        dialog.setTitle(Util.translate(R.string.turn_on_gps_title));
        dialog.setMessage(Util.translate(R.string.turn_on_gps));

        dialog.setPositiveButton(Util.translate(R.string.turn_on_gps_yes), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                activity.startActivity(intent);
            }
        });

        dialog.setNegativeButton(Util.translate(R.string.turn_on_gps_no), new DialogInterface.OnClickListener() {
            public void onClick(@NonNull DialogInterface dialog, int id) {
                dialog.cancel();
            }
        });

        return dialog.create();
    }
}
