package smartloc.truckPhone.features.orders.model;

import javax.inject.Inject;

import lombok.Setter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.Util;

public enum OrderStatus {
    UNKNOWN,
    CURRENT,
    CLOSED,
    FOR_LATER;

    @Inject @Setter
    protected Util util;

    public String translated() {
        switch (this) {
            case CURRENT:
                return util.translate(R.string.Status_Current);
            case CLOSED:
                return util.translate(R.string.Status_Closed);
            case FOR_LATER:
                return util.translate(R.string.Status_ForLater);
            default:
                return util.translate(R.string.Status_Unknown);
        }
    }

    public String colorHtml() {
        switch(this) {
            case CURRENT:
                return "#e0ffe0";
            case CLOSED:
                return "lightgray";
            case FOR_LATER:
                return "#ffe8c9";
            default:
                return "lightgray";
        }
    }
}
