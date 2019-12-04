package smartloc.truckPhone.orders;

import java.util.Set;

import smartloc.truckPhone.main.Main;

//==================================================================================================
public class OrderUtility {

    //----------------------------------------------------------------------------------------------
    public static boolean orderExists(int revision) {
        Set<Order> orders = Main.getInstance().getStorage().getOrders();

        for (Order order : orders) {
            if (order.getRevision() == revision)
                return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public static Order findCurrentOrder() {
        Set<Order> orders = Main.getInstance().getStorage().getOrders();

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
