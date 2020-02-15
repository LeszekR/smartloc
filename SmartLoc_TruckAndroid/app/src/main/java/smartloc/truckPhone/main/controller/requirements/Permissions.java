package smartloc.truckPhone.main.controller.requirements;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import java.util.LinkedList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.model.AppState;


//==================================================================================================
@Singleton
public class Permissions {

    protected AppState appState;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public Permissions(AppState appState) {
        this.appState = appState;
    }


    // NECESSARY PERMISSIONS LIST
    //==============================================================================================
    private static final String[] APP_PERMISSIONS_ARRAY = {
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,

            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,

            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,

            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS,

            Manifest.permission.CAMERA
    };

    // PUBLIC
    //==============================================================================================
    public static boolean checkIfAllPermissionsAreGranted(Context context) {

        // ANDROID VERSION LOWER THAN 6 - read in arePermissionsBuildGuaranteed()
        if (arePermissionsBuildGuaranteed())
            return true;

        // Android version 6 and higher
        for (String permission : APP_PERMISSIONS_ARRAY)
                if (!hasPermission(context, permission))
                return false;

        return true;
    }

    //----------------------------------------------------------------------------------------------
    public boolean checkLocationPermissions(Context context) {

        // ANDROID VERSION LOWER THAN 6 - read in arePermissionsBuildGuaranteed()
        if (arePermissionsBuildGuaranteed())
            return true;


        // If GPS is off we will need locProviderNet to provide our location
        if (!appState.isGpsOn()) {
            String[] NETWORK_PERMISSIONS_ARRAY = {
                    Manifest.permission.INTERNET,
                    Manifest.permission.ACCESS_NETWORK_STATE
            };
            if (checkMultiplePermissions(context, NETWORK_PERMISSIONS_ARRAY))
                return false;
        }

        // Check location access permissions
        return hasLocationPermission(context);
    }

    //----------------------------------------------------------------------------------------------
    private static boolean hasLocationPermission(Context context) {
        boolean fine = hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
        boolean coarse = hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION);
        return fine || coarse;
    }

    //----------------------------------------------------------------------------------------------
    private static boolean checkMultiplePermissions(Context context, String[] permissionsArr) {
        for (String permission : permissionsArr)
            if (!hasPermission(context, permission))
                return true;
        return false;
    }

    //----------------------------------------------------------------------------------------------
    public static List<String> getUngrantedPermissions(Context context) {

        List<String> permissions = new LinkedList<>();

        for (String permission : APP_PERMISSIONS_ARRAY) {
            if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_DENIED)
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


    // PRIVATE
    //==============================================================================================
    private static boolean hasPermission(Context context, String permisId) {
        return ContextCompat.checkSelfPermission(context, permisId) == PackageManager.PERMISSION_GRANTED;
    }

    //----------------------------------------------------------------------------------------------

    /**
     * ANDROID VERSION LOWER THAN 6
     * "Beginning with Android 6.0 (API level 23), users grant and revoke app permissions
     * at run time, instead of doing so when they install the app. [...]
     * Prior to Android 6.0, you could reasonably assume that if your app is running at all,
     * it has all the permissions it declares in the app manifest."
     * source:
     * https://developer.android.com/training/permissions/usage-notes
     */
    private static boolean arePermissionsBuildGuaranteed() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M;
    }

}
