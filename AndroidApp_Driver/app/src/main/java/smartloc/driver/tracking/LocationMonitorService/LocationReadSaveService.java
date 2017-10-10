package smartloc.driver.tracking.LocationMonitorService;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;
import android.util.Log;

import java.util.Timer;
import java.util.TimerTask;

import smartloc.driver.tracking.LocationSender;


//==================================================================================================
/**
 * Created by dominik on 16.09.17.
 */
public class LocationReadSaveService extends Service {

    // TODO - make them global
    private final static String LOG_TAG = "FIRST_SERVICE";
    private final static int DELAY = 1000;  //Opóźnienie wywołania metody (w milisekundach)
    private final static int REPEAT_TIME = 1000; // Powtarzanie wywołania metody (w milisekundach)

    private Timer timer;
    private Intent serviceIntent;


    // CONSTRUCTOR
    //==============================================================================================
    public LocationReadSaveService() {
        timer = new Timer();
        serviceIntent = new Intent(LocationSender.ACTION_PULSE_SERVER_ALARM);
    }


    // PUBLIC
    //==============================================================================================
    @Override
    @Nullable
    public IBinder onBind(Intent intent) {
        return null;
    }


    // SERVICE
    //==============================================================================================
    @Override
    public void onCreate() {
        Log.d(LOG_TAG, "WYWOŁANO METODĘ ON_CREATE() KLASY FIRST_SERVICE");
//        Log.d(LOG_TAG, "START TIME: " + STARTING_TIMESTAMP + " START LONGITUDE: " + STARTING_LONGITUDE +
//                " START LATITUDE: " + STARTING_LATITUDE);
        super.onCreate();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(LOG_TAG, "WYWOŁANO METODĘ ON_START_COMMAND() KLASY FIRST_SERVICE");
        super.onStartCommand(intent, flags, startId);
        setTimer();
        return START_STICKY;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onDestroy() {
        Log.d(LOG_TAG, "WYWOŁANO METODĘ ON_DESTROY() KLASY FIRST_SERVICE");
        stopTimer();
        super.onDestroy();
    }


    // PUBLIC
    //==============================================================================================
    private void setTimer() {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                sendBroadcast(serviceIntent);
            }
        }, DELAY, REPEAT_TIME);
    }

    //----------------------------------------------------------------------------------------------
    private void stopTimer() {
        timer.cancel();  //przerwanie działania Timer i odrzucenie aktualnie wykonywanego działania
        timer.purge();  // usunięcie wszystkich przerwanych działań z kolejki działań do wykonania
    }
}
