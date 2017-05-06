package smartloc.driver.dialogs;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.support.v4.app.DialogFragment;

import smartloc.driver.R;
import smartloc.driver.Util;

public class NetworkErrorDialog extends DialogFragment {
    public static NetworkErrorDialog newInstance(int statusCode, String response){
        NetworkErrorDialog networkErrorDialog = new NetworkErrorDialog();

        Bundle args = new Bundle();
        args.putInt("statusCode", statusCode);
        args.putString("response", response);
        networkErrorDialog.setArguments(args);

        return networkErrorDialog;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        int statusCode = getArguments().getInt("statusCode");
        String response = getArguments().getString("response");

        if (statusCode == 401){
            builder.setMessage(Util.translate(R.string.authentication_error_contents) + "\n\n" + response)
                    .setTitle(Util.translate(R.string.authentication_error_title));
        }
        else {
            builder.setMessage(Util.translate(R.string.default_network_error_contents) + "\n\n" + response)
                    .setTitle(Util.translate(R.string.default_network_error_title));
        }


        builder.setNeutralButton(R.string.dialog_ok, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        NetworkErrorDialog.this.getDialog().cancel();
                    }
                });


        AlertDialog dialog = builder.create();

        return dialog;
    }
}
