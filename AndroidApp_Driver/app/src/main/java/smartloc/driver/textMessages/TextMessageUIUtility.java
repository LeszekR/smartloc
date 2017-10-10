package smartloc.driver.textMessages;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import smartloc.driver.R;
import smartloc.driver.utils.Util;
import smartloc.driver.activities.TextMessagesActivity;
import smartloc.driver.order.OrderUtility;

public class TextMessageUIUtility {
    public static void tryStartTextMessagesActivity(Activity activity) {
        if( !OrderUtility.currentOrderReadOrNoCurrentOrder() ) {
            Toast.makeText(activity, Util.translate(R.string.cant_open_messages_because_order_not_read), Toast.LENGTH_SHORT).show();
            return;
        }

        activity.startActivity(new Intent(activity, TextMessagesActivity.class));
    }
}
