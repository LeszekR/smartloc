package smartloc.driver.communication.packetFromServerHandlers;

import android.util.Log;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.Util;
import smartloc.driver.activities.AllOrdersActivity;
import smartloc.driver.activities.CurrentOrderActivity;
import smartloc.driver.activities.WebViewActivity;
import smartloc.driver.order.Order;
import smartloc.driver.order.OrderUtility;
import smartloc.driver.order.Status;
import smartloc.driver.order.entries.*;
import smartloc.driver.persistentData.PersistentData;

public class PacketFromServerHandler_Order extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        int revision = Integer.valueOf(vars.get(0));

        if (OrderUtility.orderExists(revision))
            return; // just don't do anything if we already have it

        String orderID = vars.get(1);
        String trailorType = vars.get(2);
        String cargo = vars.get(3);
        String loadingRefNo = vars.get(4);
        String extraInfo = vars.get(5);

        List<Entry> entries = new ArrayList<>();

        int loadingsCount = Integer.valueOf(vars.get(6));
        int curIndex = 7;

        DateFormat dateFormat = new SimpleDateFormat("yyyy-mm-dd HH:MM:SS");

        for (int i = 0; i < loadingsCount; i++) {
            Date startDate = null;
            try {
                startDate = dateFormat.parse(vars.get(curIndex));
            } catch (ParseException e) {
                startDate = null;
                Log.e(LOG_TAG, "Could not parse date: " + Util.exceptionToString(e));
            }
            curIndex++;

            Date endDate = null;
            try {
                endDate = dateFormat.parse(vars.get(curIndex));
            } catch (ParseException e) {
                endDate = null;
                Log.e(LOG_TAG, "Could not parse date: " + Util.exceptionToString(e));
            }
            curIndex++;

            String company = vars.get(curIndex);
            curIndex++;
            String city = vars.get(curIndex);
            curIndex++;
            String code1 = vars.get(curIndex);
            curIndex++;
            String code2 = vars.get(curIndex);
            curIndex++;
            String street = vars.get(curIndex);
            curIndex++;
            String houseNumber = vars.get(curIndex);
            curIndex++;
            String apartmentNumber = vars.get(curIndex);
            curIndex++;
            float longitude = Float.valueOf(vars.get(curIndex));
            curIndex++;
            float latitude = Float.valueOf(vars.get(curIndex));
            curIndex++;

            entries.add(new Loading(startDate,
                    true,
                    endDate,
                    true,
                    company,
                    city,
                    code1,
                    code2,
                    street,
                    houseNumber,
                    apartmentNumber,
                    latitude,
                    longitude));
        }

        int unloadingsCount = Integer.valueOf(vars.get(curIndex));
        curIndex++;

        for (int i = 0; i < unloadingsCount; i++) {
            Date startDate = null;
            try {
                startDate = dateFormat.parse(vars.get(curIndex));
            } catch (ParseException e) {
                startDate = null;
                Log.e(LOG_TAG, "Could not parse date: " + Util.exceptionToString(e));
            }
            curIndex++;

            Date endDate = null;
            try {
                endDate = dateFormat.parse(vars.get(curIndex));
            } catch (ParseException e) {
                endDate = null;
                Log.e(LOG_TAG, "Could not parse date: " + Util.exceptionToString(e));
            }
            curIndex++;

            String company = vars.get(curIndex);
            curIndex++;
            String city = vars.get(curIndex);
            curIndex++;
            String code1 = vars.get(curIndex);
            curIndex++;
            String code2 = vars.get(curIndex);
            curIndex++;
            String street = vars.get(curIndex);
            curIndex++;
            String houseNumber = vars.get(curIndex);
            curIndex++;
            String apartmentNumber = vars.get(curIndex);
            curIndex++;
            float longitude = Float.valueOf(vars.get(curIndex));
            curIndex++;
            float latitude = Float.valueOf(vars.get(curIndex));
            curIndex++;

            entries.add(new Unloading(startDate,
                    true,
                    endDate,
                    true,
                    company,
                    city,
                    code1,
                    code2,
                    street,
                    houseNumber,
                    apartmentNumber,
                    latitude,
                    longitude
            ));
        }

        int ferriesCount = Integer.valueOf(vars.get(curIndex));
        curIndex++;

        for (int i = 0; i < ferriesCount; i++) {
            String port = vars.get(curIndex);
            curIndex++;
            String targetPort = vars.get(curIndex);
            curIndex++;
            String shipowner = vars.get(curIndex);
            curIndex++;

            Date departureDate = null;
            try {
                departureDate = dateFormat.parse(vars.get(curIndex));
            } catch (ParseException e) {
                departureDate = null;
                Log.e(LOG_TAG, "Could not parse date: " + Util.exceptionToString(e));
            }
            curIndex++;

            entries.add(new Ferry(port,
                    targetPort,
                    shipowner,
                    null));
        }

        int borderCustomsCount = Integer.valueOf(vars.get(curIndex));
        curIndex++;

        for (int i = 0; i < borderCustomsCount; i++) {
            long startDate = Long.valueOf(vars.get(curIndex));
            curIndex++;
            long endDate = Long.valueOf(vars.get(curIndex));
            curIndex++;
            String company = vars.get(curIndex);
            curIndex++;
            String city = vars.get(curIndex);
            curIndex++;
            String code1 = vars.get(curIndex);
            curIndex++;
            String code2 = vars.get(curIndex);
            curIndex++;
            String street = vars.get(curIndex);
            curIndex++;
            String houseNumber = vars.get(curIndex);
            curIndex++;
            String apartmentNumber = vars.get(curIndex);
            curIndex++;
            float longitude = Float.valueOf(vars.get(curIndex));
            curIndex++;
            float latitude = Float.valueOf(vars.get(curIndex));
            curIndex++;

            entries.add(new BorderCustoms(new Date(startDate),
                    true,
                    new Date(endDate),
                    true,
                    company,
                    city,
                    code1,
                    code2,
                    street,
                    houseNumber,
                    apartmentNumber,
                    latitude,
                    longitude));
        }

        int finalCustomsCount = Integer.valueOf(vars.get(curIndex));
        curIndex++;

        for (int i = 0; i < finalCustomsCount; i++) {
            long startDate = Long.valueOf(vars.get(curIndex));
            curIndex++;
            long endDate = Long.valueOf(vars.get(curIndex));
            curIndex++;
            String company = vars.get(curIndex);
            curIndex++;
            String city = vars.get(curIndex);
            curIndex++;
            String code1 = vars.get(curIndex);
            curIndex++;
            String code2 = vars.get(curIndex);
            curIndex++;
            String street = vars.get(curIndex);
            curIndex++;
            String houseNumber = vars.get(curIndex);
            curIndex++;
            String apartmentNumber = vars.get(curIndex);
            curIndex++;
            float longitude = Float.valueOf(vars.get(curIndex));
            curIndex++;
            float latitude = Float.valueOf(vars.get(curIndex));
            curIndex++;

            entries.add(new FinalCustoms(new Date(startDate),
                    true,
                    new Date(endDate),
                    true,
                    company,
                    city,
                    code1,
                    code2,
                    street,
                    houseNumber,
                    apartmentNumber,
                    latitude,
                    longitude));
        }

        //Add
        {
            PersistentData data = Main.getInstance().getPersistentData();
            Set<Order> orders = data.getOrders();

            Order newOrder = new Order(revision,
                    orderID,
                    Status.CURRENT,
                    trailorType,
                    cargo,
                    loadingRefNo,
                    extraInfo,
                    entries);

            orders.add(newOrder);
            data.setOrders(orders);

            WebViewActivity.rebuildWebViewInCurrentActivity(AllOrdersActivity.class);
            WebViewActivity.rebuildWebViewInCurrentActivity(CurrentOrderActivity.class);
        }
    }
}
