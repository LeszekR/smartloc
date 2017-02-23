package smartloc.driver.activities;

import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.order.Order;
import smartloc.driver.order.Status;

public class CurrentOrderActivity extends AppCompatActivity {
    //Constants
    private static final String LOG_TAG = "CurrentOrderActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_current_order);

        Order currentOrder = findCurrentOrder();

        if(currentOrder != null) {
            TextView textView = (TextView)findViewById(R.id.text_view_current_order);

            currentOrder.addToInterface(textView);
        }

        Log.v(LOG_TAG, "CurrentOrderActivity created.");
    }

    public void buttonMessagesOnClick(View view) {
        startActivity(new Intent(this, TextMessagesActivity.class));
    }

    private Order findCurrentOrder() {
        Set<Order> orders = Main.getInstance().getPersistentData().getOrders();

        for(Order order : orders) {
            if( order.getStatus() == Status.CURRENT )
                return order;
        }

        return null;
    }
}
