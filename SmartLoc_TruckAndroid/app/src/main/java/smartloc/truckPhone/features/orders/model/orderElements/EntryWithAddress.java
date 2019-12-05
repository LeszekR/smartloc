package smartloc.truckPhone.features.orders.model.orderElements;

import android.support.annotation.NonNull;

import java.util.Date;

import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.controller.OrderUIUtility;
import smartloc.truckPhone.features.orders.model.OrderStatus;

public abstract class EntryWithAddress extends Entry {
    //Data
    private Date startDate;
    private boolean startHasExactTime;
    private Date endDate;
    private boolean endHasExactTime;
    private String company;
    private String city;
    private String code1;
    private String code2;
    private String street;
    private String houseNumber;
    private String apartmentNumber;
    private boolean hasLocation;
    private float latitude;
    private float longitude;

    public EntryWithAddress(Date startDate,
                            boolean startHasExactTime,
                            Date endDate,
                            boolean endHasExactTime,
                            String company,
                            String city,
                            String code1,
                            String code2,
                            String street,
                            String houseNumber,
                            String apartmentNumber,
                            boolean hasLocation,
                            float latitude,
                            float longitude) {
        this.startDate = startDate;
        this.startHasExactTime = startHasExactTime;
        this.endDate = endDate;
        this.endHasExactTime = endHasExactTime;
        this.company = company;
        this.city = city;
        this.code1 = code1;
        this.code2 = code2;
        this.street = street;
        this.houseNumber = houseNumber;
        this.apartmentNumber = apartmentNumber;
        this.hasLocation = hasLocation;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    //Getters
    public Date getStartDate() {
        return startDate;
    }

    public boolean getStartHasExactTime() {
        return startHasExactTime;
    }

    public Date getEndDate() {
        return endDate;
    }

    public boolean getEndHasExactTime() {
        return endHasExactTime;
    }

    public String getCompany() {
        return company;
    }

    public String getCity() {
        return city;
    }

    public String getCode1() {
        return code1;
    }

    public String getCode2() {
        return code2;
    }

    public String getStreet() {
        return street;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    public String getApartmentNumber() {
        return apartmentNumber;
    }

    public boolean getHasLocation() {
        return hasLocation;
    }

    public float getLatitude() {
        return latitude;
    }

    public float getLongitude() {
        return longitude;
    }

    @Override
    public void addToInterface(@NonNull StringBuilder sb, boolean compact, @NonNull Order order) {
        super.addToInterface(sb, compact, order);

        if( !compact ) {
            //Company
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(company);
            }
            sb.append("</div>");
        }

        //Place address
        sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
        {
            //Code
            sb.append(code1);
            if( code2 != null && code2.length() > 0 ) {
                sb.append('-');
                sb.append(code2);
            }

            //City
            sb.append("<br/>");
            sb.append(city);

            if( !compact ) {
                //Street
                sb.append("<br/>");
                sb.append(street);
                sb.append(' ');
                sb.append(houseNumber);
                if (apartmentNumber != null && apartmentNumber.length() > 0) {
                    sb.append('/');
                    sb.append(apartmentNumber);
                }

                //Latitude/longitude
                if( hasLocation ) {
                    boolean hidden = order.getOrderStatus() == OrderStatus.CURRENT && !order.wasRead();
                    sb.append("<br/>");
                    OrderUIUtility.addLatLongBox(sb, latitude, longitude, hidden);
                }
            }
        }
        sb.append("</div>");
    }

    @Override
    protected String getFirstSectionExtraInfo() {
        if( startDate == null && endDate == null )
            return "";

        String str = "<br/>";

        if( startDate != null )
            str += OrderUIUtility.formatDate(startDate, startHasExactTime);

        if( endDate != null ) {
            if( startDate != null )
                str += " - ";

            str += OrderUIUtility.formatDate(endDate, endHasExactTime);
        }

        return str;
    }
}
