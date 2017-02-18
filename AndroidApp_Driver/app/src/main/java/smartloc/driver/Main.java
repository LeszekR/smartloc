package smartloc.driver;

import android.app.Application;
import android.os.Handler;
import android.util.Log;

import smartloc.driver.communication.Sender;
import smartloc.driver.tracking.LocationTracker;
import smartloc.driver.tracking.LocationTrackerImpl;

public class Main extends Application {
    //Instance
    private static Main instance;

    //Data
    private VolatileData volatileData = new VolatileData();
    private PersistentData persistentData;
    private Sender sender = new Sender();
    private LocationTracker locationTracker;

    //Constants
    private static final String LOG_TAG = "Main";
    private static final int UPDATE_DELTA_MS = 100;

    //Getters
    public static Main getInstance() {
        return instance;
    }

    public VolatileData getVolatileData() {
        return volatileData;
    }

    public PersistentData getPersistentData() {
        return persistentData;
    }

    public Sender getSender() {
        return sender;
    }

    public LocationTracker getLocationTracker() {
        return locationTracker;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        // assign instance
        instance = this;

        // instantiate late-created components
        persistentData = new PersistentData();
        locationTracker = new LocationTrackerImpl(getApplicationContext());
        locationTracker.start();

        // set update timer
        final Handler updateHandler = new Handler();
        updateHandler.postDelayed(new Runnable(){
            public void run() {
                try {
                    update();
                }
                finally {
                    updateHandler.postDelayed(this, UPDATE_DELTA_MS);
                }
            }
        }, UPDATE_DELTA_MS);

        Log.i(LOG_TAG, "Application instance created.");
    }

    private void update() {
        sender.update();
    }
}
