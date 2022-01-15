package smartloc.truckphone.testTools;

import android.util.Log;

import org.jetbrains.annotations.NotNull;

import static java.lang.Thread.currentThread;
import static smartloc.truckphone.testTools.DebugSettings.debugConf;


/**
 * Logs the message if loging of the logTag is enabled in {@link DebugSettings}
 *
 * Created by Leszek on 2017-10-10.
 */
public final class MyLog {

    private volatile static long timeOld = 0;

    // PUBLIC
    //==============================================================================================
    public static synchronized void d(String logTag, String text) {
        if (check(logTag))
            Log.d(logTag + getThreadName(), text);
    }

    public static synchronized void i(String logTag, String text) {
        if (check(logTag))
            Log.i(logTag + getThreadName(), text);
    }

    public static synchronized void v(String logTag, String text) {
        if (check(logTag))
            Log.v(logTag + getThreadName(), text);
    }

    public static synchronized void e(String logTag, String text) {
        if (check(logTag) || debugConf.get("AllErrors"))
            Log.e(logTag + getThreadName(), text);
    }

    public static synchronized void e(String logTag, String text, Exception e) {
        if (check(logTag) || debugConf.get("AllErrors"))
            Log.e(logTag + getThreadName(), text, e);
    }


    // PRIVATE
    //==============================================================================================
    private static boolean check(@NotNull String logTag) {
        if (debugConf.get("Everything"))
            return true;

        Boolean doLog = debugConf.get(logTag);
        return doLog != null && doLog.booleanValue();
    }

    @NotNull
    public static String getThreadName() {
        final String threadName = currentThread().getName();
        final String threadNameShort = cleanThreadName(threadName);
        final long interval = getInterval();
        return " [" + currentThread().getId() + " - " + threadNameShort + " -> " + interval + " ms]";
    }

    private static synchronized long getInterval() {
        final long timeNew = System.currentTimeMillis();
        final long interval = timeOld == 0 ? 0 : timeNew - timeOld;
        timeOld = timeNew;
        return interval;
    }

    public static String cleanThreadName(String threadName) {
        final String[] stringArr = threadName.split("\\.");
        return stringArr[stringArr.length - 1];
    }

    public static String bracedName(Object object) {
        return "[" + cleanName(object) + "]";
    }

    public static String cleanName(Object object) {
        final String[] stringArr = object.getClass().getSimpleName().split("\\.");
        return stringArr[stringArr.length - 1].split("\\$")[0] + "@" + shortHash(object);
    }

    public static String shortHash(Object object) {
        final int hash =  object.hashCode()/* % 10000*/;
        return (hash < 1000 ? "0" : "") + hash;
    }

    public static void logTaskRunner(@NotNull String TAG, @NotNull String msg) {
        if (TAG.equals("TaskRunner"))
            System.out.println(msg);
        else
            d(TAG, msg);
    }
}
