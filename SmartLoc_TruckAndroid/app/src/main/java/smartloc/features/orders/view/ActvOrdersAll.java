package smartloc.features.orders.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import java.util.Set;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.globals.utils.UtilsTime;
import smartloc.truckPhone.R;
import smartloc.features.messages.controller.MessageUIUtility;
import smartloc.features.messages.view.ActvMessagesQuick;
import smartloc.features.orders.model.Order;
import smartloc.features.orders.model.OrdersStorage;
import smartloc.main.controller.main.Main;
import smartloc.main.view.ActvMain;
import smartloc.globals.utils.Util;
import smartloc.utils.debugTools.MyLog;


// TODO - add Dagger scope annotation here and to its dependencies
public class ActvOrdersAll extends ActvWebView {

    private static final String LOG_TAG = "ActvOrdersAll";
    
    @Inject protected OrdersStorage ordersStorage;
    @Inject protected MessageUIUtility messageUIUtility;
    @Inject protected Util util;
    @Inject protected UtilsTime utilsTime;


    @Override
    protected int getLayoutID() {
        return R.layout.activity_all_orders;
    }

    @Override
    protected int getWebViewId() {
        return R.id.all_orders_web_view;
    }

    @NonNull
    @Override
    protected String getWebViewContents() {
        StringBuilder sb = new StringBuilder();

        sb.append("<body style='margin: 0; font-size: 18pt;'>");
        sb.append("<div style='overflow-x: hidden;'>");
        {
            // TODO pass some default? user-set? time limits for orders fetched from storage
            Set<Order> orders = ordersStorage.getOrdersAll(0, utilsTime.nowMillis());

            if (!orders.isEmpty()) {
                for (Order order : orders) {
                    order.addToInterface(sb, true);
                }
            } else {
                sb.append("<div style='text-align: center; color: gray; padding-top: 30px;'>");
                sb.append(util.translate(R.string.no_orders));
                sb.append("</div>");
            }
        }
        sb.append("</div>");
        sb.append("</body>");

        return sb.toString();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main)getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);

        MyLog.v(LOG_TAG, "ActvOrdersAll created.");
    }

    public void buttonMessagesOnClick(View view) {
        messageUIUtility.tryStartTextMessagesActivity(this);
    }

    public void buttonQuickMessagesOnClick(View view) {
        startActivity(new Intent(this, ActvMessagesQuick.class));
    }

    public void buttonHome(View view) {
        startActivity(new Intent(this, ActvMain.class));
    }
}
