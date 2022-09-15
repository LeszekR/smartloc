package smartloc.truckphone.globals.utils;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.EProblem;


@Singleton
public class Util {

    private final String TAG = "Util";
    private final String LOG_TAG = "Util";

    public final Main main;


    @Inject
    public Util(@NonNull Main main) {
        this.main = main;
    }

    public boolean isArrayEmpty(@Nullable ArrayList arrayList) {
        return arrayList == null || arrayList.isEmpty();
    }

//    @Nullable
//    public ProblemArr extractSharedProblems(
//            @Nullable ProblemArr problems,
//            @NotNull EProblem[] template) {
//
//        if (problems == null)
//            return null;
//
//        final ProblemArr extractedProblems = new ProblemArr();
//        for (EProblem problem : template)
//            if (!problems.contains(problem))
//                extractedProblems.add(problem);
//        return extractedProblems;
//    }

    public String translate(int id) {
        return main.getString(id);
    }

    public void setLocale(String lang) {
        Locale newLocale = new Locale(lang);
        Resources res = main.getResources();
        DisplayMetrics dm = res.getDisplayMetrics();
        Configuration conf = res.getConfiguration();
        conf.locale = newLocale;
        res.updateConfiguration(conf, dm);
    }

    public String getLocale() {
        return main.getResources().getConfiguration().locale.getLanguage();
    }

    public void refreshActivity(Activity activity, int mainViewId, int activityLayoutId) {
        View vg = activity.findViewById(mainViewId);
        vg.invalidate();
        activity.setContentView(activityLayoutId);
    }

    public String exceptionToString(@Nullable Exception e) {
        if (e == null)
            return "null";

        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));

        return e.getMessage() + "\n" + sw.toString();
    }

    public String latitudeToString(float latitude) {
        if (latitude >= 0f)
            return latitude + " °N";
        else
            return (-latitude) + " °S";
    }

    public String longitudeToString(float longitude) {
        if (longitude >= 0f)
            return longitude + " °E";
        else
            return (-longitude) + " °W";
    }

    public void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) main.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(text, text);
        clipboard.setPrimaryClip(clip);
    }


    public boolean stringsSame(@Nullable String a, @Nullable String b) {
        return (a == null) ? (b == null) : a.equals(b);
    }


    public void openPhoneSettings(EPhoneSettings settings) {
        Intent intent = new Intent();

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_NO_HISTORY |
                Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);

        intent.addCategory(Intent.CATEGORY_DEFAULT);

        switch (settings) {
            case NOTIFICATIONS:
            case PERMISSIONS:
                intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.fromParts("package", main.getPackageName(), null));
                break;
            case LOCATION:
                intent.setAction(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                break;
            case MOBILE_DATA:
                intent.setAction(Settings.ACTION_SETTINGS);
                break;
            case ROAMING:
                intent.setAction(Settings.ACTION_DATA_ROAMING_SETTINGS);
                break;
            case WIFI:
                if (Build.VERSION.SDK_INT == 24) {
                    intent.addCategory(Intent.CATEGORY_LAUNCHER);
                    final ComponentName cn = new ComponentName("com.android.settings", "com.android.settings.wifi.WifiSettings");
                    intent.setComponent(cn);
                } else
                    intent.setAction(Settings.ACTION_WIFI_SETTINGS);
                break;
            default:
                throw MException.get(EProdException.UNKNOWN_PERMISSION_REQUIREMENT, TAG);
        }

        main.startActivity(intent);
    }

    private void opeWifiVer24() {
        final Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        final ComponentName cn = new ComponentName("com.android.settings", "com.android.settings.wifi.WifiSettings");
        intent.setComponent(cn);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        main.startActivity(intent);
    }
}
