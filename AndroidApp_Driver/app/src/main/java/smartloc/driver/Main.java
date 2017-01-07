package smartloc.driver;

import android.app.Application;
import android.content.SharedPreferences;

import smartloc.driver.talk.*;

public class Main extends Application {
    private static Main instance;
    private SharedPreferences sharedPreferences;
    private VolatileData volatileData = new VolatileData();
    private PersistentData persistentData = new PersistentData();
    private Talker talker = new Talker();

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

    @Override
    public void onCreate() {
        super.onCreate();

        instance = this;

        sharedPreferences = getSharedPreferences("smartloc.driver", MODE_PRIVATE);
    }
}
