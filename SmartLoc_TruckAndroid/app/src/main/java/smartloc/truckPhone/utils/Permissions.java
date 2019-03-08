package smartloc.truckPhone.utils;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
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
    private static final String[] APP_PERMISSIONS = {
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

//        int ungrantedPermissionsCount = 0;
//
//        for (String permission : APP_PERMISSIONS) {
//            if (ContextCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_DENIED)
//                ungrantedPermissionsCount++;
//        }
//
//        if (ungrantedPermissionsCount == 0)
//            return true;
//
//        return false;

        for (String permission : APP_PERMISSIONS)
            if (ContextCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_DENIED)
                return false;

        return true;
    }

    //----------------------------------------------------------------------------------------------
    public static List<String> getUngrantedPermissions(Activity activity) {

        List<String> permissions = new LinkedList<>();

        for (String permission : APP_PERMISSIONS) {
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
