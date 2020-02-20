package smartloc.truckPhone.utils;

import android.webkit.JavascriptInterface;
import android.widget.Toast;

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.R;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.messages.controller.TextMessageUtility;
import smartloc.truckPhone.features.orders.controller.OrderUtility;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.model.OrdersStorage;
import smartloc.truckPhone.features.orders.view.ActvOrderCurrent;
import smartloc.truckPhone.features.orders.view.ActvWebView;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgNotificationFragment;


//==================================================================================================
@Singleton
public class GlobalJavascriptInterface {

    public static final String NAME_IN_JAVASCRIPT = "Android";

    private OrderUtility orderUtility;
    private TextMessageUtility textMessageUtility;
    private OrdersStorage ordersStorage;
    private Util util;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public GlobalJavascriptInterface (
            @NonNull OrderUtility orderUtility,
            @NonNull TextMessageUtility textMessageUtility,
            @NonNull OrdersStorage ordersStorage,
            @NonNull Util util) {

        this.orderUtility = orderUtility;
        this.textMessageUtility = textMessageUtility;
        this.ordersStorage = ordersStorage;
        this.util = util;
    }


    // PUBLIC
    //==============================================================================================
    @JavascriptInterface
    public void copyLocation(float latitude, float longitude) {
        BaseActivity activity = BaseActivity.getCurrentActivity();

        if( !orderUtility.currentOrderReadOrNoCurrentOrder() ) {
            if( activity != null ) {
                DlgNotificationFragment fragment = DlgNotificationFragment.newInstance(
                        activity.getResources().getString(R.string.dialog_read_order_before_copying_coordinates_title),
                        activity.getResources().getString(R.string.dialog_read_order_before_copying_coordinates),
                        null,
                        activity.getResources().getString(R.string.button_ok)
                );

                fragment.setCancelable(false);

                fragment.setPositiveButtonListener(v -> fragment.dismiss());

                fragment.show(activity.getSupportFragmentManager(), "CURRENT_ORDER");
            }

            return;
        }

        util.copyToClipboard(util.latitudeToString(latitude) + ' ' + util.longitudeToString(longitude));

        if( activity != null )
            Toast.makeText(activity, util.translate(R.string.coordinates_copied), Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    @JavascriptInterface
    public void setOrderAsRead(String orderID) {
        Set<Order> orders = ordersStorage.getOrders();

        for(Order order : orders) {
            if( order.getOrderID().equals(orderID) ) {
                order.setRead(true);
                ordersStorage.setOrders(orders);

                textMessageUtility.sendAndRegister(util.translate(R.string.i_have_read_order_text_message));

                ActvWebView.rebuildWebViewInCurrentActivity(ActvOrderCurrent.class);

                return;
            }
        }
    }
}
