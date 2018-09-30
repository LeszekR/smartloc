package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.support.annotation.NonNull;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.Util;

public class ReadOrderBeforeCopyingCoordinatesDialog {
    public static AlertDialog newInstance(Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        builder.setTitle(Util.translate(R.string.dialog_read_order_before_copying_coordinates_title));
        builder.setMessage(Util.translate(R.string.dialog_read_order_before_copying_coordinates));

        builder.setNeutralButton(R.string.dialog_ok, new DialogInterface.OnClickListener() {
            public void onClick(@NonNull DialogInterface dialog, int id) {
                dialog.cancel();
            }
        });

        return builder.create();
    }
}
