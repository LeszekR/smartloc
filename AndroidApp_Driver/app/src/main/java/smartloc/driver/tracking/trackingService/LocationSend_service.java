package smartloc.driver.tracking.trackingService;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;

import java.util.Timer;
import java.util.TimerTask;

import smartloc.driver.utils.MyLog;

/**
 * Created by Leszek on 2017-09-29.
 * Service sending locations:
 * <p>
 * Locations to be sent are taken from PersistentData, where they are gathered by {@link LocationSender}
 * <p>
 * Sending procedure:
 * 1. creates compressed message from recorded locations,
 * 2. tries to send the compressed message to server via http
 * 3. if http is not accessible then tries every LOCS_SENDING_TRY_HTTP_INTERVAL
 * 4. if after LOCS_SENDING_WAIT_FOR_HTTP minutes http is still inaccessible then sends the locations via sms
 * (5. removes the sent locations from the scheduler if it does not do it - to be checked)
 * <p>
 * When it sends the locations:
 * - default : once LOCS_HISTORY_SENDING_INTERVAL
 * - additional : immediately when the server requests current location
 */
//==================================================================================================
/**
 * Created by dominik on 19.09.17.
 */
public class LocationSend_service extends Service {

    private final static String LOG_TAG = "LocationSend_SERV";

    // Constants
    // times in minutes
    // TODO: make them all global
    private static final int LOCS_SENDING_TRY_HTTP_INTERVAL = 5;
//    private static final int LOCS_HISTORY_SENDING_INTERVAL = 120;
    // TODO: oczekiwanie na http przez zadany poniżej czas - a potem sms
    private static final int LOCS_SENDING_WAIT_FOR_HTTP = 30;


    private final static int INITIAL_DELAY = 1;                     // Opóźnienie wywołania metody (w sekundach)
    private final static int LOCS_HISTORY_SENDING_INTERVAL = 10;    // Powtarzanie wywołania metody (w sekundach)

    private Timer timer;
    private Intent serviceIntent;


    // CONSTRUCTOR
    //==============================================================================================
    public LocationSend_service() {
        timer = new Timer();
        serviceIntent = new Intent(LocationSend_receiver.SECOND_RECEIVER_MESSAGE);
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
        MyLog.d(LOG_TAG, "WYWOŁANO METODĘ ON_CREATE() KLASY SECOND_SERVICE");
        super.onCreate();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MyLog.d(LOG_TAG, "WYWOŁANO METODĘ ON_START_COMMAND() KLASY SECOND_SERVICE");

        super.onStartCommand(intent, flags, startId);

        setTimer();

        return START_STICKY;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onDestroy() {
        MyLog.d(LOG_TAG, "WYWOŁANO METODĘ ON_DESTROY() KLASY SECOND_SERVICE");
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
        }, INITIAL_DELAY * 1000, LOCS_HISTORY_SENDING_INTERVAL * 1000);
    }

    //----------------------------------------------------------------------------------------------
    private void stopTimer() {
        timer.cancel(); // Przerwanie działania Timer i odrzucenie aktualnie wykonywanych działań
        timer.purge(); // Usunięcie wszystkich przerwanych działań z kolejki działań do wykonania
    }
}
