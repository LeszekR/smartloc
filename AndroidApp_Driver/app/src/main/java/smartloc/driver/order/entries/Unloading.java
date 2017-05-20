package smartloc.driver.order.entries;

import java.util.Date;

import smartloc.driver.R;

public class Unloading extends EntryWithAddress {
    //Data
    private int ferryCount;
    private String port;
    private String targetPort;
    private String shipowner;
    private Date departureDate;

    public Unloading(Date startDate,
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
                     float latitude,
                     float longitude,
                     int ferryCount,
                     String port,
                     String targetPort,
                     String shipowner,
                     Date departureDate) {
        super(startDate, startHasExactTime, endDate, endHasExactTime, company, city, code1, code2, street, houseNumber, apartmentNumber, latitude, longitude);

        this.ferryCount = ferryCount;
        this.port = port;
        this.targetPort = targetPort;
        this.shipowner = shipowner;
        this.departureDate = departureDate;
    }

    public int getFerryCount() {
        return ferryCount;
    }

    @Override
    protected int getLabelId() {
        return R.string.order_unloading;
    }
}
