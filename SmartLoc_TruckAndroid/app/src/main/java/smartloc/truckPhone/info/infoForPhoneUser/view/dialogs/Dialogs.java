package smartloc.truckPhone.info.infoForPhoneUser.view.dialogs;

import android.app.Activity;
import android.content.Intent;
import android.provider.Settings;
import android.support.annotation.NonNull;
import smartloc.truckPhone.R;
import smartloc.truckPhone.components.activityComponents.BaseActivity;

public class Dialogs {

    //----------------------------------------------------------------------------------------------
    public static void askTurnOnGps(@NonNull Activity activity) {
        DlgNotificationFragment fragment = DlgNotificationFragment.newInstance(
                activity.getResources().getString(R.string.turn_on_gps_title),
                activity.getResources().getString(R.string.turn_on_gps),
                activity.getResources().getString(R.string.turn_on_gps_no),
                activity.getResources().getString(R.string.turn_on_gps_yes)
        );
        fragment.setCancelable(false);
        fragment.setNegativeButtonListener(v -> fragment.dismiss());
        fragment.setPositiveButtonListener(v -> {
            fragment.dismiss();
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            activity.startActivity(intent);
        });
        fragment.show(((BaseActivity) activity).getSupportFragmentManager(), "GPS_FRAGMENT");
    }
}
