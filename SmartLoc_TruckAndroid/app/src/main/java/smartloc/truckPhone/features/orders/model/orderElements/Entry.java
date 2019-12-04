package smartloc.truckPhone.features.orders.model.orderElements;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import java.util.List;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.features.orders.model.Order;

public abstract class Entry {
    protected abstract int getLabelId();

    @Nullable
    String getFirstSectionExtraInfo() {
        return null;
    }

    public void addToInterface(@NonNull StringBuilder sb, boolean compact, @NonNull Order order) {
        int number = getNumberToShow(order);

        //Title
        sb.append("<div style='background-color: #eaeaea; border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(Util.translate(getLabelId()));

            if (number >= 0) {
                sb.append(' ');
                sb.append(Util.translate(R.string.entry_number));
                sb.append(' ');
                sb.append(number);
            }

            String extraInfo = getFirstSectionExtraInfo();
            if (extraInfo != null)
                sb.append(extraInfo);
        }
        sb.append("</div>");
    }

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
