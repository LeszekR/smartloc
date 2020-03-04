package smartloc.truckPhone.info.infoForPhoneUser.view.dialogs;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;
import android.provider.Settings;

import java.net.HttpURLConnection;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.R;
import smartloc.truckPhone.globals.components.activityComponents.BaseActivity;
import smartloc.truckPhone.main.controller.main.Main;


// =================================================================================================
@Singleton
public class Dialogs {

    private static final String GPS_DIALOG_TAG = "gps_dialog_fragment";

    private Main main;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public Dialogs(
            @NonNull Main main) {

        this.main = main;
    }


    // PUBLIC
    // =============================================================================================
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

    //----------------------------------------------------------------------------------------------
    /**
     * Method that is responsible for creating various kinds of dialogs describing locProviderNet errors.
     *
     * @param activity   Activity on which dialog_window will be displayed
     * @param statusCode HTTP status code
     * @param response   Response from the server
     * @return New instance of DlgNotificationFragment
     * @author Dominik Kreński
     * @since 2019-02-15
     */
    public DlgNotificationFragment createNetworkErrorDialog(
            @NonNull Activity activity, int statusCode, @Nullable String response) {

        Resources res = activity.getResources();
        String message = "";
        String title = "";

        title = res.getString(R.string.error_title_network_default_err);

        message = res.getString(R.string.error_label_http_code) + ":   " + statusCode;
        message += "\n\n" + res.getString(R.string.error_label_response_text) + ":   ";

        switch (statusCode) {
            case HttpURLConnection.HTTP_UNAUTHORIZED:
                message += activity.getResources().getString(R.string.error_title_authentication);
                break;
            case HttpURLConnection.HTTP_BAD_REQUEST:
                message += activity.getResources().getString(R.string.error_msg_authentication);
                break;
            case -1:
                message += activity.getResources().getString(R.string.error_msg_network_server_unreachable);
                break;
            default:
                message += activity.getResources().getString(R.string.error_msg_network_default);
        }
        if (response != null)
            message += res.getString(R.string.error_label_msg_from_server) + ":   " + response;

        DlgNotificationFragment fragment = DlgNotificationFragment.newInstance(title, message, null, activity.getResources().getString(R.string.button_ok));
        fragment.setCancelable(false);
        return fragment;
    }

    // ---------------------------------------------------------------------------------------------
    public DlgNotificationFragment makeGpsDialog(@NonNull BaseActivity activity) {
        DlgNotificationFragment gpsDialog = DlgNotificationFragment.newInstance(
                main.getResources().getString(R.string.gps_dialog_title),
                main.getResources().getString(R.string.gps_text_view_text),
                null,
                main.getResources().getString(R.string.gps_ok_button_text)
        );

        gpsDialog.setPositiveButtonListener(v -> {
            gpsDialog.dismiss();

            Intent gpsIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            gpsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(gpsIntent);
        });

        gpsDialog.setCancelable(false);

        gpsDialog.show(activity.getSupportFragmentManager(), GPS_DIALOG_TAG);

        return gpsDialog;
    }

}
