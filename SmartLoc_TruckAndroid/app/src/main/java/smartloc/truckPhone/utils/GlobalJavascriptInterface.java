package smartloc.truckPhone.utils;

import android.app.AlertDialog;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

import java.util.Set;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activities.BaseActivity;
import smartloc.truckPhone.activities.CurrentOrderActivity;
import smartloc.truckPhone.activities.WebViewActivity;
import smartloc.truckPhone.dialogs.NotificationDialogFragment;
import smartloc.truckPhone.dialogs.ReadOrderBeforeCopyingCoordinatesDialog;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.order.Order;
import smartloc.truckPhone.order.OrderUtility;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.textMessages.TextMessageUtility;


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
                        "",
                        activity.getResources().getString(R.string.dialog_ok)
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
        PersistentData persistentData = Main.getInstance().getPersistentData();
        Set<Order> orders = persistentData.getOrders();

        for(Order order : orders) {
            if( order.getOrderID().equals(orderID) ) {
                order.setRead(true);
                persistentData.setOrders(orders);

                TextMessageUtility.sendAndRegister(Util.translate(R.string.i_have_read_order_text_message));

                WebViewActivity.rebuildWebViewInCurrentActivity(CurrentOrderActivity.class);

                return;
            }
        }
    }
}
