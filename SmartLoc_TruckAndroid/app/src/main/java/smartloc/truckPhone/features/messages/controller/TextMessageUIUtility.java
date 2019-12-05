package smartloc.truckPhone.features.messages.controller;

import android.app.Activity;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.widget.Toast;

import smartloc.truckPhone.R;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.features.orders.controller.OrderUtility;

//==================================================================================================
public class TextMessageUIUtility {

    //----------------------------------------------------------------------------------------------
    public static void tryStartTextMessagesActivity(@NonNull Activity activity) {
        if( !OrderUtility.currentOrderReadOrNoCurrentOrder() ) {
            Toast.makeText(activity, Util.translate(R.string.cant_open_messages_because_order_not_read), Toast.LENGTH_SHORT).show();
            return;
        }
        activity.startActivity(new Intent(activity, ActvMessages.class));
    }
}
