package smartloc.driver.order.entries;

import java.util.Date;

import smartloc.driver.R;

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

    @Override
    protected int getLabelId() {
        return R.string.order_ferry;
    }
}
