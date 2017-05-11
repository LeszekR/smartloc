package smartloc.driver.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;

import smartloc.driver.R;
import smartloc.driver.Util;

public class NetworkErrorDialog {
    public static AlertDialog newInstance(Activity activity, int statusCode, String response) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        if (statusCode == 401) {
            builder.setMessage(Util.translate(R.string.authentication_error_message) + "\n\n" + response)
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
