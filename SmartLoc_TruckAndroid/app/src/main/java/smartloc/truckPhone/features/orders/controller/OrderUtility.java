package smartloc.truckPhone.features.orders.controller;

import java.util.Set;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.model.OrderStatus;

//==================================================================================================
public class OrderUtility {

    //----------------------------------------------------------------------------------------------
    public static boolean orderExists(int revision) {
        Set<Order> orders = Main.getInstance().getStorageOrders().getOrders();

        for (Order order : orders) {
            if (order.getRevision() == revision)
                return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public static Order findCurrentOrder() {
        Set<Order> orders = Main.getInstance().getStorageOrders().getOrders();

        for (Order order : orders) {
            if (order.getOrderStatus() == OrderStatus.CURRENT)
                return order;
        }

        return null;
    }

    //----------------------------------------------------------------------------------------------
    public static boolean currentOrderReadOrNoCurrentOrder() {
        Order currentOrder = findCurrentOrder();
        return currentOrder == null || currentOrder.wasRead();
    }
}
