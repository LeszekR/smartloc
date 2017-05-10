package smartloc.driver;

import android.content.ClipData;
import android.content.ClipboardManager;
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

import smartloc.driver.persistentData.PersistentData;

public class Util {
    public static String translate(int id) {
        return Main.getInstance().getString(id);
    }

    public static String getPhoneNumber() {
        if (DebugSettings.USE_FAKE_PHONE_NUMBER)
            return DebugSettings.FAKE_PHONE_NUMBER;

        PersistentData data = Main.getInstance().getPersistentData();
        return data.getPhoneNumber();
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
        ConnectivityManager connMan = (ConnectivityManager) Main.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }

    public static String exceptionToString(Exception e) {
        if (e == null)
            return "null";

        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));

        return e.getMessage() + "\n" + sw.toString();
    }

    public static String latitudeToString(float latitude) {
        if (latitude >= 0f)
            return latitude + " °N";
        else
            return (-latitude) + " °S";
    }

    public static String longitudeToString(float longitude) {
        if (longitude >= 0f)
            return longitude + " °E";
        else
            return (-longitude) + " °W";
    }

    public static void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) Main.getInstance().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(text, text);
        clipboard.setPrimaryClip(clip);
    }
}
