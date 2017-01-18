package smartloc.driver.activities;

import android.util.Log;
import android.widget.TextView;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.order.Order;

public class CurrentOrderActivity extends AppCompatActivity {
    //Constants
    private static final String LOG_TAG = "CurrentOrderActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_current_order);

        Order currentOrder = Main.getInstance().getVolatileData().findCurrentOrder();

        if(currentOrder != null) {
            TextView textView = (TextView)findViewById(R.id.contents);

            currentOrder.AddToInterface(textView);
        }

        Log.v(LOG_TAG, "CurrentOrderActivity created.");
    }
}
