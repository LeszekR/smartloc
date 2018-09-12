package smartloc.truckPhone.tracking;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.support.v4.app.NotificationCompat;

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.activities.BaseActivity;
import smartloc.truckPhone.activities.MainActivity;
//import smartloc.truckPhone.tracking.trackingService.LocationReadSave_service;
//import smartloc.truckPhone.tracking.trackingService.LocationSend_service;


/**
 * Starts and stops tracking locations and updates TrackingButton accordingly.
 */
//==================================================================================================
public class TrackingOnOff {

    //Constants
    private static final String LOG_TAG = "TrackingOnOff";
    private static final int NOTIFICATION_ID = 1;


    // PUBLIC
    //==============================================================================================
    public static void startTracking() {

        MyLog.i(LOG_TAG, "Starting tracking.");

        Context context = Main.getInstance();

//        Intent locReadSaveIntent = new Intent(context, LocationReadSave_service.class);
//        context.startService(locReadSaveIntent);
//
//        Intent locSendIntent = new Intent(context, LocationSend_service.class);
//        context.startService(locSendIntent);


        // add status bar icon
        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(context)
                .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                .setContentTitle(Util.translate(R.string.app_name));
        Intent resultIntent = new Intent(context, context.getClass());
        PendingIntent resultPendingIntent = PendingIntent.getActivity(
                context,
                0,
                resultIntent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        mBuilder.setContentIntent(resultPendingIntent);
        Notification notification = mBuilder.build();
        notification.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;
        NotificationManager mNotifyMgr = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        mNotifyMgr.notify(NOTIFICATION_ID, notification);

        Main.getInstance().getPersistentData().setTrackingEnabled(true);


        // updating of TrackingButton in GUI
        if(BaseActivity.getCurrentActivity() instanceof MainActivity)
            ((MainActivity)BaseActivity.getCurrentActivity()).updateTrackingButton();
    }

    //----------------------------------------------------------------------------------------------
    public static void stopTracking() {
        MyLog.i(LOG_TAG, "Stopping tracking.");

        Context context = Main.getInstance();

//        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
//        Intent intent = new Intent(LocationReadSave_receiver.ACTION_PULSE_SERVER_ALARM);
//        PendingIntent alarmIntent = PendingIntent.getBroadcast(context, 0, intent, 0);
//        alarmManager.cancel(alarmIntent);

//        Intent intentService = new Intent(context, MonitorLocations_service.class);
//        context.stopService(intentService);

//        Intent locReadSaveIntent = new Intent(context, LocationReadSave_service.class);
//        context.stopService(locReadSaveIntent);
//
//        Intent locSendIntent = new Intent(context, LocationSend_service.class);
//        context.stopService(locSendIntent);

        // remove status bar icon
        ((NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION_ID);

        Main.getInstance().getPersistentData().setTrackingEnabled(false);

        if(BaseActivity.getCurrentActivity() instanceof MainActivity)
            ((MainActivity)BaseActivity.getCurrentActivity()).updateTrackingButton();
    }
}
