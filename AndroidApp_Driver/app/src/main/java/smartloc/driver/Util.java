package smartloc.driver;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.telephony.TelephonyManager;
import android.util.DisplayMetrics;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Locale;

public class Util {
    public static String translate(int id) {
        return Main.getInstance().getString(id);
    }

    public static String getPhoneNumber() {
        if( DebugSettings.USE_FAKE_PHONE_NUMBER )
            return DebugSettings.FAKE_PHONE_NUMBER;

        TelephonyManager tMgr = (TelephonyManager) Main.getInstance().getSystemService(Context.TELEPHONY_SERVICE);
        return tMgr.getLine1Number();
    }

    public static void setLocale(String lang) {
        Locale newLocale = new Locale(lang);
        Resources res = Main.getInstance().getResources();
        DisplayMetrics dm = res.getDisplayMetrics();
        Configuration conf = res.getConfiguration();
        conf.locale = newLocale;
        res.updateConfiguration(conf, dm);
    }

    public static boolean isNetworkConnected() {
        ConnectivityManager connMan = (ConnectivityManager)Main.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }

    public static String exceptionToString(Exception e) {
        if( e == null )
            return "null";

        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));

        return e.getMessage() + "\n" + sw.toString();
    }
}
