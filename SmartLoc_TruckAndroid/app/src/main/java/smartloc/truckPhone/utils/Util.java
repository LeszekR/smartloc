package smartloc.truckPhone.utils;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.DisplayMetrics;
import android.view.View;
import smartloc.truckPhone.R;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgNotificationFragment;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.utils.debugTools.DebugSettings;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.main.controller.main.Main;


//==================================================================================================
@Singleton
public class Util {

    private final String TAG = "Util";

    private Main main;

    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public Util(
            @NonNull Main main) {

        this.main = main;
    }


    // CONSTANTS
    //==============================================================================================
    private final String LOG_TAG = "Util";

    //----------------------------------------------------------------------------------------------
    public String translate(int id) {
        return main.getString(id);
    }

    //----------------------------------------------------------------------------------------------
    public void setLocale(String lang) {
        Locale newLocale = new Locale(lang);
        Resources res = main.getResources();
        DisplayMetrics dm = res.getDisplayMetrics();
        Configuration conf = res.getConfiguration();
        conf.locale = newLocale;
        res.updateConfiguration(conf, dm);
    }

    //----------------------------------------------------------------------------------------------
    public String getLocale() {
        return main.getResources().getConfiguration().locale.getLanguage();
    }

    //----------------------------------------------------------------------------------------------
    public void refreshActivity(Activity activity, int mainViewId, int activityLayoutId) {
        View vg = activity.findViewById(mainViewId);
        vg.invalidate();
        activity.setContentView(activityLayoutId);
    }

    //----------------------------------------------------------------------------------------------
    public String exceptionToString(@Nullable Exception e) {
        if (e == null)
            return "null";

        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));

        return e.getMessage() + "\n" + sw.toString();
    }

    //----------------------------------------------------------------------------------------------
    public String latitudeToString(float latitude) {
        if (latitude >= 0f)
            return latitude + " °N";
        else
            return (-latitude) + " °S";
    }

    //----------------------------------------------------------------------------------------------
    public String longitudeToString(float longitude) {
        if (longitude >= 0f)
            return longitude + " °E";
        else
            return (-longitude) + " °W";
    }

    //----------------------------------------------------------------------------------------------
    public void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) main.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(text, text);
        clipboard.setPrimaryClip(clip);
    }

    //----------------------------------------------------------------------------------------------
    public boolean isSameDay(Date date1, Date date2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    //----------------------------------------------------------------------------------------------
    public boolean isToday(Date date) {
        return isSameDay(date, new Date());
    }

    //----------------------------------------------------------------------------------------------
    public boolean isYesterday(Date date) {
        Date yesterday = new Date();
        yesterday.setTime(yesterday.getTime() - 1000L * 60L * 60L * 24L);

        return isSameDay(date, yesterday);
    }

    public long timeToLong(Date date) {
        // TODO implement it
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
    }

    public Date longToTime(long lDate) {
        // TODO implement it
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
    }

        //----------------------------------------------------------------------------------------------
    public long longCurrTime () {
        // TODO implement it PROPERLY
        return Calendar.getInstance().getTimeInMillis() / 1000;
    }

    //----------------------------------------------------------------------------------------------
    public long getCurrentTimestamp() {
        return System.currentTimeMillis() / 1000;
    }

    //    //----------------------------------------------------------------------------------------------
//    public boolean isGpsOn() {
//                try {
//            return Settings.Secure.getInt(main.getContentResolver(), Settings.Secure.LOCATION_MODE) != 0;
//        } catch (Settings.SettingNotFoundException e) {
//            MyLog.e(LOG_TAG, "Could not determine if locProviderGps is on: " + exceptionToString(e));
//            return false;
//        }
//    }


    //----------------------------------------------------------------------------------------------
    public boolean stringsSame(@Nullable String a, @Nullable String b) {
        return (a == null) ? (b == null) : a.equals(b);
    }

    //----------------------------------------------------------------------------------------------
    public static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk".equals(Build.PRODUCT);
    }

    public static void openPhoneSettings(PhoneSettings settings) {
        Main main = Main.getInstance();
        Intent intent = new Intent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        switch (settings) {
            case WIFI:
                intent.setAction(Settings.ACTION_WIFI_SETTINGS);
                break;
            case MOBILE_DATA:
                intent.setAction(Settings.ACTION_SETTINGS);
                break;
            case ROAMING:
                intent.setAction(Settings.ACTION_DATA_ROAMING_SETTINGS);
                break;
            case LOCATION:
                intent.setAction(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                break;
            case PERMISSIONS:
            case NOTIFICATIONS:
                intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                Uri uri = Uri.fromParts("package", main.getPackageName(), null);
                intent.setData(uri);
                break;
        }

        main.startActivity(intent);
    }
}
