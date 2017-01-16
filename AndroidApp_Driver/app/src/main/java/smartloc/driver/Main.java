package smartloc.driver;

import android.app.Application;
import android.content.SharedPreferences;
import android.net.wifi.WifiConfiguration;
import android.util.Log;

import smartloc.driver.protocols.Protocols;
import smartloc.driver.talk.*;

public class Main extends Application {
    //Instance
    private static Main instance;

    //Data
    private SharedPreferences sharedPreferences;
    private VolatileData volatileData = new VolatileData();
    private PersistentData persistentData = new PersistentData();
    private Talker talker = new Talker();
    private Protocols protocols = new Protocols();

    //Constants
    private static final String LogTag = "Main";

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

    @Override
    public void onCreate() {
        super.onCreate();

        instance = this;

        sharedPreferences = getSharedPreferences("smartloc.driver", MODE_PRIVATE);

        Log.i(LogTag, "Application instance created.");
    }
}
