package smartloc.driver.activities;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.order.Order;
import smartloc.driver.order.Status;

public class AllOrdersActivity extends WebViewActivity {
    //Constants
    private static final String LOG_TAG = "AllOrdersActivity";

    @Override
    protected int getWebViewId() {
        return R.id.web_view_all_orders;
    }

    @Override
    protected String getWebViewContents() {
        StringBuilder sb = new StringBuilder();

        sb.append("<body style='margin: 0; font-size: 18pt;'>");
        sb.append("<div style='overflow-x: hidden;'>");
        {
            Set<Order> orders = Main.getInstance().getPersistentData().getOrders();

            if( !orders.isEmpty() ) {
                for (Order order : orders) {
                    order.addToInterface(sb, true);
                }
            }
            else {
                sb.append("<div style='text-align: center; color: gray; padding-top: 30px;'>");
                sb.append(Util.translate(R.string.no_orders));
                sb.append("</div>");
            }
        }
        sb.append("</div>");
        sb.append("</body>");

        return sb.toString();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_orders);

        doWebViewInit();

        Log.v(LOG_TAG, "AllOrdersActivity created.");
    }
}
