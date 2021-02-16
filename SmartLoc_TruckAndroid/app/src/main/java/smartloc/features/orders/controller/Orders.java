package smartloc.features.orders.controller;

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.features.orders.model.Order;
import smartloc.features.orders.model.OrderStatus;
import smartloc.features.orders.model.OrdersStorage;


@Singleton
public class Orders {
    
    private final OrdersStorage ordersStorage;
    
    
    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public Orders(@NonNull OrdersStorage ordersStorage) {
        this.ordersStorage = ordersStorage;
    }


    // ==============================================================================================
    public boolean orderExists(int revision) {
        Set<Order> orders = ordersStorage.getOrdersAll();

        for (Order order : orders) {
            if (order.getRevision() == revision)
                return true;
        }

        return false;
    }

    public Order findCurrentOrder() {
        Set<Order> orders = ordersStorage.getOrdersAll();

        for (Order order : orders) {
            if (order.getOrderStatus() == OrderStatus.CURRENT)
                return order;
        }

        return null;
    }

    public boolean currentOrderReadOrNoCurrentOrder() {
        Order currentOrder = findCurrentOrder();
        return currentOrder == null || currentOrder.wasRead();
    }
}
