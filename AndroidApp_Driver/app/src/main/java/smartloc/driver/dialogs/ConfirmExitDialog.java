package smartloc.driver.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;

import smartloc.driver.R;
import smartloc.driver.utils.Util;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


public class ConfirmExitDialog {
    public static AlertDialog newInstance(Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        builder.setTitle(Util.translate(R.string.dialog_really_quit_title));
        builder.setMessage(Util.translate(R.string.dialog_really_quit));

        builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                dialog.cancel();
            }
        });

        builder.setPositiveButton(R.string.button_exit, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                LocationReadSave_receiver.saveCurrentLocation(); // TODO: this should be a special message, and it really shouldn't happen right before Util.exit()
                Util.exit();
            }
        });

        return builder.create();
    }
}
