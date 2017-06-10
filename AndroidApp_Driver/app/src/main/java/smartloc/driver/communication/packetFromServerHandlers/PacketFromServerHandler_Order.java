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
import smartloc.driver.MutableBoolean;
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

        for (int i = 0; i < loadingsCount; i++) {
            MutableBoolean startDateHasExactTime = new MutableBoolean(false);
            MutableBoolean endDateHasExactTime = new MutableBoolean(false);

            Date startDate = tryParseDate(vars.get(curIndex), startDateHasExactTime);
            curIndex++;
            Date endDate = tryParseDate(vars.get(curIndex), endDateHasExactTime);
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
                    startDateHasExactTime.value,
                    endDate,
                    endDateHasExactTime.value,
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
            MutableBoolean startDateHasExactTime = new MutableBoolean(false);
            MutableBoolean endDateHasExactTime = new MutableBoolean(false);

            Date startDate = tryParseDate(vars.get(curIndex), startDateHasExactTime);
            curIndex++;
            Date endDate = tryParseDate(vars.get(curIndex), endDateHasExactTime);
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
                    startDateHasExactTime.value,
                    endDate,
                    endDateHasExactTime.value,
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
            Date departureDate = tryParseDate(vars.get(curIndex), null);
            curIndex++;

            entries.add(new Ferry(port,
                    targetPort,
                    shipowner,
                    departureDate));
        }

        int borderCustomsCount = Integer.valueOf(vars.get(curIndex));
        curIndex++;

        for (int i = 0; i < borderCustomsCount; i++) {
            MutableBoolean startDateHasExactTime = new MutableBoolean(false);
            MutableBoolean endDateHasExactTime = new MutableBoolean(false);

            Date startDate = tryParseDate(vars.get(curIndex), startDateHasExactTime);
            curIndex++;
            Date endDate = tryParseDate(vars.get(curIndex), endDateHasExactTime);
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

            entries.add(new BorderCustoms(startDate,
                    startDateHasExactTime.value,
                    endDate,
                    endDateHasExactTime.value,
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
            MutableBoolean startDateHasExactTime = new MutableBoolean(false);
            MutableBoolean endDateHasExactTime = new MutableBoolean(false);

            Date startDate = tryParseDate(vars.get(curIndex), startDateHasExactTime);
            curIndex++;
            Date endDate = tryParseDate(vars.get(curIndex), endDateHasExactTime);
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

            entries.add(new FinalCustoms(startDate,
                    startDateHasExactTime.value,
                    endDate,
                    endDateHasExactTime.value,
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

    private Date tryParseDate(String str, MutableBoolean hasExactTime) {
        if( str == null || str.length() == 0 )
            return null;

        DateFormat dateFormatFull = new SimpleDateFormat("yyyy-mm-dd HH:MM:SS");

        try {
            if( hasExactTime != null )
                hasExactTime.value = true;

            return dateFormatFull.parse(str);
        } catch (ParseException e) {
            DateFormat dateFormat = new SimpleDateFormat("yyyy-mm-dd");
            try {
                if( hasExactTime != null )
                    hasExactTime.value = false;

                return dateFormat.parse(str);
            } catch (ParseException e2) {
                Log.e(LOG_TAG, "Could not parse date: " + Util.exceptionToString(e2));
                return null;
            }
        }
    }
}
