package smartloc.driver.order.entries;

import java.util.Date;

import smartloc.driver.R;
import smartloc.driver.utils.Util;
import smartloc.driver.order.Order;
import smartloc.driver.order.OrderUIUtility;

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
    public void addToInterface(StringBuilder sb, boolean compact, Order order) {
        super.addToInterface(sb, compact, order);

        sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(Util.translate(R.string.ferry_from) + ": " + port);

            sb.append("<br/>");
            sb.append(Util.translate(R.string.ferry_to) + ": " + targetPort);

            if( shipowner != null && shipowner.length() > 0 ) {
                sb.append("<br/>");
                sb.append(Util.translate(R.string.shipowner) + ": " + shipowner);
            }
        }
        sb.append("</div>");
    }

    @Override
    protected int getLabelId() {
        return R.string.order_ferry;
    }

    @Override
    protected String getFirstSectionExtraInfo() {
        if( departureDate == null )
            return "";

        return "<br/>" + OrderUIUtility.formatDate(departureDate, true);
    }
}
