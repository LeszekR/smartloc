package smartloc.driver;

import android.app.Application;
import android.content.SharedPreferences;

public class Main extends Application {
    private static Main instance;
    private SharedPreferences sharedPreferences;
    private ApplicationData applicationData = new ApplicationData();

    public static Main getInstance() {
        return instance;
    }

    public SharedPreferences getSharedPreferences() {
        return sharedPreferences;
    }

    public ApplicationData getApplicationData() {
        return applicationData;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        instance = this;

        sharedPreferences = getSharedPreferences("smartloc.driver", MODE_PRIVATE);
    }
}
