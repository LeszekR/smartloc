package smartloc.truckPhone.features.orders.model;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.Util;

public enum OrderStatus {
    UNKNOWN,
    CURRENT,
    CLOSED,
    FOR_LATER;

    public String translated() {
        switch (this) {
            case CURRENT:
                return Util.translate(R.string.Status_Current);
            case CLOSED:
                return Util.translate(R.string.Status_Closed);
            case FOR_LATER:
                return Util.translate(R.string.Status_ForLater);
            default:
                return Util.translate(R.string.Status_Unknown);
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
