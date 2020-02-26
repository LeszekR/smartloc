package smartloc.truckPhone.components.utils;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import java.math.BigDecimal;
import java.math.RoundingMode;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.exceptions.MException;

import static smartloc.truckPhone.components.exceptions.EProdException.INTENT_EXTRA_IS_NULL;

public class Utils {

    // All versions of Android OS:
    // https://developer.android.com/guide/topics/manifest/uses-sdk-element.html?hl=ru

    private static final String TAG = "Utils";

    public static boolean getIntentBooleanExtra(Intent intent, String key) {
        Bundle extras = intent.getExtras();
        if (extras == null)
            return false;

        Boolean extra = (Boolean) (extras.get(key));
        if (extra == null)
            throw MException.get(INTENT_EXTRA_IS_NULL, TAG, "attempted key: " + key);

        return extra;
    }

    //        public static boolean singleServiceExists(Context context, Class serviceClass) {
//        switch (countServiceInstances(context, serviceClass)) {
//            case 0:
//                logNamePid(context, "Utils SERVICE DOES NOT EXIST: " + serviceClass.getSimpleName());
//                return false;
//            case 1:
//                logNamePid(context, "Utils SERVICE EXISTS: " + serviceClass.getSimpleName());
//                return true;
//            default:
//                throw MException.get(SERVICE_MULTI_INSTANCES, context.getClass().getSimpleName());
//        }
//    }

    // ---------------------------------------------------------------------------------------------
    public static boolean sameClass(Object A, Object B) {
        return getCanonicalClassName(A).equals(getCanonicalClassName(B));
    }

    public static String getCanonicalClassName(Object A) {
        return (A instanceof Class) ?
                ((Class) A).getCanonicalName() :
                A.getClass().getCanonicalName();
    }

    public static String getSimpleClassName(Object A) {
        return (A instanceof Class) ? ((Class) A).getSimpleName() : A.getClass().getSimpleName();
    }


    // ANDROID VERSION
    // =============================================================================================
    public static boolean minVersion_ICE_CREAM_SANDWICH() {
        return minVersion(Build.VERSION_CODES.ICE_CREAM_SANDWICH);
    }

    public static boolean minVersion_JELLY_BEAN() {
        return minVersion(Build.VERSION_CODES.JELLY_BEAN);
    }

    public static boolean minVersion_KITKAT() {
        return minVersion(Build.VERSION_CODES.KITKAT);
    }

    public static boolean minVersion_LOLLIPOP() {
        return minVersion(Build.VERSION_CODES.LOLLIPOP);
    }

    public static boolean minVersion_M() {
        return minVersion(Build.VERSION_CODES.M);
    }

    public static boolean minVersion_N() {
        return minVersion(Build.VERSION_CODES.N);
    }

    public static boolean minVersion_O() {
        return minVersion(Build.VERSION_CODES.O);
    }

    public static boolean minVersion_P() {
        return minVersion(Build.VERSION_CODES.P);
    }

    private static boolean minVersion(int version) {
        return Build.VERSION.SDK_INT >= version;
    }


    // LOG, TOAST
    // =============================================================================================
    public static final String MY_PULSE = "MY_PULSE";

    public static void logToastNamePid(Context context, String msg) {
        toastNamePid(context, msg);
        logNamePid(context, msg);
    }

    // ---------------------------------------------------------------------------------------------
    public static void logNamePid(String TAG, String msg) {
        Log.d(makeNamePid(TAG), msg);
    }

    // ---------------------------------------------------------------------------------------------
    public static void logNamePid(Context context, String msg) {
        Log.d(makeNamePid(context), msg);
    }

    // ---------------------------------------------------------------------------------------------
    public static void logNamePid(Context context, String TAG, String method) {
        Log.d(makeNamePid(context), TAG + ": " + method);
    }

    // ---------------------------------------------------------------------------------------------
    public static void logNamePid(Context context, String TAG, String method, String msg) {
        Log.d(makeNamePid(context), TAG + ": " + method + "_" + msg);
    }

    // ---------------------------------------------------------------------------------------------
    public static void toastNamePid(Context context, String msg) {
        msg = msg + " : " + makeNamePid(context);
        showToast(context, msg);
    }


    // ---------------------------------------------------------------------------------------------
    public static void toastNamePid(Context context, int resourceId) {
        toastNamePid(context, context.getResources().getString(resourceId));
    }

    // ---------------------------------------------------------------------------------------------
    public static void showToast(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    // ---------------------------------------------------------------------------------------------
    public static void showToast(Context context, int resourceId) {
        showToast(context, context.getResources().getString(resourceId));
    }

    // ---------------------------------------------------------------------------------------------
    @NonNull
    private static String makeNamePid(Context context) {
        return getNameAndPid(context.getClass().getSimpleName());
    }

    private static String makeNamePid(String TAG) {
        return getNameAndPid(TAG);
    }

    private static String fullTime;
    private static String time;
    private static String pid;
    private static String threadId;
    private static String getNameAndPid(String name) {
        try {
            pid = String.valueOf(android.os.Process.myPid());
        } catch (Exception e) {
            pid = "UNKNOWN";
        }
        try {
            threadId = String.valueOf(Thread.currentThread().getId());
        } catch (Exception e) {
            threadId = "UNKNOWN";
        }
        fullTime = String.valueOf(System.currentTimeMillis());
        time = fullTime.substring(fullTime.length() - 5);
        return MY_PULSE + " " + time + "-" + pid + "[" + threadId + "]: " + name;
    }


    // MISC
    // =============================================================================================
    public static void threadSleep(int mSecs) {
        try {
            Thread.sleep(mSecs);
        } catch (InterruptedException e) {
            // Restore interrupt status.
            Thread.currentThread().interrupt();
        }
    }

    // ---------------------------------------------------------------------------------------------
    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        BigDecimal bd = new BigDecimal(Double.toString(value));
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
}
