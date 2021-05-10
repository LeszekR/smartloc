package smartloc.truckphone.exceptions;

import android.util.Log;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;

import static smartloc.truckphone.globals.configuration.StringConstants.MAIN_TAG;

public class MException {
    
    private static final String TAG = "MException";


    // CONSTRUCTORS
    // ==============================================================================================
    public static RuntimeException get(@NotNull Enum<?> iException, String throwerTAG) {
        String msg = makeMsg(iException, throwerTAG);
        logErrorAndShowToast(msg);
        return new RuntimeException(msg);
    }

    public static RuntimeException get(@NotNull Enum<?> iException, String extraMsg, String throwerTAG) {
        String msg = makeMsg(iException, extraMsg, throwerTAG);
        logErrorAndShowToast(msg);
        return new RuntimeException(msg);
    }

    public static RuntimeException get(@NotNull Enum<?> iException, Throwable cause, String throwerTAG) {
        String msg = makeMsg(iException, cause, throwerTAG);
        logErrorAndShowToast(msg);
        return new RuntimeException(msg);
    }

    public static RuntimeException get(@NotNull Enum<?> iException, String extraMsg, Throwable cause, String throwerTAG) {
        String msg = makeMsg(iException, getMsgAndStackTrace(cause), throwerTAG);
        logErrorAndShowToast(msg);
        return new RuntimeException(msg);
    }


    // PRIVATE
    // ==============================================================================================
    private static void logErrorAndShowToast(String msg) {
        Log.e(TAG, msg);
//        UtilStatic.showToastLong(Main.getMainContext(), msg);
//        new AlertDialog.Builder(Main.getMainContext()).setMessage(msg).setPositiveButton("OK", null).show();
    }

    @NonNull
    private static String makeMsg(@NotNull Enum<?> iException, String throwerTAG) {
        return makeTagMsg(throwerTAG,
                getMsg(iException));
    }

    @NonNull
    private static String makeMsg(@NotNull Enum<?> iException, String extraMsg, String throwerTAG) {
        return makeTagMsg(throwerTAG,
                getMsgWithExtra(iException, extraMsg));
    }

    @NonNull
    private static String makeMsg(@NotNull Enum<?> iException, Throwable cause, String throwerTAG) {
        return makeTagMsg(throwerTAG,
                getMsgAndStackTrace(cause));
    }

    @NonNull
    private static String makeTagMsg(String throwerTAG, String msg) {
        return MAIN_TAG + ": " + throwerTAG + ": " + msg;
    }

    @NonNull
    private static String getMsg(Enum<?> iException) {
        IException iExcept = (IException)iException;
        return iException.name() + " (" + iExcept.getMessage() + ")";
    }

    @NonNull
    private static String getMsgWithExtra(Enum<?> iException, String extraMsg) {
        return getMsg(iException) + " => " + extraMsg;
    }

    @NonNull
    private static String getMsgAndStackTrace(Throwable cause) {
        StringBuilder sb = new StringBuilder();
        sb.append(cause.getMessage());
        sb.append("\n");
        for (StackTraceElement callName : cause.getStackTrace()) {
            sb.append(callName.toString());
            sb.append("\n");
        }
        return sb.toString();
    }
}
