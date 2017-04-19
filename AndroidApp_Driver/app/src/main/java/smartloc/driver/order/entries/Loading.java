package smartloc.driver.order.entries;

import java.util.Date;

import smartloc.driver.R;
import smartloc.driver.Util;

public class Loading extends Entry {
    //Data
    private Date startDate;
    private Date endDate;
    private boolean startHasExactTime;
    private boolean endHasExactTime;

    //Getters
    public Date getStartDate() {
        return startDate;
    }
    public Date getEndDate() {
        return endDate;
    }
    public boolean getStartHasExactTime() {
        return startHasExactTime;
    }
    public boolean getEndHasExactTime() {
        return endHasExactTime;
    }

    public Loading() {
    }

    public Loading(Date startDate, Date endDate, boolean startHasExactTime, boolean endHasExactTime) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.startHasExactTime = startHasExactTime;
        this.endHasExactTime = endHasExactTime;
    }

    @Override
    public void addToInterface(StringBuilder sb) {
        super.addToInterface(sb);

        // TODO
    }
}
