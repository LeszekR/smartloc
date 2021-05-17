package smartloc.truckphone.globals.components.model;

import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.lang.reflect.Type;

import smartloc.truckphone.features.orders.model.orderElements.Entry;

public class JsonEntry<T> {

    //Data
    private final Gson gson;
    private final String key;
    private final SharedPreferences sharedPreferences;
    private final Type typeTokenType;
    private final T defaultValue;
    private T cachedData;
    private boolean hasCachedData;


    // CONSTRUCTOR
    //==============================================================================================
    public JsonEntry(
            String key,
            SharedPreferences sharedPreferences,
            T defaultValue,
            Type typeTokenType) {

        this.key = key;
        this.sharedPreferences = sharedPreferences;
        this.defaultValue = defaultValue;
        this.typeTokenType = typeTokenType;

        GsonBuilder gsonBuilder = new GsonBuilder();

        // Unfortunately you have to register type adapter for all abstract classes manually
        // because gson doesn't handle them by default for some reason
        gsonBuilder.registerTypeAdapter(Entry.class, new GsonTypeAdapter<Entry>());
        gson = gsonBuilder.create();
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

    public void set(T data) {
        String json = gson.toJson(data, typeTokenType);

        sharedPreferences.edit().putString(key, json).apply();

        cachedData = data;
        hasCachedData = true;
    }
}
