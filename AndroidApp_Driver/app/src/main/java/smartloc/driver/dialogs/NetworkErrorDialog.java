package smartloc.driver.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.Util;

public class NetworkErrorDialog {
    public static AlertDialog newInstance(Activity activity, int statusCode, String response) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        if (statusCode == 400) {
            builder.setMessage(response)
                    .setTitle(Util.translate(R.string.authentication_error_title));
        } else if (statusCode == 401) {
            Main.getInstance().getPersistentData().setPassword(null);

            String message = Util.translate(R.string.authentication_error_message);
            if (Main.getInstance().getPersistentData().hasEverHadPassword())
                message += " " + Util.translate(R.string.contact_office);

            builder.setMessage(message)
                    .setTitle(Util.translate(R.string.authentication_error_title));
        } else {
            builder.setMessage(Util.translate(R.string.default_network_error_message) + "\n\n" + response)
                    .setTitle(Util.translate(R.string.default_network_error_title));
        }


        builder.setNeutralButton(R.string.dialog_ok, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {

            }
        });


        AlertDialog dialog = builder.create();

        return dialog;
    }
}
