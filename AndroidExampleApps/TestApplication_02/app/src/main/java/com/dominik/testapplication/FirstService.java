package com.dominik.testapplication;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;
import android.util.Log;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Created by dominik on 16.09.17.
 */
public class FirstService extends Service {

    private final static String LOG_TAG = "FIRST_SERVICE";
    private final static int DELAY = 1000;  //Opóźnienie wywołania metody (w milisekundach)
    private final static int REPEAT_TIME = 1000; // Powtarzanie wywołania metody (w milisekundach)

    public static long STARTING_TIMESTAMP;
    public static double STARTING_LONGITUDE;
    public static double STARTING_LATITUDE;

    private Timer timer;
    private Intent serviceIntent;

    static {
        STARTING_TIMESTAMP = Util.getCurrentTime();
        STARTING_LONGITUDE = Util.generateStartingLongitude();
        STARTING_LATITUDE = Util.generateStartingLatitude();
    }

    public FirstService() {
        timer = new Timer();
        serviceIntent = new Intent(FirstReceiver.FIRST_RECEIVER_MESSAGE);
    }

    @Override
    @Nullable
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        Log.d(LOG_TAG, "WYWOŁANO METODĘ ON_CREATE() KLASY FIRST_SERVICE");
        Log.d(LOG_TAG, "START TIME: " + STARTING_TIMESTAMP + " START LONGITUDE: " + STARTING_LONGITUDE +
                " START LATITUDE: " + STARTING_LATITUDE);
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(LOG_TAG, "WYWOŁANO METODĘ ON_START_COMMAND() KLASY FIRST_SERVICE");
        super.onStartCommand(intent, flags, startId);
        setTimer();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        Log.d(LOG_TAG, "WYWOŁANO METODĘ ON_DESTROY() KLASY FIRST_SERVICE");
        stopTimer();
        super.onDestroy();
    }

    private void setTimer() {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                sendBroadcast(serviceIntent);
            }
        }, DELAY, REPEAT_TIME);
    }

    private void stopTimer() {
        timer.cancel();  //przerwanie działania Timer i odrzucenie aktualnie wykonywanego działania
        timer.purge();  // usunięcie wszystkich przerwanych działań z kolejki działań do wykonania
    }
}
