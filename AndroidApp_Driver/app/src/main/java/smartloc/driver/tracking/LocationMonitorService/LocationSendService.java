package smartloc.driver.tracking.LocationMonitorService;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;
import android.util.Log;

import java.util.Timer;
import java.util.TimerTask;

//==================================================================================================
/**
 * Created by dominik on 19.09.17.
 */
public class LocationSendService extends Service {

    private final static String LOG_TAG = "SECOND_SERVICE";

    private final static int DELAY = 1000; // Opóźnienie wywołania metody (w milisekundach)
    private final static int REPEAT_TIME = 10000; // Powtarzanie wywołania metody (w milisekundach)

    private Timer timer;
    private Intent serviceIntent;


    // CONSTRUCTOR
    //==============================================================================================
    public LocationSendService() {
        timer = new Timer();
        serviceIntent = new Intent(LocationSendReceiver.SECOND_RECEIVER_MESSAGE);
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
        Log.d(LOG_TAG, "WYWOŁANO METODĘ ON_CREATE() KLASY SECOND_SERVICE");
        super.onCreate();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(LOG_TAG, "WYWOŁANO METODĘ ON_START_COMMAND() KLASY SECOND_SERVICE");

        super.onStartCommand(intent, flags, startId);

        setTimer();

        return START_STICKY;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onDestroy() {
        Log.d(LOG_TAG, "WYWOŁANO METODĘ ON_DESTROY() KLASY SECOND_SERVICE");
        super.onDestroy();
    }


    // PRIVATE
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
        timer.cancel(); // Przerwanie działania Timer i odrzucenie aktualnie wykonywanych działań
        timer.purge(); // Usunięcie wszystkich przerwanych działań z kolejki działań do wykonania
    }
}
