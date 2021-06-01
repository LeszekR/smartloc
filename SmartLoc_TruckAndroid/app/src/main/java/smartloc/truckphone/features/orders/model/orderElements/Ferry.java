package smartloc.truckphone.features.orders.model.orderElements;

import java.util.Date;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.orders.controller.OrderUIUtility;
import smartloc.truckphone.features.orders.model.Order;
import smartloc.truckphone.R;

public class Ferry extends Entry {
    
    private final String port;
    private final String targetPort;
    private final String shipowner;
    private final Date departureDate;

    // TODO 9: replace this mock with true, tested implementation - for now this is only a patch to get
    //  DaggerAppGraph created
    @Inject
    protected OrderUIUtility orderUIUtility;

    public Ferry(
                String port,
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
            sb.append(util.translate(R.string.ferry_from)).append(": ").append(port);

            sb.append("<br/>");
            sb.append(util.translate(R.string.ferry_to)).append(": ").append(targetPort);

            if( shipowner != null && shipowner.length() > 0 ) {
                sb.append("<br/>");
                sb.append(util.translate(R.string.shipowner)).append(": ").append(shipowner);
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

        return "<br/>" + orderUIUtility.formatDate(departureDate, true);
    }
}
