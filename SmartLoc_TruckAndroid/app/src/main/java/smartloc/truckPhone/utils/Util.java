package smartloc.truckPhone.utils;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.View;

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
import smartloc.truckPhone.R;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgNotificationFragment;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.utils.debugTools.DebugSettings;


//==================================================================================================
@Singleton
public class Util {

    private final String TAG = "Util";

//    // ENUM
//    //==============================================================================================
//    enum ENM_ServerAddr {
//        WAN, LAN, EMULATOR
//    }

    private Main main;
    private LocReadSave locReadSave;
    private ReqsStorage reqsStorage;

    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public Util(
            @NonNull Main main,
            @NonNull LocReadSave locReadSave,
            @NonNull ReqsStorage reqsStorage) {

        this.locReadSave = locReadSave;
        this.reqsStorage = reqsStorage;
    }


    // CONSTANTS
    //==============================================================================================
    private final String LOG_TAG = "Util";

    //----------------------------------------------------------------------------------------------
    public String translate(int id) {
        return main.getString(id);
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public String getPhoneNumber() {
        if (DebugSettings.USE_FAKE_PHONE_NUMBER)
            return DebugSettings.FAKE_PHONE_NUMBER;

        return reqsStorage.getPhoneNo();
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

    public long longCurrTime () {
        // TODO implement it PROPERLY
        return Calendar.getInstance().getTimeInMillis() / 1000;
    }

    //    //----------------------------------------------------------------------------------------------
//    public void exitOld() {
//        LocReadSave.saveCurrentLocation();
//        LocActivator.disableTracking();
//        android.os.Process.killProcess(apndroid.os.Process.myPid());
//        System.exitWithLocationSave(1);
//    }

    //----------------------------------------------------------------------------------------------
    public void exitWithLocationSave(Activity activity) {
        locReadSave.saveCurrentLocation();
//        LocActivator.disableTracking();
        activity.finish();
//        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(1);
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

    /**
     * Method that is responsible for creating various kinds of dialogs describing locProviderNet errors.
     *
     * @param activity   Activity on which dialog_window will be displayed
     * @param statusCode HTTP status code
     * @param response   Response from the server
     * @return New instance of DlgNotificationFragment
     * @author Dominik Kreński
     * @since 2019-02-15
     */
    public DlgNotificationFragment createNetworkErrorDialog(@NonNull Activity activity, int statusCode, @Nullable String response) {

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

        DlgNotificationFragment fragment = DlgNotificationFragment.newInstance(title, message, null, activity.getResources().getString(R.string.button_ok));
        fragment.setCancelable(false);
        return fragment;
    }

    //----------------------------------------------------------------------------------------------
    public boolean stringsSame(@Nullable String a, @Nullable String b) {
        return (a == null) ? (b == null) : a.equals(b);
    }

    //----------------------------------------------------------------------------------------------
    public boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk".equals(Build.PRODUCT);
    }
}
