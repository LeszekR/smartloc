package smartloc.truckPhone.features.orders.controller;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.Util;

import java.text.SimpleDateFormat;
import java.util.Date;

public class OrderUIUtility {
    public static String formatDate(Date date, boolean hasExactTime) {
        if (hasExactTime)
            return new SimpleDateFormat("d MMM HH:mm").format(date);
        else
            return new SimpleDateFormat("d MMM").format(date);
    }

    public static void addLatLongBox(StringBuilder sb, float latitude, float longitude, boolean hidden) {
        sb.append("<div style='background-color: lightgray; border: 1px solid gray; margin: 10px;'>");
        {
            sb.append("<table style='width: 100%; text-align: center;'>");
            {
                sb.append("<tr onClick=\"Android.copyLocation(").append(latitude).append(", ").append(longitude).append(");\">");
                {
                    //Latitude
                    sb.append("<td style='width: 50%; border-right: 1px solid gray;'>");
                    {
                        if( hidden )
                            sb.append(Util.translate(R.string.latitude));
                        else
                            sb.append(Util.latitudeToString(latitude));
                    }
                    sb.append("</td>");

                    //Longitude
                    sb.append("<td>");
                    {
                        if( hidden )
                            sb.append(Util.translate(R.string.longitude));
                        else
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
}
