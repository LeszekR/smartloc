package smartloc.truckPhone.utils;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;

import java.util.LinkedList;
import java.util.List;

import smartloc.truckPhone.config.Config;


//==================================================================================================
public class Permissions {


    // CONSTRUCTOR
    //==============================================================================================
    private Permissions() {
    }


    // NECESSARY PERMISSIONS LIST
    //==============================================================================================
    private static final String[] APP_PERMISSIONS_ARRAY = {
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CAMERA,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
    };

    // PUBLIC
    //==============================================================================================
    public static boolean checkIfAllPermissionsAreGranted(Activity activity) {

        /**
         * ANDROID VERSION LOWER THAN 6
         * "Beginning with Android 6.0 (API level 23), users grant and revoke app permissions 
         * at run time, instead of doing so when they install the app. [...]
         * Prior to Android 6.0, you could reasonably assume that if your app is running at all, 
         * it has all the permissions it declares in the app manifest." 
         * source:
         * https://developer.android.com/training/permissions/usage-notes
         */
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M)
            return true;

        // Android version 6 and above
        for (String permission : APP_PERMISSIONS_ARRAY)
            if (ContextCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_DENIED)
                return false;

        return true;
    }

    //----------------------------------------------------------------------------------------------
    public static List<String> getUngrantedPermissions(Activity activity) {

        List<String> permissions = new LinkedList<>();

        for (String permission : APP_PERMISSIONS_ARRAY) {
            if (ContextCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_DENIED)
                permissions.add(permission);
        }
        return permissions;
    }

    //----------------------------------------------------------------------------------------------
    public static void grantPermissions(Activity activity, List<String> permissions) {
        ActivityCompat.requestPermissions(activity,
                permissions.toArray(new String[permissions.size()]),
                Config.PERMISSIONS_REQUEST_CODE
        );
    }
}
