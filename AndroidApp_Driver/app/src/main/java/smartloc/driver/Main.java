package smartloc.driver;

import android.app.Application;
import android.util.Log;

import smartloc.driver.protocols.Protocols;
import smartloc.driver.talk.Talker;
import smartloc.driver.tracking.LocationTracker;
import smartloc.driver.tracking.LocationTrackerImpl;

public class Main extends Application {
    //Instance
    private static Main instance;

    //Data
    private VolatileData volatileData = new VolatileData();
    private PersistentData persistentData;
    private Talker talker = new Talker();
    private Protocols protocols = new Protocols();
    private LocationTracker locationTracker;

    //Constants
    private static final String LOG_TAG = "Main";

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

    public Talker getTalker() {
        return talker;
    }

    public Protocols getProtocols() {
        return protocols;
    }

    public LocationTracker getLocationTracker() {
        return locationTracker;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        instance = this;

        persistentData = new PersistentData();

        locationTracker = new LocationTrackerImpl(getApplicationContext());
        locationTracker.start();

        Log.i(LOG_TAG, "Application instance created.");
    }
}
