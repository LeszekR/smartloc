package smartloc.truckPhone.utils;

import android.app.AlertDialog;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

import java.util.Set;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activities.BaseActivity;
import smartloc.truckPhone.activities.CurrentOrderActivity;
import smartloc.truckPhone.activities.WebViewActivity;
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
                AlertDialog dialog = ReadOrderBeforeCopyingCoordinatesDialog.newInstance(activity);
                dialog.show();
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
