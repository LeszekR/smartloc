package smartloc.truckphone.main.controller.requirements;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;

import java.util.LinkedList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.model.ReqsStorage;

import static smartloc.truckphone.globals.configuration.StringConstants.PERMISSIONS_REQUEST_CODE;
import static smartloc.truckphone.globals.utils.UtilStatic.joinStringArraysUnique;


@Singleton
public class Permissions {

    private final Main main;
    private final Config config;
    private final ReqsStorage reqsStorage;

    @Inject
    public Permissions(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull ReqsStorage reqsStorage) {
        this.main = main;
        this.config = config;
        this.reqsStorage = reqsStorage;

//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
//            PHONE_NO_PERMISSIONS_ARR = new String[]{
//                    Manifest.permission.READ_PHONE_NUMBERS,
//                    Manifest.permission.READ_PHONE_STATE,
//                    Manifest.permission.READ_SMS
//            };

    }

    /**
     * NECESSARY PERMISSIONS LISTS
     */
    //=============================================================================================
    public static final String[] APP_PERMISSIONS_REQUIRED_ARR = {
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
//            Manifest.permission.READ_EXTERNAL_STORAGE, // automatically granted with WRITE_EXTERNAL_STORAGE

            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,

            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,

            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS
    };

    private static final String[] NET_PERMISSIONS_ARR = {
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE
    };

    private static final String[] PHONE_PERMISSIONS_ARR = {
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS
    };

    private static final String[] SMS_PERMISSIONS_ARR = {
            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS
    };

    private static final String[] LOCATION_GPS_PERMISSIONS_ARR = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    private static final String[] LOCATION_NET_PERMISSIONS_ARR = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    public static final String[] PHONE_NO_PERMISSIONS_ARR;
    public static final String[] TEST_PERMISSIONS_ALL;

    static {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            PHONE_NO_PERMISSIONS_ARR = new String[]{
                    Manifest.permission.READ_PHONE_NUMBERS,
                    Manifest.permission.READ_PHONE_STATE,
                    Manifest.permission.READ_SMS
            };
        else
            PHONE_NO_PERMISSIONS_ARR = new String[]{
                    Manifest.permission.READ_PHONE_STATE,
                    Manifest.permission.READ_SMS
            };

        TEST_PERMISSIONS_ALL = joinStringArraysUnique(
                APP_PERMISSIONS_REQUIRED_ARR,
                NET_PERMISSIONS_ARR,
                PHONE_PERMISSIONS_ARR,
                SMS_PERMISSIONS_ARR,
                LOCATION_GPS_PERMISSIONS_ARR,
                LOCATION_NET_PERMISSIONS_ARR,
                PHONE_NO_PERMISSIONS_ARR
        );
    }

    // PUBLIC
    //==============================================================================================
    public boolean hasAllPermissions() {
        /*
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

        // Android version 6 and higher
        return hasAllPermissionsInArray(APP_PERMISSIONS_REQUIRED_ARR);
    }

    public boolean hasCameraPermission() {
        return isPermissionGranted(Manifest.permission.CAMERA);
    }

    public boolean hasNetPermissions() {
        return hasAllPermissionsInArray(NET_PERMISSIONS_ARR);
    }

    public boolean hasSmsPermissions() {
        return hasAllPermissionsInArray(SMS_PERMISSIONS_ARR);
    }

    // TODO 9: make sure GPS needs both or just one - and correct this method accordingly
    public boolean hasGpsPermissions() {
        return hasAllPermissionsInArray(LOCATION_GPS_PERMISSIONS_ARR);
    }

    public boolean hasNetLocationPermission() {
        return hasAllPermissionsInArray(LOCATION_NET_PERMISSIONS_ARR);
    }

    public boolean hasFilesPermission() {
        return isPermissionGranted(Manifest.permission.WRITE_EXTERNAL_STORAGE);
//            Manifest.permission.READ_EXTERNAL_STORAGE, // automatically granted with WRITE_EXTERNAL_STORAGE
    }

    public boolean hasPhoneNoPermissions() {
        return hasAnyPermissionsInArray(PHONE_NO_PERMISSIONS_ARR);
    }

    private boolean hasAllPermissionsInArray(String[] permissions) {
        for (String permission : permissions)
            if (!isPermissionGranted(permission))
                return false;
        return true;
    }

    private boolean hasAnyPermissionsInArray(String[] permissions) {
        for (String permission : permissions)
            if (isPermissionGranted(permission))
                return true;
        return false;
    }

    public List<String> getMissingPermissions() {

        List<String> deniedPermissionList = new LinkedList<>();

        for (String permission : APP_PERMISSIONS_REQUIRED_ARR)
//            if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_DENIED)
            if (!isPermissionGranted(permission))
                deniedPermissionList.add(permission);

        return deniedPermissionList;
    }

    public void grantPermissions(@NonNull Activity activity, @NonNull List<String> permissionList) {
//        // Option 1
//        ActivityCompat.requestPermissions(activity,
//                permissionList.toArray(new String[0]),
//                PERMISSIONS_REQUEST_CODE
//        );
        for (String permission : permissionList) {
            // Option 2
            ActivityCompat.requestPermissions(activity, new String[]{permission}, PERMISSIONS_REQUEST_CODE);
            reqsStorage.setPermissionDenied(permission, !isPermissionGranted(permission));
        }
    }

    public boolean isPermissionGranted(String permission) {
        int result;

        if (Build.VERSION.SDK_INT < 23)
            result = ContextCompat.checkSelfPermission(main, permission);
        else
            result = main.checkSelfPermission(permission);

        return result == PackageManager.PERMISSION_GRANTED;
    }
}
