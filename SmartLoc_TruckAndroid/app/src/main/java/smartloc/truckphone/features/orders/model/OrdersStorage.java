package smartloc.truckphone.features.orders.model;

import android.util.Pair;

import com.google.gson.reflect.TypeToken;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.StorageBase;
import smartloc.truckphone.globals.components.model.JsonEntry;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.testTools.MyLog;

@Singleton
public class OrdersStorage extends StorageBase {


    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private static final String ORDERS = "orders";

    private final JsonEntry<Set<Order>> ordersData;

    private enum EOrdersStorage {
        ORDERS_START,
        ORDERS_END
    }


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
        // TODO 9: consider changing to analysis of all saved orders and getting oldest date of unfinshed
        //  loading to latest date of unfinished unloading
        commitLong(EOrdersStorage.ORDERS_START, start);
        commitLong(EOrdersStorage.ORDERS_END, end);
    }

    public Pair<Long, Long> getOrdersTimeSpan () {
        // TODO 9: consider changing to analysis of all saved orders and getting oldest date of unfinshed
        //  loading to latest date of unfinished unloading
        return new Pair<Long, Long>(
                readLong(EOrdersStorage.ORDERS_START, 0),
                readLong(EOrdersStorage.ORDERS_END, Long.MAX_VALUE)
        );
    }

    public Set<Order> getOrdersAll(long timeFrom, long timeTo) {
        // TODO 9: add filter of returned orders - between timeFrom and timeTo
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
        // TODO 9: implement getCurrentOrders() - mocked null now
        MyLog.d(TAG, EProdException.UNIMPLEMENTED_METHOD.name());
        return null;
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }
}
