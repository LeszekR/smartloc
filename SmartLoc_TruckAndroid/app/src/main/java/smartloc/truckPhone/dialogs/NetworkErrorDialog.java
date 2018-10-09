package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import java.net.HttpURLConnection;

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public class NetworkErrorDialog {


    // PUBLIC
    //==============================================================================================
    public static AlertDialog newInstance(Activity activity, int statusCode, @Nullable String response) {

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        if (statusCode == HttpURLConnection.HTTP_BAD_REQUEST) {
            if (response != null)
                builder.setMessage(response);

            builder.setTitle(Util.translate(R.string.authentication_error_title));
        }
        else if (statusCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
            String message = Util.translate(R.string.authentication_error_message);
            if (Main.getInstance().getPersistentData().hasEverHadPassword())
                message += " " + Util.translate(R.string.contact_office);

            builder.setMessage(message)
                   .setTitle(Util.translate(R.string.authentication_error_title));
        }
        else {
            String message = Util.translate(R.string.default_network_error_message);
            if (response != null)
                message += "\n\n" + response;

            builder.setMessage(message)
                   .setTitle(Util.translate(R.string.default_network_error_title));
        }

        builder.setNeutralButton(R.string.dialog_ok, new DialogInterface.OnClickListener() {
            public void onClick(@NonNull DialogInterface dialog, int id) {
                dialog.cancel();
            }
        });

        return builder.create();
    }
}
