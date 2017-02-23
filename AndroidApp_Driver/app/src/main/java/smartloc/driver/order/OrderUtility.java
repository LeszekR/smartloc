package smartloc.driver.order;

import java.util.Set;

import smartloc.driver.Main;

public class OrderUtility {
    public static boolean orderExists(int revision) {
        Set<Order> orders = Main.getInstance().getPersistentData().getOrders();

        for(Order order : orders) {
            if( order.getRevision() == revision )
                return true;
        }

        return false;
    }
}
