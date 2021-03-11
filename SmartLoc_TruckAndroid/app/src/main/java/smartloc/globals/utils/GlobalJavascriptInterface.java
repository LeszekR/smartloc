package smartloc.globals.utils;

import android.webkit.JavascriptInterface;
import android.widget.Toast;

import org.jetbrains.annotations.NotNull;

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.features.messages.controller.Messages;
import smartloc.features.orders.controller.Orders;
import smartloc.features.orders.model.Order;
import smartloc.features.orders.model.OrdersStorage;
import smartloc.features.orders.view.ActvOrderCurrent;
import smartloc.features.orders.view.ActvWebView;
import smartloc.globals.components.activityComponents.BaseActivity;
import smartloc.info.infoForPhoneUser.view.dialogs.DialogFragFactory;
import smartloc.truckPhone.R;


@Singleton
public class GlobalJavascriptInterface {

    public static final String NAME_IN_JAVASCRIPT = "Android";

    private final UtilsTime utilsTime;
    private final DialogFragFactory dialogFragFactory;
    private final Orders orders;
    private final Messages messages;
    private final OrdersStorage ordersStorage;
    private final Util util;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public GlobalJavascriptInterface (
            @NotNull UtilsTime utilsTime,
            @NotNull DialogFragFactory dialogFragFactory,
            @NotNull Orders orders,
            @NotNull Messages messages,
            @NotNull OrdersStorage ordersStorage,
            @NotNull Util util) {

        this.utilsTime = utilsTime;
        this.dialogFragFactory = dialogFragFactory;
        this.orders = orders;
        this.messages = messages;
        this.ordersStorage = ordersStorage;
        this.util = util;
    }


    // PUBLIC
    //==============================================================================================
    @JavascriptInterface
    public void copyLocation(float latitude, float longitude) {
        BaseActivity activity = BaseActivity.getCurrentActivity();

        if( !orders.currentOrderReadOrNoCurrentOrder() ) {
            if( activity != null ) {
                DialogFragFactory fragment = dialogFragFactory.newInstance(
                        activity.getResources().getString(R.string.dialog_read_order_before_copying_coordinates),
                        null,
                        activity.getResources().getString(R.string.button_ok)
                );

//                fragment.setCancelable(false);

                fragment.setPositiveButtonListener(v -> fragment.dismiss());

                fragment.show(activity.getSupportFragmentManager(), "CURRENT_ORDER");
            }

            return;
        }

        util.copyToClipboard(util.latitudeToString(latitude) + ' ' + util.longitudeToString(longitude));

        if( activity != null )
            Toast.makeText(activity, util.translate(R.string.coordinates_copied), Toast.LENGTH_SHORT).show();
    }

    @JavascriptInterface
    public void setOrderAsRead(String orderID) {
        // TODO pass correct time-span to getOrdersAll() - now it is mocked only
        Set<Order> orders = ordersStorage.getOrdersAll(0, utilsTime.nowMillis());

        for(Order order : orders) {
            if( order.getOrderID().equals(orderID) ) {
                order.setRead(true);
                ordersStorage.setOrders(orders);

                messages.sendAndRegister(util.translate(R.string.i_have_read_order_text_message));

                ActvWebView.rebuildWebViewInCurrentActivity(ActvOrderCurrent.class);

                return;
            }
        }
    }
}
