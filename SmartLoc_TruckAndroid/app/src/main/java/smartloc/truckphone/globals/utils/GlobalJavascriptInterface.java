package smartloc.truckphone.globals.utils;

import android.webkit.JavascriptInterface;
import android.widget.Toast;

import org.jetbrains.annotations.NotNull;

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckphone.R;
import smartloc.truckphone.features.messages.controller.Messages;
import smartloc.truckphone.features.orders.controller.Orders;
import smartloc.truckphone.features.orders.model.Order;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.orders.view.ActvOrderCurrent;
import smartloc.truckphone.globals.components.activityComponents.WebViewActivity;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.VisibilityChecker;


@Singleton
public class GlobalJavascriptInterface {

    public static final String NAME_IN_JAVASCRIPT = "Android";

    private final UtilsTime utilsTime;
    private final Info info;
    private final Orders orders;
    private final Messages messages;
    private final OrdersStorage ordersStorage;
    private final Util util;
    private final VisibilityChecker visibilityChecker;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public GlobalJavascriptInterface(
            @NotNull UtilsTime utilsTime,
            @NotNull Info info,
            @NotNull Orders orders,
            @NotNull Messages messages,
            @NotNull OrdersStorage ordersStorage,
            @NotNull Util util, VisibilityChecker visibilityChecker) {

        this.utilsTime = utilsTime;
        this.info = info;
        this.orders = orders;
        this.messages = messages;
        this.ordersStorage = ordersStorage;
        this.util = util;
        this.visibilityChecker = visibilityChecker;
    }


    // PUBLIC
    //==============================================================================================
    @JavascriptInterface
    public void copyLocation(float latitude, float longitude) {
        BaseActivity activity = (BaseActivity) visibilityChecker.getCurrentActivity(); /*BaseActivity.getCurrentActivity();*/

        if (!orders.currentOrderReadOrNoCurrentOrder()) {
            if (activity != null)
                info.cantCopyFromUnreadOrder();
            return;
        }

        util.copyToClipboard(util.latitudeToString(latitude) + ' ' + util.longitudeToString(longitude));

        if (activity != null)
            Toast.makeText(activity, util.translate(R.string.coordinates_copied), Toast.LENGTH_SHORT).show();
    }

    @JavascriptInterface
    public void setOrderAsRead(String orderID) {
        // TODO 9: pass correct time-span to getOrdersAll() - now it is mocked only
        Set<Order> orders = ordersStorage.getOrdersAll(0, utilsTime.nowMillis());

        for (Order order : orders) {
            if (order.getOrderID().equals(orderID)) {
                order.setRead(true);
                ordersStorage.setOrders(orders);

                messages.sendAndRegister(util.translate(R.string.i_have_read_order_text_message));

                WebViewActivity.rebuildWebViewInCurrentActivity(ActvOrderCurrent.class);

                return;
            }
        }
    }
}
