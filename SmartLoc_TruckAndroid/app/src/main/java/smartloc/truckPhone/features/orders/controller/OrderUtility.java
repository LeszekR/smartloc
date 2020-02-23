package smartloc.truckPhone.features.orders.controller;

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.model.OrderStatus;
import smartloc.truckPhone.features.orders.model.OrdersStorage;


//==================================================================================================
@Singleton
public class OrderUtility {
    
    private OrdersStorage ordersStorage;
    
    
    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public OrderUtility(@NonNull OrdersStorage ordersStorage) {
        this.ordersStorage = ordersStorage;
    }


    // =============================================================================================
    public boolean orderExists(int revision) {
        Set<Order> orders = ordersStorage.getOrders();

        for (Order order : orders) {
            if (order.getRevision() == revision)
                return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public Order findCurrentOrder() {
        Set<Order> orders = ordersStorage.getOrders();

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
