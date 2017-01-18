package smartloc.driver;

import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;

import smartloc.driver.protocols.Protocols;
import smartloc.driver.talk.Talker;
import smartloc.driver.tracking.LocationTracker;
import smartloc.driver.tracking.LocationTrackerImpl;

public class Main extends Application {
    //Instance
    private static Main instance;

    //Data
    private SharedPreferences sharedPreferences;
    private VolatileData volatileData = new VolatileData();
    private PersistentData persistentData = new PersistentData();
    private Talker talker = new Talker();
    private Protocols protocols = new Protocols();
    private LocationTracker locationTracker = new LocationTrackerImpl(this);

    //Constants
    private static final String LOG_TAG = "Main";

    //Getters
    public static Main getInstance() {
        return instance;
    }

    public SharedPreferences getSharedPreferences() {
        return sharedPreferences;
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

        sharedPreferences = getSharedPreferences("smartloc.driver", MODE_PRIVATE);

        Log.i(LOG_TAG, "Application instance created.");
    }
}
