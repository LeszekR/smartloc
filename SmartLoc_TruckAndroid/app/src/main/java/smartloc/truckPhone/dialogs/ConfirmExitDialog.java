package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.support.annotation.NonNull;

import smartloc.truckPhone.R;
import smartloc.truckPhone.tracking.LocationReadSave;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public class ConfirmExitDialog {


    // NEW INSTANCE
    //==============================================================================================
    public static AlertDialog newInstance(Activity activity) {

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        builder.setTitle(Util.translate(R.string.dialog_really_quit_title));
        builder.setMessage(Util.translate(R.string.dialog_really_quit));

        builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
            public void onClick(@NonNull DialogInterface dialog, int id) {
                dialog.cancel();
            }
        });

        builder.setPositiveButton(R.string.button_exit, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                // TODO: this should be a special message, and it really shouldn't happen right before Util.exit()
                LocationReadSave.saveCurrentLocation();
                Util.exit();
            }
        });

        return builder.create();
    }
}
