package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.support.annotation.NonNull;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Permissions;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public class AskPermissionsDialog {


    //Constants
    private static final String LOG_TAG = "AskPermissions_DIALOG";


    // NEW INSTANCE
    //==============================================================================================
    /*public static AlertDialog newInstance(@NonNull final Activity activity) {

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        builder.setTitle(Util.translate(R.string.ask_permissions));
        builder.setMessage(Util.translate(R.string.smartloc_needs_permissions));

        builder.setNegativeButton(
                R.string.button_exit,
                new DialogInterface.OnClickListener() {
                    public void onClick(@NonNull DialogInterface dialog, int id) {
                        dialog.cancel();
                        MyLog.i(LOG_TAG, "Required permissions not granted. Stopping everything.");
                        Util.exit();
                    }
                });

        builder.setPositiveButton(
                R.string.button_ok,
                new DialogInterface.OnClickListener() {
                    public void onClick(@NonNull DialogInterface dialog, int id) {
                        dialog.cancel();
                        Permissions.checkPermissions(activity);
                    }
                });

        return builder.create();
    }*/
}
