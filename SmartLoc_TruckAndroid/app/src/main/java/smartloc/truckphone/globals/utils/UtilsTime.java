package smartloc.truckphone.globals.utils;

import org.jetbrains.annotations.Nullable;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import javax.inject.Inject;

public class UtilsTime {

    @Inject
    public UtilsTime() {
    }

    public long nowMillis() {
        return System.currentTimeMillis();
    }

    /**
     * @return current timestamp without time zone - in seconds
     */
    public long currentTimestamp() {
        return System.currentTimeMillis() / 1000;
    }

    public boolean isSameDay(Date date1, Date date2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    public boolean isYesterday(Date date, Util util) {
        Date yesterday = new Date();
        yesterday.setTime(yesterday.getTime() - 1000L * 60L * 60L * 24L);

        return isSameDay(date, yesterday);
    }

    public boolean isToday(Date date, Util util) {
        return isSameDay(date, new Date());
    }

//    public long longCurrTime() {
//        // TODO 9: implement it PROPERLY
//        return Calendar.getInstance().getTimeInMillis() / 1000;
//    }

    //    public long timeToLong(Date date) {
//        return date.getTime();
//    }

//    public Date longToTime(long lDate) {
//        // TODO 9: implement it
//        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
//    }

    public String secondsToTimestampString(long timestampSeconds) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.getDefault())
                .format(new Date(timestampSeconds * 1000L));
    }

    public String stringRoundDaysHrsMinutes(@Nullable Long seconds) {
        if (seconds == null)
            return "";

        final long minute = 60;
        final long hour = minute * 60;
        final long day = hour * 24;

        long minutes = seconds % day % hour / minute;
        long hours = seconds % day / hour;
        long days = seconds / day;

        if (days > 0)
            return days + " days" + ", " + hours + " hours";

        else if (hours > 0)
            return hours + " hours" + ", " + minutes + " minutes";

        else
            return minutes + " minutes";
    }
}
