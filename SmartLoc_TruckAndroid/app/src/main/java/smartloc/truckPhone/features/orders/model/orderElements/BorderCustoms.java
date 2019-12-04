package smartloc.truckPhone.features.orders.model.orderElements;

import java.util.Date;

import smartloc.truckPhone.R;

public class BorderCustoms extends EntryWithAddress {
    public BorderCustoms(Date startDate,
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
        super(startDate, startHasExactTime, endDate, endHasExactTime, company, city, code1, code2, street, houseNumber, apartmentNumber, hasLocation, latitude, longitude);
    }

    @Override
    protected int getLabelId() {
        return R.string.order_border_customs;
    }
}
