package smartloc.truckPhone.features.messages.controller;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.truckPhone.R;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.orders.controller.OrderUtility;
import smartloc.truckPhone.utils.Util;

//==================================================================================================
public class TextMessageUIUtility {


    private OrderUtility orderUtility;

    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public TextMessageUIUtility(@NonNull OrderUtility orderUtility) {
        this.orderUtility = orderUtility;
    }

    //----------------------------------------------------------------------------------------------
    public void tryStartTextMessagesActivity(@NonNull Activity activity) {
        if( !orderUtility.currentOrderReadOrNoCurrentOrder() ) {
            Toast.makeText(activity, Util.translate(R.string.cant_open_messages_because_order_not_read), Toast.LENGTH_SHORT).show();
            return;
        }
        activity.startActivity(new Intent(activity, ActvMessages.class));
    }
}
