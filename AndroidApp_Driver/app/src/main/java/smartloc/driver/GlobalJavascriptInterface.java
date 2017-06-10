package smartloc.driver;

import android.webkit.JavascriptInterface;

import java.util.Set;

import smartloc.driver.activities.BaseActivity;
import smartloc.driver.activities.CurrentOrderActivity;
import smartloc.driver.activities.WebViewActivity;
import smartloc.driver.order.Order;
import smartloc.driver.persistentData.PersistentData;

public class GlobalJavascriptInterface {
    //Constants
    public static final String NAME_IN_JAVASCRIPT = "Android";

    @JavascriptInterface
    public void copyLocation(float latitude, float longitude) {
        Util.copyToClipboard(Util.latitudeToString(latitude) + ' ' + Util.longitudeToString(longitude));
    }

    @JavascriptInterface
    public void setOrderAsRead(String orderID) {
        PersistentData persistentData = Main.getInstance().getPersistentData();
        Set<Order> orders = persistentData.getOrders();

        for(Order order : orders) {
            if( order.getOrderID().equals(orderID) ) {
                order.setRead(true);

                persistentData.setOrders(orders);
                WebViewActivity.rebuildWebViewInCurrentActivity(CurrentOrderActivity.class);

                return;
            }
        }
    }
}
