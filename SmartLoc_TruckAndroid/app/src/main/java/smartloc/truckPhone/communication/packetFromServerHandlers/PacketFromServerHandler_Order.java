package smartloc.truckPhone.communication.packetFromServerHandlers;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.utils.MutableBoolean;
import smartloc.truckPhone.utils.MutableFloat;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.activities.AllOrdersActivity;
import smartloc.truckPhone.activities.CurrentOrderActivity;
import smartloc.truckPhone.activities.WebViewActivity;
import smartloc.truckPhone.order.Order;
import smartloc.truckPhone.order.OrderUtility;
import smartloc.truckPhone.order.Status;
import smartloc.truckPhone.order.entries.*;
import smartloc.truckPhone.persistentData.PersistentData;


/**
 * Records new transport order in SharedPreferences. Triggers presenting it on screen.
 */
//==================================================================================================
public class PacketFromServerHandler_Order extends PacketFromServerHandler {


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    /**
     * Records new transport order in SharedPreferences. Triggers presenting it on screen.
     */
    @Override
    public void received(@NonNull List<String> vars) {

        int revision = Integer.valueOf(vars.get(0));

        if (OrderUtility.orderExists(revision))
            return; // just don't do anything if we already have it

        String orderID = vars.get(1);
        String trailerType = vars.get(2);
        String cargo = vars.get(3);
        String loadingRefNo = vars.get(4);
        String extraInfo = vars.get(5);

        List<Entry> entries = new ArrayList<>();

        int loadingsCount = Integer.valueOf(vars.get(6));
        int curIndex = 7;

        for (int i = 0; i < loadingsCount; i++) {
            MutableBoolean startDateHasExactTime = new MutableBoolean(false);
            MutableBoolean endDateHasExactTime = new MutableBoolean(false);
            MutableFloat longitude = new MutableFloat(0f);
            MutableFloat latitude = new MutableFloat(0f);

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
            boolean hasLocation = tryReadLocation(vars.get(curIndex), vars.get(curIndex + 1), longitude, latitude);
            curIndex += 2;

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
                    hasLocation,
                    latitude.value,
                    longitude.value));
        }

        int unloadingsCount = Integer.valueOf(vars.get(curIndex));
        curIndex++;

        for (int i = 0; i < unloadingsCount; i++) {
            MutableBoolean startDateHasExactTime = new MutableBoolean(false);
            MutableBoolean endDateHasExactTime = new MutableBoolean(false);
            MutableFloat longitude = new MutableFloat(0f);
            MutableFloat latitude = new MutableFloat(0f);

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
            boolean hasLocation = tryReadLocation(vars.get(curIndex), vars.get(curIndex + 1), longitude, latitude);
            curIndex += 2;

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
                    hasLocation,
                    latitude.value,
                    longitude.value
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
            MutableFloat longitude = new MutableFloat(0f);
            MutableFloat latitude = new MutableFloat(0f);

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
            boolean hasLocation = tryReadLocation(vars.get(curIndex), vars.get(curIndex + 1), longitude, latitude);
            curIndex += 2;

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
                    hasLocation,
                    latitude.value,
                    longitude.value));
        }

        int finalCustomsCount = Integer.valueOf(vars.get(curIndex));
        curIndex++;

        for (int i = 0; i < finalCustomsCount; i++) {
            MutableBoolean startDateHasExactTime = new MutableBoolean(false);
            MutableBoolean endDateHasExactTime = new MutableBoolean(false);
            MutableFloat longitude = new MutableFloat(0f);
            MutableFloat latitude = new MutableFloat(0f);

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
            boolean hasLocation = tryReadLocation(vars.get(curIndex), vars.get(curIndex + 1), longitude, latitude);
            curIndex += 2;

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
                    hasLocation,
                    latitude.value,
                    longitude.value));
        }

        //Add
        {
            PersistentData data = Main.getInstance().getPersistentData();
            Set<Order> orders = data.getOrders();

            Order newOrder = new Order(revision,
                    orderID,
                    Status.CURRENT,
                    trailerType,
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


    // PRIVATE
    //==============================================================================================
    @Nullable
    private Date tryParseDate(@Nullable String str, @Nullable MutableBoolean hasExactTime) {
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
                MyLog.e(LOG_TAG, "Could not parse date: " + Util.exceptionToString(e2));
                return null;
            }
        }
    }


    //----------------------------------------------------------------------------------------------
    private boolean tryReadLocation(@Nullable String longitudeStr, @Nullable String latitudeStr, @NonNull MutableFloat longitude, @NonNull MutableFloat latitude) {
        if( longitudeStr == null
                || longitudeStr.length() == 0
                || latitudeStr == null
                || latitudeStr.length() == 0 ) {
            longitude.value = 0f;
            latitude.value = 0f;
            return false;
        }

        longitude.value = Float.valueOf(longitudeStr);
        latitude.value = Float.valueOf(latitudeStr);

        return true;
    }
}
