package smartloc.truckPhone.features.orders.model;

import android.content.SharedPreferences;
import com.google.gson.reflect.TypeToken;
import smartloc.truckPhone.components.storageComponents.JsonEntry;
import smartloc.truckPhone.components.storageComponents.BaseStorage;

import java.util.HashSet;
import java.util.Set;

//==================================================================================================
public class StorageOrders extends BaseStorage {

    private static final String ORDERS = "orders";

    private JsonEntry<Set<Order>> ordersData;


    // CONSTRUCTOR
    //==============================================================================================
    public StorageOrders(SharedPreferences sharedPrefs) {
        super(sharedPrefs);

        ordersData = new JsonEntry<Set<Order>>(
                ORDERS, sharedPrefs, new HashSet<Order>(), new TypeToken<Set<Order>>() {}.getType());

    }


    // PUBLIC
    //==============================================================================================
    // TODO replace or remove OLD VERSION ***********************************************************
    //----------------------------------------------------------------------------------------------
    public Set<Order> getOrders() {
        return ordersData.get();
    }

    //----------------------------------------------------------------------------------------------
    public void setOrders(Set<Order> orders) {
        ordersData.set(orders);
    }
    // ********************************************************************************************

    // addOrder (orderData) {
    // }

    // updateOrder (orderData) {
    //     (model cancel = update only not change but cancel);
    // }

    // setOrderHasBeenRead (ord,  false | true) {
    // }

    // getOrderHasBeenRead (ord) {
    // }

    // setOrderFinished (ord) {
    // }

    // setOrdersTimeSpan () {
    // }

    // getOrdersTimeSpan () {
    // }

    // getOrdersAll (from, till) {
    //     return orders_found within date limits;
    // }

    // ----------------------------------------------------------------------------------------------
    // getCurrentOrders () {
    //     orders[] = THIS.getOrdersAll (now, 1 year back);
    //     currOrders [] = … pick only current ones …;
    //     return currOrders;
    // }
}
