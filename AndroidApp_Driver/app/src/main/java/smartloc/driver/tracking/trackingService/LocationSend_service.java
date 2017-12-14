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
 * Service rhytmically sending locations.
 * <br>
 * Locations to be sent are taken from PersistentData, where they are gathered by {@link smartloc.driver.communication.sendReceive.sendReceive.Sender}
 * <p>
 * Sending procedure:
 * <br>1. creates compressed message from recorded locations,
 * <br>2. tries to send the compressed message to server via http
 * <br>3. if http is not accessible then tries every MIN_LOCS_SENDING_TRY_HTTP_INTERVAL
 * <br>4. if after MIN_LOCS_SENDING_WAIT_FOR_HTTP minutes http is still inaccessible then sends the locations via sms
 * <br>(5. removes the sent locations from the scheduler if it does not do it - to be checked)
 * <p>
 * Sending is repeated - every LOCS_SENDING_INTERVAL_S seconds
 * <br>Additional sending - immediately when the server requests current location
 * <p><p>
 * Created by dominik on 19.09.17.
 */

public class LocationSend_service extends Service {

    private final static String LOG_TAG = "LocationSend_SERV";

    // Constants
    // times in minutes
    // TODO: make them all global
    //private static final int MIN_LOCS_SENDING_TRY_HTTP_INTERVAL = 5;
    //    private static final int LOCS_SENDING_INTERVAL_S = 120;
    // TODO: oczekiwanie na http przez zadany poniżej czas - a potem sms
    //private static final int MIN_LOCS_SENDING_WAIT_FOR_HTTP = 30;

    //private final static int INITIAL_DELAY_S = 1;             // Opóźnienie wywołania metody (w sekundach)
    //private final static int LOCS_SENDING_INTERVAL_S = 10;    // Powtarzanie wywołania metody (w sekundach)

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
        MyLog.d(LOG_TAG, "WYWOŁANO METODĘ ON_DESTROY() LOCATION_SEND_SERVICE");
        super.onDestroy();
    }


    // PRIVATE
    //==============================================================================================
    private void setTimer() {
        timer.scheduleAtFixedRate(
                new TimerTask() {
                    @Override
                    public void run() {
                        sendBroadcast(serviceIntent);
                    }
                },
                Config.INITIAL_DELAY_S * 1000,
                Config.LOCS_SENDING_INTERVAL_S * 1000);
    }

    //----------------------------------------------------------------------------------------------
    private void stopTimer() {
        timer.cancel(); // Przerwanie działania Timer i odrzucenie aktualnie wykonywanych działań
        timer.purge(); // Usunięcie wszystkich przerwanych działań z kolejki działań do wykonania
    }
}
