package smartloc.truckPhone.features.orders.controller;

import java.util.Set;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.model.OrderStatus;

//==================================================================================================
public class OrderUtility {

    //----------------------------------------------------------------------------------------------
    public static boolean orderExists(int revision) {
        Set<Order> orders = Main.getInstance().getOrdersStorage().getOrders();

        for (Order order : orders) {
            if (order.getRevision() == revision)
                return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public static Order findCurrentOrder() {
        Set<Order> orders = Main.getInstance().getOrdersStorage().getOrders();

        for (Order order : orders) {
            if (order.getOrderStatus() == OrderStatus.CURRENT)
                return order;
        }

        return null;
    }

    //----------------------------------------------------------------------------------------------
    public boolean currentOrderReadOrNoCurrentOrder() {
        Order currentOrder = findCurrentOrder();
        return currentOrder == null || currentOrder.wasRead();
    }
}
