package smartloc.truckPhone.features.orders.model;

import com.google.gson.reflect.TypeToken;

import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.globals.components.storageComponents.JsonEntry;
import smartloc.truckPhone.main.controller.main.Main;

//==================================================================================================
@Singleton
public class OrdersStorage extends StorageBase {

    private static final String ORDERS = "orders";

    private JsonEntry<Set<Order>> ordersData;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public OrdersStorage(Main main) {
        super(main, "ORDERS_STORAGE");

        ordersData = new JsonEntry<Set<Order>>(
                ORDERS,
                getSharedPreferences(),
                new HashSet<Order>(),
                new TypeToken<Set<Order>>() {}.getType());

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
