package smartloc.truckPhone.utils;

import android.webkit.JavascriptInterface;
import android.widget.Toast;

import java.util.Set;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activityComponents.BaseActivity;
import smartloc.truckPhone.orders.ActvOrderCurrent;
import smartloc.truckPhone.activityComponents.WebViewActivity;
import smartloc.truckPhone.dialogs.NotificationDialogFragment;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.orders.Order;
import smartloc.truckPhone.orders.OrderUtility;
import smartloc.truckPhone.storage.Storage;
import smartloc.truckPhone.messages.TextMessageUtility;


//==================================================================================================
public class GlobalJavascriptInterface {

    //Constants
    public static final String NAME_IN_JAVASCRIPT = "Android";


    // PUBLIC
    //==============================================================================================
    @JavascriptInterface
    public void copyLocation(float latitude, float longitude) {
        BaseActivity activity = BaseActivity.getCurrentActivity();

        if( !OrderUtility.currentOrderReadOrNoCurrentOrder() ) {
            if( activity != null ) {
                NotificationDialogFragment fragment = NotificationDialogFragment.newInstance(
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

        Util.copyToClipboard(Util.latitudeToString(latitude) + ' ' + Util.longitudeToString(longitude));

        if( activity != null )
            Toast.makeText(activity, Util.translate(R.string.coordinates_copied), Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    @JavascriptInterface
    public void setOrderAsRead(String orderID) {
        Storage storage = Main.getInstance().getStorage();
        Set<Order> orders = storage.getOrders();

        for(Order order : orders) {
            if( order.getOrderID().equals(orderID) ) {
                order.setRead(true);
                storage.setOrders(orders);

                TextMessageUtility.sendAndRegister(Util.translate(R.string.i_have_read_order_text_message));

                WebViewActivity.rebuildWebViewInCurrentActivity(ActvOrderCurrent.class);

                return;
            }
        }
    }
}
