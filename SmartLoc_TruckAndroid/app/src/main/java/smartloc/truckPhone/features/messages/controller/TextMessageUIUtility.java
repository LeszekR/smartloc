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
    private Util util;

    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public TextMessageUIUtility(
            @NonNull OrderUtility orderUtility,
            @NonNull Util util) {

        this.orderUtility = orderUtility;
        this.util = util;
    }

    //----------------------------------------------------------------------------------------------
    public void tryStartTextMessagesActivity(@NonNull Activity activity) {
        if( !orderUtility.currentOrderReadOrNoCurrentOrder() ) {
            Toast.makeText(activity, util.translate(R.string.cant_open_messages_because_order_not_read), Toast.LENGTH_SHORT).show();
            return;
        }
        activity.startActivity(new Intent(activity, ActvMessages.class));
    }
}
