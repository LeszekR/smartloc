package com.zarzur.exception;

import android.util.Log;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;
import lombok.Setter;
import lombok.extern.log4j.Log4j;

@Log4j
public class MException {
    
    private static final String TAG = "MException";
    @Setter private static String MAIN_TAG = null;


    public static RuntimeException get(@NotNull Enum iException, String throwerTAG) {
        String msg = makeMsg(iException, throwerTAG);
        Log.e(TAG, msg);
        return new RuntimeException(msg);
    }

    public static RuntimeException get(@NotNull Enum iException, String extraMsg, String throwerTAG) {
        String msg = makeMsg(iException, extraMsg, throwerTAG);
        Log.e(TAG, msg);
        return new RuntimeException(msg);
    }

    public static RuntimeException get(@NotNull Enum iException, Throwable cause, String throwerTAG) {
        String msg = makeMsg(iException, cause, throwerTAG);
        Log.e(TAG, msg);
        return new RuntimeException(msg);
    }

    public static RuntimeException get(@NotNull Enum iException, String extraMsg, Throwable cause, String throwerTAG) {
        String msg = makeMsg(iException, getMsgAndStackTrace(cause), throwerTAG);
        Log.e(TAG, msg);
        return new RuntimeException(msg);
    }


    // PRIVATE
    // =============================================================================================
    @NonNull
    private static String makeMsg(@NotNull Enum iException, String throwerTAG) {
        return makeTagMsg(throwerTAG,
                getMsg(iException));
    }

    @NonNull
    private static String makeMsg(@NotNull Enum iException, String extraMsg, String throwerTAG) {
        return makeTagMsg(throwerTAG,
                getMsgWithExtra(iException, extraMsg));
    }

    @NonNull
    private static String makeMsg(@NotNull Enum iException, Throwable cause, String throwerTAG) {
        return makeTagMsg(throwerTAG,
                getMsgAndStackTrace(cause));
    }

    @NonNull
    private static String makeMsg(@NotNull Enum iException, String extraMsg, Throwable cause, String throwerTAG) {
        return makeTagMsg(throwerTAG,
                getMsgWithExtra(iException, extraMsg) + "\n" + getMsgAndStackTrace(cause));
    }


    @NonNull
    private static String makeTagMsg(String throwerTAG, String msg) {
        return getMainTag() + ": " + throwerTAG + ": " + msg;
    }

    @NonNull
    private static String getMsgWithExtra(Enum iException, String extraMsg) {
        return getMsg(iException) + " => " + extraMsg;
    }

    @NonNull
    private static String getMsg(Enum iException) {
        IException iExcept = (IException)iException;
        return iException.name() + " (" + iExcept.getMessage() + ")";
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

    private static String getMainTag() throws RuntimeException {
        if (MAIN_TAG == null)
            throw new RuntimeException(
                    "zarzur-exception.MException error - MAIN_TAG has not been set\n" +
                    "Set it to your app's name.");
        return MAIN_TAG;
    }
}
