package smartloc.truckPhone.utils;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;

// źrodło:
// https://stackoverflow.com/questions/34342816/android-6-0-multiple-permissions

//==================================================================================================
public class Permissions {

    // Constants
    // permissions must match those in AndroidManifest.xml
    private static final String[] REQUIRED_PERMISSIONS = {
            "android.permission.INTERNET",
            "android.permission.ACCESS_NETWORK_STATE",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.READ_PHONE_STATE",
            "android.permission.READ_SMS",
            "android.permission.SEND_SMS",
            "android.permission.CAMERA",
            "android.permission.WRITE_EXTERNAL_STORAGE"
    };

    private static final int REQUEST_CODE = 0;


    // PUBLIC
    //==============================================================================================
    public static void checkPermissions(@NonNull Activity activity) {
        if (!hasPermissions(activity))
            ActivityCompat.requestPermissions(activity, REQUIRED_PERMISSIONS, REQUEST_CODE);
    }


    //----------------------------------------------------------------------------------------------
    public static boolean checkGrantResults(int[] grantResults) {
        for (int i = 0; i < grantResults.length; i++)
            if (grantResults[i] == PackageManager.PERMISSION_DENIED)
                return false;
        return true;
    }

//    public static boolean checkGrantResults(
//            int requestCode,
//            String permissions[],
//            int[] grantResults) {
//
//        switch (requestCode) {
//            case REQUEST_CODE:
//                if (Arrays.asList(grantResults).contains(PackageManager.PERMISSION_DENIED))
//                    return false;
//
//            default:
//                break;
//        }
//
//        return true;
//    }


    // PRIVATE
    //==============================================================================================
    private static boolean hasPermissions(@NonNull Activity activity) {

        for (String permission : REQUIRED_PERMISSIONS) {

            int permissionCheck = ContextCompat.checkSelfPermission(activity, permission);

            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }

        return true;
    }
}
