package smartloc.truckphone.globals.utils;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.regex.Pattern;

import androidx.annotation.NonNull;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;

import static smartloc.truckphone.exceptions.EProdException.INTENT_EXTRA_IS_NULL;

public class UtilStatic {

    // All versions of Android OS:
    // https://developer.android.com/guide/topics/manifest/uses-sdk-element.html?hl=ru

    private static final String TAG = "UtilStatic";


    public static boolean isStringNumeric(@Nullable String str) {
        final Pattern pattern = Pattern.compile("-?\\d+(\\.\\d+)?");
        if (str == null)
            return false;
        return pattern.matcher(str).matches();
    }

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
//                logNamePid(context, "UtilStatic SERVICE DOES NOT EXIST: " + serviceClass.getSimpleName());
//                return false;
//            case 1:
//                logNamePid(context, "UtilStatic SERVICE EXISTS: " + serviceClass.getSimpleName());
//                return true;
//            default:
//                throw MException.get(SERVICE_MULTI_INSTANCES, context.getClass().getSimpleName());
//        }
//    }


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


    /**
     * ANDROID VERSION
     */
    // ==============================================================================================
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


    /**
     * LOG, TOAST
     */
    // ==============================================================================================
    public static final String MY_PULSE = "MY_PULSE";

    public static void logToastNamePid(Context context, String msg) {
        toastNamePid(context, msg);
        logNamePid(context, msg);
    }

    public static void logNamePid(String TAG, String msg) {
        Log.d(makeNamePid(TAG), msg);
    }

    public static void logNamePid(Context context, String msg) {
        Log.d(makeNamePid(context), msg);
    }

    public static void logNamePid(Context context, String TAG, String method) {
        Log.d(makeNamePid(context), TAG + ": " + method);
    }

    public static void logNamePid(Context context, String TAG, String method, String msg) {
        Log.d(makeNamePid(context), TAG + ": " + method + "_" + msg);
    }

    public static void toastNamePid(Context context, String msg) {
        msg = msg + " : " + makeNamePid(context);
        showToast(context, msg);
    }

    public static void toastNamePid(Context context, int resourceId) {
        toastNamePid(context, context.getResources().getString(resourceId));
    }

    public static void showToast(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    public static void showToastLong(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
    }

    public static void showToast(Context context, int resourceId) {
        showToast(context, context.getResources().getString(resourceId));
    }

    @NonNull
    private static String makeNamePid(Context context) {
        return getNameAndPid(context.getClass().getSimpleName());
    }

    private static String makeNamePid(String TAG) {
        return getNameAndPid(TAG);
    }

    private static String getNameAndPid(String name) {
        String pid;
        try {
            pid = String.valueOf(android.os.Process.myPid());
        } catch (Exception e) {
            pid = "UNKNOWN";
        }
        String threadId;
        try {
            threadId = String.valueOf(Thread.currentThread().getId());
        } catch (Exception e) {
            threadId = "UNKNOWN";
        }
        String fullTime = String.valueOf(System.currentTimeMillis());
        String time = fullTime.substring(Math.max(0, fullTime.length() - 5));
//        time = fullTime;
        return MY_PULSE + " " + time + "-" + pid + "[" + threadId + "]: " + name;
    }


    /**
     * MISC
     */
    // ==============================================================================================
    public static void threadSleep(int mSecs) {
        try {
            Thread.sleep(mSecs);
        } catch (InterruptedException e) {
            // Restore interrupt status.
            Thread.currentThread().interrupt();
        }
    }

    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        BigDecimal bd = new BigDecimal(Double.toString(value));
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    @Nullable
    public static String[] joinStringArraysUnique(@Nullable String[]... listOfStringArrays){
//        return joinArraysUnique(listOfStringArrays);

        if (listOfStringArrays == null)
            return null;

        ArrayList<String> arrayList = new ArrayList<>();
        for (String[] stringArr : listOfStringArrays)
            for (String s : stringArr)
                if (!arrayList.contains(s))
                    arrayList.add(s);

        if (arrayList.size() == 0)
            return null;

        String[] problemArray = new String[arrayList.size()];
        for (int i = 0; i < arrayList.size(); i++)
            problemArray[i] = arrayList.get(i);

        return problemArray;
    }

    /** check if app is being tested and with what runner
    * https://stackoverflow.com/questions/6776689/is-it-possible-to-find-out-if-an-android-application-runs-as-part-of-an-instrume
    */
    public static boolean isRobolectricTest() {
        String device = Build.DEVICE;
        String product = Build.PRODUCT;

        if (device == null)
            device = "";

        if (product == null)
            product = "";

        return device.equals("robolectric") && product.equals("robolectric");
    }

    /**
     * Checks if <code>packet</code> is of type <tt>POSITION_REPORT</tt> - which is response to
     * server <tt>singlePositionRequest</tt>.
     * <br><br>
     * If the <tt>Packet</tt> results from server's <tt>singlePositionRequest</tt> and the
     * <tt>Location</tt> is <tt>null</tt> then it makes no sense to send the packet.
     * <br>In such situation {@link MainLoop} should have scheduled
     * <tt>{@link EventReport}-{@link EEventReport#LOCATING_UNAVAILABLE}
     * informing the office that getting
     * fresh location is impossible at the moment.
     *
     * @param packet <tt>{@link PacketToServer}</tt> to check for type
     * @return <tt>true</tt>: packet that should deliver fresh <tt>{@link Position}</tt> to server
     */
    public static boolean isPositionRequest(PacketToServer packet) {
        return packet.getEPacketToServer().equals(EPacketToServer.POSITION_REPORT);
    }

//    @Nullable
//    private static <T> T[] joinArraysUnique(@Nullable T[]... listOfArrays) {
//        if (listOfArrays == null)
//            return null;
//
//        ArrayList<T> arrayList = new ArrayList<>();
//
//        for (T[] stringArr : listOfArrays)
//            for (T s : stringArr)
//                if (!arrayList.contains(s))
//                    arrayList.add(s);
//
//        if (arrayList.size() == 0)
//            return null;
//
//        //noinspection unchecked
//        T[] result = new T[arrayList.size()]{};
//
//        return (T[]) arrayList.toArray();
//    }
}
