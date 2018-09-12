package smartloc.truckPhone.persistentData;

import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.lang.reflect.Type;

import smartloc.truckPhone.order.Order;
import smartloc.truckPhone.order.entries.Entry;

//==================================================================================================
public class PersistentDataJsonEntry<T> {

    //Data
    private Gson gson;
    private String key;
    private SharedPreferences sharedPreferences;
    private Type typeTokenType;
    private T defaultValue;
    private T cachedData;
    private boolean hasCachedData;


    // CONSTRUCTOR
    //==============================================================================================
    public PersistentDataJsonEntry(
            String key,
            SharedPreferences sharedPreferences,
            T defaultValue,
            Type typeTokenType) {

        this.key = key;
        this.sharedPreferences = sharedPreferences;
        this.defaultValue = defaultValue;
        this.typeTokenType = typeTokenType;

        GsonBuilder gsonBilder = new GsonBuilder();

        // Unfortunately you have to register type adapter for all abstract classes manually
        // because gson doesn't handle them by default for some reason
        gsonBilder.registerTypeAdapter(Entry.class, new InterfaceAdapter<Entry>());
        gson = gsonBilder.create();
    }


    // PUBLIC
    //==============================================================================================
    public T get() {
        if (!hasCachedData) {
            String json = sharedPreferences.getString(key, "");

            if (json.isEmpty())
                cachedData = defaultValue;
            else
                cachedData = gson.fromJson(json, typeTokenType);

            hasCachedData = true;
        }

        return cachedData;
    }

    //----------------------------------------------------------------------------------------------
    public void set(T data) {
        String json = gson.toJson(data, typeTokenType);

        sharedPreferences.edit().putString(key, json).apply();

        cachedData = data;
        hasCachedData = true;
    }
}
