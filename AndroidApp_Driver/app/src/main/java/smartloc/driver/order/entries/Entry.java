package smartloc.driver.order.entries;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.order.Order;

public abstract class Entry {
    protected abstract int getLabelId();
    protected String getFirstSectionExtraInfo() { return null; }

    public void addToInterface(StringBuilder sb, boolean compact, Order order) {
        int number = getNumberToShow(order);

        //Title
        sb.append("<div style='background-color: #eaeaea; border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(Util.translate(getLabelId()));

            if( number >= 0 ) {
                sb.append(' ');
                sb.append(Util.translate(R.string.entry_number));
                sb.append(' ');
                sb.append(number);
            }

            String extraInfo = getFirstSectionExtraInfo();
            if( extraInfo != null )
                sb.append(extraInfo);
        }
        sb.append("</div>");
    }

    private int getNumberToShow(Order order) {
        List<Entry> entries = order.getEntries();

        int countSame = 0;
        int myIndex = -1;
        Class myClass = getClass();

        for( int i = 0; i < entries.size(); i++ ) {
            if( entries.get(i) == this ) {
                myIndex = i;
                countSame++;
            }
            else if( entries.get(i).getClass() == myClass )
                countSame++;
        }

        if( countSame <= 1 )
            return -1;

        return myIndex + 1;
    }

    protected String formatDate(Date date, boolean hasExactTime) {
        if( hasExactTime )
            return new SimpleDateFormat("d MMM HH:mm").format(date);
        else
            return new SimpleDateFormat("d MMM").format(date);
    }
}
