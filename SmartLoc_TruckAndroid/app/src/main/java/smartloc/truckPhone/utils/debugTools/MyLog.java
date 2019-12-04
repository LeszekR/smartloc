package smartloc.truckPhone.utils.debugTools;

import android.util.Log;

import smartloc.truckPhone.utils.debugTools.DebugSettings;

import static smartloc.truckPhone.utils.debugTools.DebugSettings.debugConf;


//==================================================================================================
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
            Log.d(logTag, text);
    }

    //----------------------------------------------------------------------------------------------
    public static void i(String logTag, String text) {
        if (check(logTag))
            Log.i(logTag, text);
    }

    //----------------------------------------------------------------------------------------------
    public static void v(String logTag, String text) {
        if (check(logTag))
            Log.v(logTag, text);
    }

    //----------------------------------------------------------------------------------------------
    public static void e(String logTag, String text) {
        if (check(logTag) || debugConf.get("AllErrors"))
            Log.e(logTag, text);
    }

    //----------------------------------------------------------------------------------------------
    public static void e(String logTag, String text, Exception e) {
        if (check(logTag) || debugConf.get("AllErrors"))
            Log.e(logTag, text, e);
    }


    // PRIVATE
    //==============================================================================================
    private static boolean check(String logTag) {
        if (debugConf.get("Everything"))
            return true;

        Boolean doLog = debugConf.get(logTag);
        return doLog != null && doLog.booleanValue();
    }
}
