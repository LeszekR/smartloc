package smartloc.features.messages.controller;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.features.messages.view.ActvMessages;
import smartloc.features.orders.controller.Orders;
import smartloc.truckPhone.R;
import smartloc.globals.utils.Util;

@Singleton
public class MessageUIUtility {

    private final Orders orders;
    private final Util util;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public MessageUIUtility(
            @NonNull Orders orders,
            @NonNull Util util) {

        this.orders = orders;
        this.util = util;
    }

    public void tryStartTextMessagesActivity(@NonNull Activity activity) {
        if( !orders.currentOrderReadOrNoCurrentOrder() ) {
            Toast.makeText(activity, util.translate(R.string.cant_open_messages_because_order_not_read), Toast.LENGTH_SHORT).show();
            return;
        }
        activity.startActivity(new Intent(activity, ActvMessages.class));
    }
}
