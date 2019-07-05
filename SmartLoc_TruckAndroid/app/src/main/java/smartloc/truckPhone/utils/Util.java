package smartloc.truckPhone.utils;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.Toast;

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
import smartloc.truckPhone.activities.ExitActivity;
import smartloc.truckPhone.dialogs.NotificationDialogFragment;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.tracking.LocationReadSave;
import smartloc.truckPhone.tracking.TrackingOnOff;
import smartloc.truckPhone.utils.debugTools.DebugSettings;

import static android.content.Context.LOCATION_SERVICE;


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

//    //----------------------------------------------------------------------------------------------
//    public static void exitOld() {
//        LocationReadSave.saveCurrentLocation();
//        TrackingOnOff.disableTracking();
//        android.os.Process.killProcess(android.os.Process.myPid());
//        System.exitWithLocationSave(1);
//    }

    //----------------------------------------------------------------------------------------------
    public static void exitWithLocationSave(@NonNull Activity activity) {
        LocationReadSave.saveCurrentLocation();
//        TrackingOnOff.disableTracking();
        //==================================================
        // Commented out by Dominik
        //activity.finish();
        //==================================================
//        android.os.Process.killProcess(android.os.Process.myPid());

        //=================================================
        // Commented out by Dominik
        //System.exit(1);
        //=================================================

        //============= Added by Dominik on 05/07/2019 ==========================
        if (Build.VERSION.SDK_INT >= 21) {
            activity.finishAndRemoveTask();
        } else if (Build.VERSION.SDK_INT >= 16 && Build.VERSION.SDK_INT < 21) {
            activity.finishAffinity();
        } else {
            ExitActivity.exit(activity);
        }
        //=======================================================================
    }

    //----------------------------------------------------------------------------------------------
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis() / 1000;
    }

    //----------------------------------------------------------------------------------------------
    public static void askTurnOnGps(@NonNull Activity activity) {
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
        });
        fragment.show(((BaseActivity) activity).getSupportFragmentManager(), "GPS_FRAGMENT");
    }

//    //----------------------------------------------------------------------------------------------
//    public static boolean isGpsOn() {
//                try {
//            return Settings.Secure.getInt(Main.getInstance().getContentResolver(), Settings.Secure.LOCATION_MODE) != 0;
//        } catch (Settings.SettingNotFoundException e) {
//            MyLog.e(LOG_TAG, "Could not determine if gps is on: " + exceptionToString(e));
//            return false;
//        }
//    }

    //----------------------------------------------------------------------------------------------

    /**
     * Method that is responsible for creating various kinds of dialogs describing network errors.
     *
     * @param activity   Activity on which dialog_window will be displayed
     * @param statusCode HTTP status code
     * @param response   Response from the server
     * @return New instance of NotificationDialogFragment
     * @author Dominik Kreński
     * @since 2019-02-15
     */
    public static NotificationDialogFragment createNetworkErrorDialog(@NonNull Activity activity, int statusCode, @Nullable String response) {

        Resources res = activity.getResources();
        String message = "";
        String title = "";

        title = res.getString(R.string.error_title_network_default_err);

        message = res.getString(R.string.error_label_http_code) + ":   " + statusCode;
        message += "\n\n" + res.getString(R.string.error_label_response_text) + ":   ";

        switch (statusCode) {
            case HttpURLConnection.HTTP_UNAUTHORIZED:
                message += activity.getResources().getString(R.string.error_title_authentication);
                break;
            case HttpURLConnection.HTTP_BAD_REQUEST:
                message += activity.getResources().getString(R.string.error_msg_authentication);
                break;
            case -1:
                message += activity.getResources().getString(R.string.error_msg_network_server_unreachable);
                break;
            default:
                message += activity.getResources().getString(R.string.error_msg_network_default);
        }
        if (response != null)
            message += res.getString(R.string.error_label_msg_from_server) + ":   " + response;

        NotificationDialogFragment fragment = NotificationDialogFragment.newInstance(title, message, null, activity.getResources().getString(R.string.button_ok));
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

    public static boolean checkIfGpsIsWorking(@NonNull Context context) {
        LocationManager locationManager = (LocationManager)context.getSystemService(context.LOCATION_SERVICE);

        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Toast.makeText(context, "GPS is enabled", Toast.LENGTH_LONG).show();
            return true;
        } else {
            Toast.makeText(context, "GPS is disabled", Toast.LENGTH_LONG).show();
        }

        return false;

    }
}
