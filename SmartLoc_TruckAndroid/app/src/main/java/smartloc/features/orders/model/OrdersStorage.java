package smartloc.features.orders.model;

import android.util.Pair;

import com.google.gson.reflect.TypeToken;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.storageComponents.JsonEntry;
import smartloc.main.controller.main.Main;

@Singleton
public class OrdersStorage extends StorageBase {


    private final String TAG = getClass().getSimpleName();

    private static final String ORDERS = "orders";

    private final JsonEntry<Set<Order>> ordersData;


    @Inject
    public OrdersStorage(Main main) {
        super(main, "ORDERS_STORAGE");

        ordersData = new JsonEntry<Set<Order>>(
                ORDERS,
                getSharedPreferences(),
                new HashSet<Order>(),
                new TypeToken<Set<Order>>() {}.getType());

    }


    public void addOrder (Order orderData) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public void updateOrder (Order orderData) {
    //     (model cancel = update only not change but cancel);
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public void setOrderHasBeenRead (int id,  boolean isFinished) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public boolean hasOrderBeenRead (int id) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public void setOrderFinished (int id) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public void setOrdersTimeSpan (long start, long end) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public Pair<Long, Long> getOrdersTimeSpan () {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public Set<Order> getOrdersAll(long timeFrom, long timeTo) {
        // TODO add filter of returned orders - between timeFrom and timeTo
        //     return orders_found within date limits;
        return ordersData.get();
    }

    public void setOrders(Set<Order> orders) {
        ordersData.set(orders);
    }

    public List<Order> getCurrentOrders () {
    //     orders[] = THIS.getOrdersAll (now, 1 year back);
    //     currOrders [] = … pick only current ones …;
    //     return currOrders;
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }
}
