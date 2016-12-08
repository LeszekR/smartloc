package smartloc.driver;

import smartloc.driver.order.Order;
import smartloc.driver.order.Status;

import java.util.Vector;

public class ApplicationData {
    private Vector<Order> orders = new Vector<Order>();

    public Vector<Order> getOrders() {
        return orders;
    }

    public Order findCurrentOrder() {
        for(Order order : orders) {
            if(order.getStatus() == Status.Current)
                return order;
        }

        return null;
    }
}
