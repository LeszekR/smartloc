package smartloc.driver;

import java.util.ArrayList;
import java.util.List;

import smartloc.driver.order.Order;
import smartloc.driver.order.Status;

public class VolatileData {
    //Data
    private List<Order> orders = new ArrayList<>();

    //Getters
    public List<Order> getOrders() {
        return orders;
    }

    public VolatileData() {
        addExampleOrders();
    }

    public Order findCurrentOrder() {
        for (Order order : orders) {
            if (order.getStatus() == Status.CURRENT)
                return order;
        }

        return null;
    }

    private void addExampleOrders() {
        orders.add(Order.example_Current());
        orders.add(Order.example_ForLater());
        orders.add(Order.example_ForLater());
    }
}
