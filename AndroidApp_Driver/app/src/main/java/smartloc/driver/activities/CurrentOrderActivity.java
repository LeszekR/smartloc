package smartloc.driver.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.order.Order;
import smartloc.driver.order.OrderUtility;
import smartloc.driver.order.Status;
import smartloc.driver.textMessages.TextMessageUIUtility;
import smartloc.driver.textMessages.TextMessageUtility;


//==================================================================================================
public class CurrentOrderActivity extends WebViewActivity {
    //Constants
    private static final String LOG_TAG = "CurrentOrderActivity";


    //----------------------------------------------------------------------------------------------
    @Override
    protected int getLayoutID() {
        return R.layout.activity_current_order;
    }


    //----------------------------------------------------------------------------------------------
    @Override
    protected int getWebViewId() {
        return R.id.web_view_current_order;
    }


    //----------------------------------------------------------------------------------------------
    @Override
    protected String getWebViewContents() {
        StringBuilder sb = new StringBuilder();

        sb.append("<body style='margin: 0; font-size: 18pt;'>");
        sb.append("<div style='overflow-x: hidden;'>");
        {
            Order currentOrder = OrderUtility.findCurrentOrder();

            if (currentOrder != null) {
                currentOrder.addToInterface(sb, false);

                if( !currentOrder.wasRead() ) {
                    sb.append("<div style='text-align: center; color: gray; padding: 35px;'>");
                    {
                        sb.append("<button onClick=\"Android.setOrderAsRead('" + currentOrder.getOrderID() + "');\" style='width: 100%; height: 50px;'>");
                        sb.append(Util.translate(R.string.i_have_read_order));
                        sb.append("</button>");
                    }
                    sb.append("</div>");
                }
            }
            else {
                sb.append("<div style='text-align: center; color: gray; padding-top: 30px;'>");
                sb.append(Util.translate(R.string.no_current_order));
                sb.append("</div>");
            }
        }
        sb.append("</div>");
        sb.append("</body>");

        return sb.toString();
    }


    //----------------------------------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.v(LOG_TAG, "CurrentOrderActivity created.");
    }


    //----------------------------------------------------------------------------------------------
    public void buttonMessagesOnClick(View view) {
        TextMessageUIUtility.tryStartTextMessagesActivity(this);
    }
}
