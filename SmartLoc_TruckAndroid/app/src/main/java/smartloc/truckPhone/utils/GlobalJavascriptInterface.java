package smartloc.truckPhone.utils;

import android.webkit.JavascriptInterface;
import android.widget.Toast;

import java.util.Set;

import smartloc.truckPhone.R;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.orders.model.StorageOrders;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgNotificationFragment;
import smartloc.truckPhone.features.orders.view.ActvOrderCurrent;
import smartloc.truckPhone.features.orders.view.ActvWebView;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.controller.OrderUtility;
import smartloc.truckPhone.features.messages.controller.TextMessageUtility;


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

        Util.copyToClipboard(Util.latitudeToString(latitude) + ' ' + Util.longitudeToString(longitude));

        if( activity != null )
            Toast.makeText(activity, Util.translate(R.string.coordinates_copied), Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    @JavascriptInterface
    public void setOrderAsRead(String orderID) {
        StorageOrders storageOrders = Main.getInstance().getStorageOrders();
        Set<Order> orders = storageOrders.getOrders();

        for(Order order : orders) {
            if( order.getOrderID().equals(orderID) ) {
                order.setRead(true);
                storageOrders.setOrders(orders);

                TextMessageUtility.sendAndRegister(Util.translate(R.string.i_have_read_order_text_message));

                ActvWebView.rebuildWebViewInCurrentActivity(ActvOrderCurrent.class);

                return;
            }
        }
    }
}
