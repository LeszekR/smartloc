package smartloc.truckphone.testTools;

import android.util.Log;

import org.jetbrains.annotations.NotNull;

import static smartloc.truckphone.testTools.DebugSettings.debugConf;


/**
 * Logs the message if loging of the logTag is enabled in {@link DebugSettings}
 *
 * Created by Leszek on 2017-10-10.
 */
public final class MyLog {


    // PUBLIC
    //==============================================================================================
    public static void d(String logTag, String text) {
        if (check(logTag))
            Log.d(logTag + getThreadName(), text);
    }

    public static void i(String logTag, String text) {
        if (check(logTag))
            Log.i(logTag + getThreadName(), text);
    }

    public static void v(String logTag, String text) {
        if (check(logTag))
            Log.v(logTag + getThreadName(), text);
    }

    public static void e(String logTag, String text) {
        if (check(logTag) || debugConf.get("AllErrors"))
            Log.e(logTag + getThreadName(), text);
    }

    public static void e(String logTag, String text, Exception e) {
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
    private static String getThreadName() {
        final String threadName = Thread.currentThread().getName();
//        int stringStart = Math.max(threadName.length() - 50, 0);
//        final String threadNameShort = threadName.substring(stringStart);
        final String[] stringArr = threadName.split("\\.");
        final String threadNameShort = stringArr[stringArr.length - 1];
        return " [" + Thread.currentThread().getId() + " - " + threadNameShort + "]";
    }
}
