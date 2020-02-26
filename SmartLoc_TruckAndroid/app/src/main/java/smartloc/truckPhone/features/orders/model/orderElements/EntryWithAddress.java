package smartloc.truckPhone.features.orders.model.orderElements;

import java.util.Date;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import lombok.Getter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.features.orders.controller.OrderUIUtility;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.model.OrderStatus;


// =================================================================================================
public abstract class EntryWithAddress extends Entry {

    //Data
    @Getter private Date startDate;
    @Getter private boolean startHasExactTime;
    @Getter private Date endDate;
    @Getter private boolean endHasExactTime;
    @Getter private String company;
    @Getter private String city;
    @Getter private String code1;
    @Getter private String code2;
    @Getter private String street;
    @Getter private String houseNumber;
    @Getter private String apartmentNumber;
    @Getter private boolean hasLocation;
    @Getter private float latitude;
    @Getter private float longitude;

    // TODO replace this mock with true, tested implementation - for now this is only a patch to get
    //  DaggerAppGraph created
    @Inject
    protected OrderUIUtility orderUIUtility;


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


    // =============================================================================================
    @Override
    public void addToInterface(@NonNull StringBuilder sb, boolean compact, @NonNull Order order) {
        super.addToInterface(sb, compact, order);

        //Company
        if (!compact) {
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            sb.append(company);
            sb.append("</div>");
        }

        //Place address
        sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
        {
            //Code
            sb.append(code1);
            if (code2 != null && code2.length() > 0) {
                sb.append('-');
                sb.append(code2);
            }

            //City
            sb.append("<br/>");
            sb.append(city);

            if (!compact) {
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
                if (hasLocation) {
                    boolean hidden = order.getOrderStatus() == OrderStatus.CURRENT && !order.wasRead();
                    sb.append("<br/>");
                    addLatLongBox(sb, latitude, longitude, hidden);
                }
            }
        }
        sb.append("</div>");
    }


    // ---------------------------------------------------------------------------------------------
    @Override
    protected String getFirstSectionExtraInfo() {
        if (startDate == null && endDate == null)
            return "";

        String str = "<br/>";

        if (startDate != null)
            str += orderUIUtility.formatDate(startDate, startHasExactTime);

        if (endDate != null) {
            if (startDate != null)
                str += " - ";

            str += orderUIUtility.formatDate(endDate, endHasExactTime);
        }

        return str;
    }

    // ---------------------------------------------------------------------------------------------
    // TODO replace with proper Fragment - ?
    public void addLatLongBox(StringBuilder sb, float latitude, float longitude, boolean hidden) {
        sb.append("<div style='background-color: lightgray; border: 1px solid gray; margin: 10px;'>");
        {
            sb.append("<table style='width: 100%; text-align: center;'>");
            {
                sb.append("<tr onClick=\"Android.copyLocation(").append(latitude).append(", ").append(longitude).append(");\">");
                {
                    //Latitude
                    sb.append("<td style='width: 50%; border-right: 1px solid gray;'>");
                    {
                        if (hidden)
                            sb.append(util.translate(R.string.latitude));
                        else
                            sb.append(util.latitudeToString(latitude));
                    }
                    sb.append("</td>");

                    //Longitude
                    sb.append("<td>");
                    {
                        if (hidden)
                            sb.append(util.translate(R.string.longitude));
                        else
                            sb.append(util.longitudeToString(longitude));
                    }
                    sb.append("</td>");
                }
                sb.append("</tr>");
            }
            sb.append("</table>");
        }
        sb.append("</div>");
    }

}
