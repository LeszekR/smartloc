package smartloc.driver.order.entries;

import java.util.Date;
import android.widget.TextView;

public class Loading extends Entry {
    private Date startDate;
    private Date endDate;
    private boolean startHasExactTime;
    private boolean endHasExactTime;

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

    @Override
    public void AddToInterface(TextView textView) {
    }
}
