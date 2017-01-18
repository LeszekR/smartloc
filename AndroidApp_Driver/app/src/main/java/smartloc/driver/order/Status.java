package smartloc.driver.order;

import smartloc.driver.Util;
import smartloc.driver.R;

public enum Status {
    UNKNOWN,
    CURRENT,
    CLOSED,
    FOR_LATER;

    public String translated() {
        int ordinal = ordinal();

        switch(ordinal)
        {
            case 1: return Util.translate(R.string.Status_Current);
            case 2: return Util.translate(R.string.Status_Closed);
            case 3: return Util.translate(R.string.Status_ForLater);
            default: return Util.translate(R.string.Status_Unknown);
        }
    }
}
