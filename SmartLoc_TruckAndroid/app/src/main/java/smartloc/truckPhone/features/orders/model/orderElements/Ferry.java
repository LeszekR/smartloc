package smartloc.truckPhone.features.orders.model.orderElements;

import android.support.annotation.NonNull;

import java.util.Date;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.controller.OrderUIUtility;

public class Ferry extends Entry {
    //Data
    private String port;
    private String targetPort;
    private String shipowner;
    private Date departureDate;

    public Ferry(String port,
                     String targetPort,
                     String shipowner,
                     Date departureDate) {
        this.port = port;
        this.targetPort = targetPort;
        this.shipowner = shipowner;
        this.departureDate = departureDate;
    }

    //Getters
    public String getPort() {
        return port;
    }

    public String getTargetPort() {
        return targetPort;
    }

    public String getShipowner() {
        return shipowner;
    }

    public Date getDepartureDate() {
        return departureDate;
    }

    @Override
    public void addToInterface(@NonNull StringBuilder sb, boolean compact, @NonNull Order order) {
        super.addToInterface(sb, compact, order);

        sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(Util.translate(R.string.ferry_from)).append(": ").append(port);

            sb.append("<br/>");
            sb.append(Util.translate(R.string.ferry_to)).append(": ").append(targetPort);

            if( shipowner != null && shipowner.length() > 0 ) {
                sb.append("<br/>");
                sb.append(Util.translate(R.string.shipowner)).append(": ").append(shipowner);
            }
        }
        sb.append("</div>");
    }

    @Override
    protected int getLabelId() {
        return R.string.order_ferry;
    }

    @NonNull
    @Override
    protected String getFirstSectionExtraInfo() {
        if( departureDate == null )
            return "";

        return "<br/>" + OrderUIUtility.formatDate(departureDate, true);
    }
}
