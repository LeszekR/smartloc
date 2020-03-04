package smartloc.truckPhone.globals.components.storageComponents;

import android.content.SharedPreferences;

public class BaseStorage {
    protected final SharedPreferences sharedPrefs;

    public BaseStorage(SharedPreferences sharedPrefs) {
        this.sharedPrefs = sharedPrefs;
    }
}
