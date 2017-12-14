package smartloc.driver.tracking.trackingService;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;

import java.util.Timer;
import java.util.TimerTask;

import smartloc.driver.config.Config;
import smartloc.driver.utils.MyLog;


//==================================================================================================
/**
 * Service recording positions of the phone at intervals set in ALARM_PERIOD_IN_MINUTES.
 * The positions are later retrieved and sent to the SmartLoc server by ... service.
 * TODO utworzyć i dopisać do tego komentarza nazwę - serwis wysyłający pakiety pozycji.
 *
 * Created by dominik on 16.09.17.
 */
//==================================================================================================
public class LocationReadSave_service extends Service {

    private boolean isRunning;


    // TODO - make them global
    private final static String LOG_TAG = "LocationReadSave_SERV";

    //private final static int DELAY_S = 1;  //Opóźnienie wywołania metody (w sekundach)
    //private final static int REPEAT_TIME_S = 1; // Powtarzanie wywołania metody (w sekundach)

    private Timer timer;
    private Intent serviceIntent;


    // CONSTRUCTOR
    //==============================================================================================
    public LocationReadSave_service() {
        timer = new Timer();
        serviceIntent = new Intent(LocationReadSave_receiver.ACTION_PULSE_SERVER_ALARM);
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
    /** Registers action (Intent in PendingIntent) to be periodically performed by this service -
     * action:
     * 1. retrieving current location from Android ...
     * 2. ... and recording it in {@link smartloc.driver.persistentData.PersistentData}.
     * The action will be performed by {@link LocationReadSave_receiver};
     */
    @Override
    public void onCreate() {
        MyLog.d(LOG_TAG, "WYWOŁANO METODĘ ON_CREATE() KLASY FIRST_SERVICE");
        super.onCreate();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MyLog.d(LOG_TAG, "WYWOŁANO METODĘ ON_START_COMMAND() KLASY FIRST_SERVICE");
        super.onStartCommand(intent, flags, startId);
        setTimer();
        return START_STICKY;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onDestroy() {
        MyLog.d(LOG_TAG, "WYWOŁANO METODĘ ON_DESTROY() KLASY FIRST_SERVICE");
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
        }, Config.DELAY_S * 1000, Config.REPEAT_TIME_S * 1000);
    }

    //----------------------------------------------------------------------------------------------
    private void stopTimer() {
        timer.cancel();  //przerwanie działania Timer i odrzucenie aktualnie wykonywanego działania
        timer.purge();  // usunięcie wszystkich przerwanych działań z kolejki działań do wykonania
    }
}
