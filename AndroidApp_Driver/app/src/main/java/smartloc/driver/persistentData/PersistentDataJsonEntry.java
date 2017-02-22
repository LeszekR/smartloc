package smartloc.driver.persistentData;

import android.content.SharedPreferences;

import com.google.gson.Gson;

import java.lang.reflect.Type;

public class PersistentDataJsonEntry<T> {
    //Data
    private String key;
    private SharedPreferences sharedPreferences;
    private T defaultValue;
    private Type typeTokenType;
    private T cachedData;
    private boolean hasCachedData;

    public PersistentDataJsonEntry(String key, SharedPreferences sharedPreferences, T defaultValue, Type typeTokenType) {
        this.key = key;
        this.sharedPreferences = sharedPreferences;
        this.defaultValue = defaultValue;
        this.typeTokenType = typeTokenType;
    }

    public T get() {
        if( hasCachedData )
            return cachedData;

        String json = sharedPreferences.getString(key, "");

        if (json.isEmpty())
            return defaultValue;
        else {
            Gson gson = new Gson();

            cachedData = gson.fromJson(json, typeTokenType);
            hasCachedData = true;

            return cachedData;
        }
    }

    public void set(T positions) {
        Gson gson = new Gson();
        String json = gson.toJson(positions, typeTokenType);

        sharedPreferences.edit().putString(key, json).apply();

        cachedData = positions;
        hasCachedData = true;
    }
}
