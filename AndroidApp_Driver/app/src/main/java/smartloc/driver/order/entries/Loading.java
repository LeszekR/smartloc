package smartloc.driver.order.entries;

import android.util.Log;
import android.webkit.JavascriptInterface;

import java.util.Date;

import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.order.Order;

public class Loading extends Entry {
    //Data
    private Date startDate;
    private boolean startHasExactTime;
    private Date endDate;
    private boolean endHasExactTime;
    private String placeName;
    private String placeAddress;
    private float latitude;
    private float longitude;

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
    public String getPlaceName() {
        return placeName;
    }
    public String getPlaceAddress() {
        return placeAddress;
    }
    public float getLatitude() {
        return latitude;
    }
    public float getLongitude() {
        return longitude;
    }

    public Loading() {
    }

    public Loading(Date startDate,
                   boolean startHasExactTime,
                   Date endDate,
                   boolean endHasExactTime,
                   String placeName,
                   String placeAddress,
                   float latitude,
                   float longitude) {
        this.startDate = startDate;
        this.startHasExactTime = startHasExactTime;
        this.endDate = endDate;
        this.endHasExactTime = endHasExactTime;
        this.placeName = placeName;
        this.placeAddress = placeAddress;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    @Override
    public void addToInterface(StringBuilder sb, boolean compact, Order order) {
        super.addToInterface(sb, compact, order);

        //Place name
        sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(placeName);
        }
        sb.append("</div>");

        if( !compact ) {
            //Place address
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(placeAddress.replace("\n", "<br/>"));

                sb.append("<br/>");

                //Latitude/longitude
                sb.append("<div style='background-color: lightgray; border: 1px solid gray; margin: 10px;'>");
                {
                    sb.append("<table style='width: 100%; text-align: center;'>");
                    {
                        sb.append("<tr onClick=\"Android.copyLocation(" + latitude + ", " + longitude + ");\">");
                        {
                            //Latitude
                            sb.append("<td style='width: 50%; border-right: 1px solid gray;'>");
                            {
                                sb.append(Util.latitudeToString(latitude));
                            }
                            sb.append("</td>");

                            //Longitude
                            sb.append("<td>");
                            {
                                sb.append(Util.longitudeToString(longitude));
                            }
                            sb.append("</td>");
                        }
                        sb.append("</tr>");
                    }
                    sb.append("</table>");
                }
                sb.append("</div>");
            }
            sb.append("</div>");
        }
    }

    @Override
    protected int getLabelId() {
        return R.string.order_loading;
    }

    @Override
    protected String getFirstSectionExtraInfo() {
        return "<br/>"
                + formatDate(startDate, startHasExactTime)
                + " - "
                + formatDate(endDate, endHasExactTime);
    }

    @JavascriptInterface
    public void test() {
        Log.e("A", "ABC");
    }
}
