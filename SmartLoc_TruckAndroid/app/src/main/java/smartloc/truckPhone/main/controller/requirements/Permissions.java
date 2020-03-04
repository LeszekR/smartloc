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

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.main.controller.main.Main;

import static smartloc.truckPhone.globals.configuration.StringConstants.PERMISSIONS_REQUEST_CODE;


//==================================================================================================
// TODO remove all "static"s here
@Singleton
public class Permissions {

    private Main main;
    private Config config;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public Permissions(
            @NonNull Main main,
            @NonNull Config config) {

        this.main = main;
        this.config = config;
    }


    // NECESSARY PERMISSIONS LIST
    //==============================================================================================
    private final String[] APP_PERMISSIONS_ARRAY = {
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
    public boolean checkIfAllPermissionsAreGranted() {

        // ANDROID VERSION LOWER THAN 6 - read in arePermissionsBuildGuaranteed()
        if (arePermissionsBuildGuaranteed())
            return true;

        // Android version 6 and higher
        for (String permission : APP_PERMISSIONS_ARRAY)
            if (!hasPermission(permission))
                return false;

        return true;
    }

    //----------------------------------------------------------------------------------------------
    public boolean hasNetLocationPermission() {
        String[] LOCATION_NET = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };
        return checkMultiplePermissions(LOCATION_NET);
    }

    //----------------------------------------------------------------------------------------------
    // TODO make sure GPS needs both or just one - and correct this method accordingly
    public boolean hasGpsPermission() {
        String[] LOCATION_GPS = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };
        return checkMultiplePermissions(LOCATION_GPS);
//        boolean fine = hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
//        boolean coarse = hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION);
//        return fine || coarse;
    }

    //----------------------------------------------------------------------------------------------
    private boolean checkMultiplePermissions(String[] permissionsArr) {
        for (String permission : permissionsArr)
            if (!hasPermission(permission))
                return true;
        return false;
    }

    //----------------------------------------------------------------------------------------------
    public List<String> getUngrantedPermissions(Context context) {

        List<String> permissions = new LinkedList<>();

        for (String permission : APP_PERMISSIONS_ARRAY) {
            if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_DENIED)
                permissions.add(permission);
        }
        return permissions;
    }

    //----------------------------------------------------------------------------------------------
    public void grantPermissions(@NonNull Activity activity, @NonNull List<String> permissions) {
        ActivityCompat.requestPermissions(activity,
                permissions.toArray(new String[0]),
                PERMISSIONS_REQUEST_CODE
        );
    }


    // PRIVATE
    //==============================================================================================
    private boolean hasPermission(String permisId) {
        return ContextCompat.checkSelfPermission(main, permisId) == PackageManager.PERMISSION_GRANTED;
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
    private boolean arePermissionsBuildGuaranteed() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M;
    }

}
