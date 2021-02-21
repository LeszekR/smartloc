package smartloc.trySome;


/**
 * Created by Leszek on 2017-12-15.
 */

public class PERMISSIONS_EXAMPLE {

//
//    @Override
//    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
//
//        Log.d(TAG, "Permission callback called-------");
//
//        switch (requestCode) {
//
//            case REQUEST_ID_MULTIPLE_PERMISSIONS: {
//
//                // Initialize the map with both permissions
//                Map<String, Integer> perms = new HashMap<>();
//                perms.put(Manifest.permission.SEND_SMS, PackageManager.PERMISSION_GRANTED);
//                perms.put(Manifest.permission.ACCESS_FINE_LOCATION, PackageManager.PERMISSION_GRANTED);
//
//                // Fill with actual results from user
//                if (grantResults.length > 0) {
//                    for (int i = 0; i < permissions.length; i++)
//                        perms.put(permissions[i], grantResults[i]);
//
//                    // Check for both permissions
//                    if (perms.getCompositeTo(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
//                            && perms.getCompositeTo(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
//                        Log.d(TAG, "sms & location services permission granted");
//                        // process the normal flow
//                        //else any one or both the permissions are not granted
//                    }
//
//                    else {
//                        Log.d(TAG, "Some permissions are not granted ask again ");
//
//                        //permission is denied (this is the first time, when "never ask again" is
//                        // not checked) so ask again explaining the usage of permission
//                        // shouldShowRequestPermissionRationale will return true
//                        //show the dialog_window or snackbar saying its necessary and try again otherwise proceed with setup.
//                        boolean demandSms = ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.SEND_SMS);
//                        boolean demandFineLoc = ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION);
//
//                        if (demandSms || demandFineLoc) {
//
//                            showDialogOK("SMS and Location Services Permission required for this app",
//
//                                    new DialogInterface.OnClickListener() {
//                                        @Override
//                                        public void onClick(DialogInterface dialog_window, int which) {
//                                            switch (which) {
//                                                case DialogInterface.BUTTON_POSITIVE:
//                                                    checkAndRequestPermissions();
//                                                    break;
//                                                case DialogInterface.BUTTON_NEGATIVE:
//                                                    // proceed with logic by disabling the related features or quit the app.
//                                                    break;
//                                            }
//                                        }
//                                    });
//                        }
//
//                        //permission is denied (and never ask again is  checked)
//                        //shouldShowRequestPermissionRationale will return false
//                        else {
//                            Toast.makeText(this, "Go to settings and enable permissions", Toast.LENGTH_LONG)
//                                 .show();
//                            //                            //proceed with logic by disabling the related features or quit the app.
//                        }
//                    }
//                }
//            }
//        }
//
//    }
//
//    private void showDialogOK(String message, DialogInterface.OnClickListener okListener) {
//        new AlertDialog.Builder(this)
//                .setMessage(message)
//                .setPositiveButton("button_ok", okListener)
//                .setNegativeButton("button_cancel", okListener)
//                .create()
//                .show();
//    }
}
