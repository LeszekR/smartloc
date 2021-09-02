package smartloc.truckphone.features.orders.controller;

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.orders.model.Order;
import smartloc.truckphone.features.orders.model.OrderStatus;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.globals.utils.UtilsTime;


@Singleton
public class Orders {

    // TODO 1: extend ViewModel, bind with ActvOrders

    private final UtilsTime utilsTime;
    private final OrdersStorage ordersStorage;


    @Inject
    public Orders(@NonNull UtilsTime utilsTime,
                  @NonNull OrdersStorage ordersStorage) {
        this.utilsTime = utilsTime;
        this.ordersStorage = ordersStorage;
    }


    /** API */
    // ==============================================================================================
    public boolean orderExists(int revision) {
        Set<Order> orders = ordersStorage.getOrdersAll(0, utilsTime.nowMillis());

        for (Order order : orders)
            if (order.getRevision() == revision)
                return true;

        return false;
    }

    public Order findCurrentOrder() {
        Set<Order> orders = ordersStorage.getOrdersAll(0, utilsTime.nowMillis());

        for (Order order : orders)
            if (order.getOrderStatus() == OrderStatus.CURRENT)
                return order;

        return null;
    }

    public boolean currentOrderReadOrNoCurrentOrder() {
        Order currentOrder = findCurrentOrder();
        return currentOrder == null || currentOrder.wasRead();
    }
}
