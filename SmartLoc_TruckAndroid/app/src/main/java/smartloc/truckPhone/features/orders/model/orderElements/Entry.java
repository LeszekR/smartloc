package smartloc.truckPhone.features.orders.model.orderElements;

import java.util.List;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.R;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.utils.Util;


// =================================================================================================
public abstract class Entry {

    @Inject
    protected Util util;


    // ABSTRACT
    // =============================================================================================
    protected abstract int getLabelId();


    // PUBLIC
    // =============================================================================================
    @Nullable
    String getFirstSectionExtraInfo() {
        return null;
    }


    // ---------------------------------------------------------------------------------------------
    public void addToInterface(@NonNull StringBuilder sb, boolean compact, @NonNull Order order) {
        int number = getNumberToShow(order);

        //Title
        sb.append("<div style='background-color: #eaeaea; border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(util.translate(getLabelId()));

            if (number >= 0) {
                sb.append(' ');
                sb.append(util.translate(R.string.entry_number));
                sb.append(' ');
                sb.append(number);
            }

            String extraInfo = getFirstSectionExtraInfo();
            if (extraInfo != null)
                sb.append(extraInfo);
        }
        sb.append("</div>");
    }

    // ---------------------------------------------------------------------------------------------
    private int getNumberToShow(Order order) {
        List<Entry> entries = order.getEntries();

        int countSame = 0;
        int myIndex = -1;
        Class myClass = getClass();

        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i) == this) {
                myIndex = countSame;
                countSame++;
            } else if (entries.get(i).getClass() == myClass)
                countSame++;
        }

        if (countSame <= 1)
            return -1;

        return myIndex + 1;
    }
}
