package smartloc.driver.activities;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.order.Order;

public class CurrentOrderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_current_order);

        Order currentOrder = Main.getInstance().getApplicationData().findCurrentOrder();

        currentOrder.AddToInterface(this);
    }
}
