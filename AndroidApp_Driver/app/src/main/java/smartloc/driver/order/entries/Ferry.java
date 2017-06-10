package smartloc.driver.order.entries;

import java.util.Date;

import smartloc.driver.R;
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

        //Port
        sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(port);
        }
        sb.append("</div>");

        //Target port
        sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(targetPort);
        }
        sb.append("</div>");

        //Shipowner
        sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(shipowner);
        }
        sb.append("</div>");

        //Departure date
        if( departureDate != null ) {
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(OrderUIUtility.formatDate(departureDate, true));
            }
            sb.append("</div>");
        }
    }

    @Override
    protected int getLabelId() {
        return R.string.order_ferry;
    }
}
