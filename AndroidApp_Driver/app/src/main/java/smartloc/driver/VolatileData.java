package smartloc.driver;

import smartloc.driver.order.Order;
import smartloc.driver.order.Status;

import java.util.Vector;

public class VolatileData {
    //Data
    private Vector<Order> orders = new Vector<Order>();

    //Getters
    public Vector<Order> getOrders() {
        return orders;
    }

    public VolatileData() {
        addExampleOrders();
    }

    public Order findCurrentOrder() {
        for(Order order : orders) {
            if(order.getStatus() == Status.Current)
                return order;
        }

        return null;
    }
    
    private void addExampleOrders() {
        orders.add(Order.Example_Current());
        orders.add(Order.Example_ForLater());
        orders.add(Order.Example_ForLater());
    }
}
