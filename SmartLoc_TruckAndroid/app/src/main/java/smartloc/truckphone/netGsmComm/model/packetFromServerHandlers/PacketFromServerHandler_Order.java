package smartloc.truckphone.netGsmComm.model.packetFromServerHandlers;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.globals.components.activityComponents.WebViewActivity;
import smartloc.truckphone.globals.components.model.MutableBoolean;
import smartloc.truckphone.globals.components.model.MutableFloat;
import smartloc.truckphone.features.orders.controller.Orders;
import smartloc.truckphone.features.orders.model.Order;
import smartloc.truckphone.features.orders.model.OrderStatus;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.orders.model.orderElements.BorderCustoms;
import smartloc.truckphone.features.orders.model.orderElements.Entry;
import smartloc.truckphone.features.orders.model.orderElements.Ferry;
import smartloc.truckphone.features.orders.model.orderElements.FinalCustoms;
import smartloc.truckphone.features.orders.model.orderElements.Loading;
import smartloc.truckphone.features.orders.model.orderElements.Unloading;
import smartloc.truckphone.features.orders.view.ActvOrderCurrent;
import smartloc.truckphone.features.orders.view.ActvOrdersAll;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.testTools.MyLog;


/**
 * Records new transport orders in SharedPreferences. Triggers presenting it on screen.
 */
@Singleton
public class PacketFromServerHandler_Order extends PacketFromServerHandler {

    private final Util util;
    private final UtilsTime utilsTime;
    private final OrdersStorage ordersStorage;
    private final Orders orders;

    @Inject
    public PacketFromServerHandler_Order(
            @NonNull Util util,
            @NonNull UtilsTime utilsTime,
            @NonNull OrdersStorage ordersStorage,
            @NonNull Orders orders) {

        this.util = util;
        this.utilsTime = utilsTime;
        this.ordersStorage = ordersStorage;
        this.orders = orders;
    }

    /**
     * Records new transport orders in SharedPreferences. Triggers presenting it on screen.
     */
    @Override
    public void received(@NonNull List<String> vars) {

        int revision = Integer.parseInt(vars.get(0));

        if (orders.orderExists(revision))
            return; // just don't do anything if we already have it

        String orderID = vars.get(1);
        String trailerType = vars.get(2);
        String cargo = vars.get(3);
        String loadingRefNo = vars.get(4);
        String extraInfo = vars.get(5);

        List<Entry> entries = new ArrayList<>();

        int loadingsCount = Integer.parseInt(vars.get(6));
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

        int unloadingsCount = Integer.parseInt(vars.get(curIndex));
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

        int ferriesCount = Integer.parseInt(vars.get(curIndex));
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

        int borderCustomsCount = Integer.parseInt(vars.get(curIndex));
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

        int finalCustomsCount = Integer.parseInt(vars.get(curIndex));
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
            Set<Order> orders = ordersStorage.getOrdersAll(0, utilsTime.nowMillis());

            Order newOrder = new Order(revision,
                    orderID,
                    OrderStatus.CURRENT,
                    trailerType,
                    cargo,
                    loadingRefNo,
                    extraInfo,
                    entries);

            orders.add(newOrder);
            ordersStorage.setOrders(orders);

            WebViewActivity.rebuildWebViewInCurrentActivity(ActvOrdersAll.class);
            WebViewActivity.rebuildWebViewInCurrentActivity(ActvOrderCurrent.class);
        }
    }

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
                MyLog.e(LOG_TAG, "Could not parse date: " + util.exceptionToString(e2));
                return null;
            }
        }
    }

    private boolean tryReadLocation(@Nullable String longitudeStr, @Nullable String latitudeStr, @NonNull MutableFloat longitude, @NonNull MutableFloat latitude) {
        if( longitudeStr == null
                || longitudeStr.length() == 0
                || latitudeStr == null
                || latitudeStr.length() == 0 ) {
            longitude.value = 0f;
            latitude.value = 0f;
            return false;
        }

        longitude.value = Float.parseFloat(longitudeStr);
        latitude.value = Float.parseFloat(latitudeStr);

        return true;
    }
}
