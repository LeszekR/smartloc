package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.InputType;
import android.widget.EditText;

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.persistentData.PersistentData;


//==================================================================================================
public class PhoneNumberDialog {


    // PUBLIC
    //==============================================================================================
    public static AlertDialog newInstance(Activity activity) {

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);


        builder.setMessage(R.string.phone_number_dialog_message)
                .setTitle(R.string.phone_number_dialog_title)
                .setCancelable(false)
                .setView(input);


        builder.setPositiveButton(R.string.dialog_ok, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                String phoneNumber = input.getText().toString();
                if (phoneNumber.isEmpty()) {
                    return;
                }

                // TODO: validate phone number

                PersistentData data = Main.getInstance().getPersistentData();
                data.setPhoneNumber(phoneNumber);
            }
        });


        final AlertDialog dialog = builder.create();

        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                if (Util.getPhoneNumber() == null) {
                    dialog.show();
                }
            }
        });

        return dialog;
    }
}
