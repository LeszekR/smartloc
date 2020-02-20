package smartloc.truckPhone.features.orders.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import lombok.Setter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.features.messages.controller.TextMessageUIUtility;
import smartloc.truckPhone.features.messages.view.ActvMessagesQuick;
import smartloc.truckPhone.features.orders.controller.OrderUtility;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.view.ActvMain;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
public class ActvOrderCurrent extends ActvWebView {

    private static final String LOG_TAG = "ActvOrderCurrent";

    @Inject @Setter
    protected Util util;
    @Inject @Setter
    protected TextMessageUIUtility textMessageUIUtility;
    @Inject @Setter
    protected OrderUtility orderUtility;

    //----------------------------------------------------------------------------------------------
    @Override
    protected int getLayoutID() {
        return R.layout.activity_current_order;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected int getWebViewId() {
        return R.id.curr_order_web_view;
    }

    //----------------------------------------------------------------------------------------------
    @NonNull
    @Override
    protected String getWebViewContents() {
        StringBuilder sb = new StringBuilder();

        sb.append("<body style='margin: 0; font-size: 18pt;'>");
        sb.append("<div style='overflow-x: hidden;'>");
        {
            Order currentOrder = orderUtility.findCurrentOrder();

            if (currentOrder != null) {
                currentOrder.addToInterface(sb, false);

                if (!currentOrder.wasRead()) {
                    sb.append("<div style='text-align: center; color: gray; padding: 35px;'>");
                    {
                        sb.append("<state_list_button_main onClick=\"Android.setOrderAsRead('");
                        sb.append(currentOrder.getOrderID());
                        sb.append("');\" style='width: 100%; height: 50px;'>");
                        sb.append(util.translate(R.string.i_have_read_order));
                        sb.append("</state_list_button_main>");
                    }
                    sb.append("</div>");
                }
            } else {
                sb.append("<div style='text-align: center; color: gray; padding-top: 30px;'>");
                sb.append(util.translate(R.string.no_current_order));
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
        ((Main)getApplicationContext()).getAppGraph().inject(this);
        super.onCreate(savedInstanceState);

        MyLog.v(LOG_TAG, "ActvOrderCurrent created.");
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonMessagesOnClick(View view) {
        textMessageUIUtility.tryStartTextMessagesActivity(this);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonQuickMessagesOnClick(View view) {
        startActivity(new Intent(this, ActvMessagesQuick.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonHome(View view) {
        startActivity(new Intent(this, ActvMain.class));
    }
}
