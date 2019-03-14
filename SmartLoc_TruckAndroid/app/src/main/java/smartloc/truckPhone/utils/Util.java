package smartloc.truckPhone.utils;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.DisplayMetrics;
import android.view.View;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activities.BaseActivity;
import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.dialogs.NotificationDialogFragment;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.tracking.TrackingOnOff;
import smartloc.truckPhone.utils.debugTools.DebugSettings;


//==================================================================================================
public class Util {

//    // ENUM
//    //==============================================================================================
//    enum ENM_ServerAddr {
//        WAN, LAN, EMULATOR
//    }

    // CONSTRUCTOR
    //==============================================================================================
    private Util() {
    }


    // CONSTANTS
    //==============================================================================================
    private static final String LOG_TAG = "Util";

    //----------------------------------------------------------------------------------------------
    public static String translate(int id) {
        return Main.getInstance().getString(id);
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public static String getPhoneNumber() {
        if (DebugSettings.USE_FAKE_PHONE_NUMBER)
            return DebugSettings.FAKE_PHONE_NUMBER;

        PersistentData data = Main.getInstance().getPersistentData();
        return data.getPhoneNumber();
    }

    //----------------------------------------------------------------------------------------------
    public static void setLocale(String lang) {
        Locale newLocale = new Locale(lang);
        Resources res = Main.getInstance().getResources();
        DisplayMetrics dm = res.getDisplayMetrics();
        Configuration conf = res.getConfiguration();
        conf.locale = newLocale;
        res.updateConfiguration(conf, dm);
    }

    //----------------------------------------------------------------------------------------------
    public static String getLocale() {
        Main main = Main.getInstance();
        return main.getResources().getConfiguration().locale.getLanguage();
    }

    //----------------------------------------------------------------------------------------------
    public static void refreshActivity(Activity activity, int mainViewId, int activityLayoutId) {
        View vg = activity.findViewById(mainViewId);
        vg.invalidate();

        activity.setContentView(activityLayoutId);
    }

    //----------------------------------------------------------------------------------------------
    public static boolean isNetworkConnected() {
        ConnectivityManager connMan = (ConnectivityManager) Main.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }

    //----------------------------------------------------------------------------------------------
    public static String exceptionToString(@Nullable Exception e) {
        if (e == null)
            return "null";

        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));

        return e.getMessage() + "\n" + sw.toString();
    }

    //----------------------------------------------------------------------------------------------
    public static String latitudeToString(float latitude) {
        if (latitude >= 0f)
            return latitude + " °N";
        else
            return (-latitude) + " °S";
    }

    //----------------------------------------------------------------------------------------------
    public static String longitudeToString(float longitude) {
        if (longitude >= 0f)
            return longitude + " °E";
        else
            return (-longitude) + " °W";
    }

    //----------------------------------------------------------------------------------------------
    public static void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) Main.getInstance().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(text, text);
        clipboard.setPrimaryClip(clip);
    }

    //----------------------------------------------------------------------------------------------
    public static boolean isSameDay(Date date1, Date date2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    //----------------------------------------------------------------------------------------------
    public static boolean isToday(Date date) {
        return isSameDay(date, new Date());
    }

    //----------------------------------------------------------------------------------------------
    public static boolean isYesterday(Date date) {
        Date yesterday = new Date();
        yesterday.setTime(yesterday.getTime() - 1000L * 60L * 60L * 24L);

        return isSameDay(date, yesterday);
    }

    //----------------------------------------------------------------------------------------------
    public static boolean isGooglePlayServicesAvailable() {
        if (DebugSettings.SKIP_GOOGLE_PLAY_SERVICES_CHECK)
            return true;

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        return googleApiAvailability.isGooglePlayServicesAvailable(Main.getInstance()) == ConnectionResult.SUCCESS;
    }

    //----------------------------------------------------------------------------------------------
    public static void exit() {
        TrackingOnOff.stopTracking();
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(1);
    }

    //----------------------------------------------------------------------------------------------
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis() / 1000;
    }

    //----------------------------------------------------------------------------------------------
    public static void askTurnOnGpsIfShould(@NonNull Activity activity) {

        if (!Main.getInstance().getPersistentData().isTrackingEnabled())
            return;

        if (isGpsOn())
            return;

        NotificationDialogFragment fragment = NotificationDialogFragment.newInstance(
                activity.getResources().getString(R.string.turn_on_gps_title),
                activity.getResources().getString(R.string.turn_on_gps),
                activity.getResources().getString(R.string.turn_on_gps_no),
                activity.getResources().getString(R.string.turn_on_gps_yes)
        );
        fragment.setCancelable(false);
        fragment.setNegativeButtonListener(v -> fragment.dismiss());
        fragment.setPositiveButtonListener(v -> {
            fragment.dismiss();
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            activity.startActivity(intent);
            fragment.show(((BaseActivity) activity).getSupportFragmentManager(), "GPS_FRAGMENT");
        });
    }

    //----------------------------------------------------------------------------------------------
    public static boolean isGpsOn() {
        try {
            return Settings.Secure.getInt(Main.getInstance().getContentResolver(), Settings.Secure.LOCATION_MODE) != 0;
        } catch (Settings.SettingNotFoundException e) {
            MyLog.e(LOG_TAG, "Could not determine if gps is on: " + exceptionToString(e));
            return false;
        }
    }

    //----------------------------------------------------------------------------------------------

    /**
     * Method that is responsible for creating various kinds of dialogs describing network errors.
     *
     * @param activity   Activity on which dialog will be displayed
     * @param statusCode HTTP status code
     * @param response   Response from the server
     * @return New instance of NotificationDialogFragment
     * @author Dominik Kreński
     * @since 2019-02-15
     */
    public static NotificationDialogFragment createNetworkErrorDialog(@NonNull Activity activity, int statusCode, @Nullable String response) {

        String message = "";
        String title = "";

        if (statusCode == HttpURLConnection.HTTP_BAD_REQUEST) {
            if (response != null) {
                title = activity.getResources().getString(R.string.authentication_error_title);
                message = response;
            }
        } else if (statusCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
            title = activity.getResources().getString(R.string.authentication_error_title);
            message = activity.getResources().getString(R.string.authentication_error_message);
            if (Main.getInstance().getPersistentData().hasEverHadPassword())
                message += " " + activity.getResources().getString(R.string.contact_office);

        } else {
            title = activity.getResources().getString(R.string.default_network_error_title);
            message = activity.getResources().getString(R.string.default_network_error_message);
            if (response != null)
                message += "\n\n" + response;

        }

        NotificationDialogFragment fragment = NotificationDialogFragment.newInstance(
                title, message, null, activity.getResources().getString(R.string.button_ok));

        fragment.setCancelable(false);
        return fragment;
    }

    //----------------------------------------------------------------------------------------------
    public static boolean stringsSame(@Nullable String a, @Nullable String b) {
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

//    //----------------------------------------------------------------------------------------------
//    public static String getServerAddress(ENM_ServerAddr server) {
//        String address = null;
//        switch (server) {
//            case LAN:
//                address = DebugSettings.SERVER_LAN_IP;
//                break;
//            case WAN:
//                address = Config.SERVER_IP_WEB;
//                break;
//            case EMULATOR:
//                address = Config.SERVER_IP_EMULATOR;
//                break;
//            default:
//                return null;
//        }
//        return Config.SERVER_URL.replace("***", address);
//    }
}
